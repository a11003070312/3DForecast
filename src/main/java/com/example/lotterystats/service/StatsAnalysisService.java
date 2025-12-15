package com.example.lotterystats.service;

import com.example.lotterystats.config.StatsThresholdProperties;
import com.example.lotterystats.dto.PredictionDTO;
import com.example.lotterystats.entity.LotteryRecord;
import com.example.lotterystats.model.StatsResult;
import com.example.lotterystats.repository.LotteryRecordRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.distribution.ChiSquaredDistribution;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatsAnalysisService {

    private final LotteryRecordRepository repository;
    private final StatsThresholdProperties threshold;

    public StatsResult analyzeAll() {
        List<LotteryRecord> records = repository.findAllByOrderByDrawDateAsc();
        int n = records.size();

        StatsResult result = new StatsResult();
        result.setTotalRecords(n);
        
        if (n == 0) {
            return result;
        }

        // 1. 顺序敏感频率统计
        Map<String, Integer> orderedFreq = records.stream()
            .collect(Collectors.groupingBy(LotteryRecord::getNumber, 
                Collectors.summingInt(e -> 1)));

        // 2. Laplace平滑概率计算
        double alpha = threshold.getLaplaceAlpha();
        double denom = n + 1000 * alpha;
        List<PredictionDTO> predictions = IntStream.range(0, 1000)
            .mapToObj(i -> {
                String num = String.format("%03d", i);
                int count = orderedFreq.getOrDefault(num, 0);
                double prob = (count + alpha) / denom;
                return new PredictionDTO(num, prob, count);
            })
            .sorted(Comparator.comparingDouble(PredictionDTO::getProb).reversed())
            .collect(Collectors.toList());

        result.setTopK(predictions.subList(0, Math.min(threshold.getTopK(), predictions.size())));
        result.setAllPredictions(predictions);

        // 3. χ²拟合优度检验（顺序敏感）
        double expected = n / 1000.0;
        // Avoid division by zero if expected is 0 (though n > 0 here)
        if (expected > 0) {
             double chi2 = orderedFreq.values().stream()
                .mapToDouble(obs -> Math.pow(obs - expected, 2) / expected)
                .sum() + (1000 - orderedFreq.size()) * Math.pow(expected, 2) / expected; // 补零频率
            result.setChiSquareOrdered(chi2);
            result.setChi2PValue(1 - new ChiSquaredDistribution(999).cumulativeProbability(chi2));
        }

        // 4. 数字位置频率热力图数据
        int[][] posFreq = new int[10][3];
        for (LotteryRecord r : records) {
            posFreq[r.getHundreds()][0]++;
            posFreq[r.getTens()][1]++;
            posFreq[r.getUnits()][2]++;
        }
        result.setPositionFrequency(posFreq);

        // 5. 组三/组六/豹子比例
        // Note: In entity we mapped isTriple/isPair as read-only, assuming DB calculates it.
        // But if we are running against H2 or empty DB without triggers/generated columns setup in schema.sql,
        // these might be null.
        // The snippet in proposal calculates them in Java stream:
        // long triple = records.stream().filter(r -> r.getHundreds() == r.getTens() && r.getTens() == r.getUnits()).count();
        // So I will use the Java calculation from the snippet to be safe and consistent with snippet.
        
        long triple = records.stream().filter(r -> r.getHundreds().equals(r.getTens()) && r.getTens().equals(r.getUnits())).count();
        
        // Pair logic: 2 same, or 3 same (which is also pair in some definitions, but snippet says "is_pair... group 3/6").
        // "Group 3" usually means 2 numbers same. "Group 6" means 3 different. "Leopard" means 3 same.
        // The SQL snippet says: is_pair: hundreds=tens OR tens=units OR hundreds=units.
        // This includes Leopard (3 same).
        // The snippet Java code says: records.stream().filter(r -> r.getIsPair() == 1).count();
        // If isPair is null (because it's computed in DB), this will fail.
        // I will implement the logic in Java to be safe.
        
        long pair = records.stream().filter(r -> 
            r.getHundreds().equals(r.getTens()) || 
            r.getTens().equals(r.getUnits()) || 
            r.getHundreds().equals(r.getUnits())
        ).count();
        
        result.setTripleRatio((double) triple / n);
        result.setPairRatio((double) pair / n);

        return result;
    }
}

package com.example.lotterystats.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@ConfigurationProperties(prefix = "stats.threshold")
@Validated
@Data
public class StatsThresholdProperties {
    @DecimalMin("1.0") private double highRatio = 1.5;
    @DecimalMin("0.5") private double midRatio = 1.0;
    @DecimalMin("0.0") private double lowRatio = 0.5;
    @Min(1) private int topK = 30;
    @DecimalMin("0.0") private double laplaceAlpha = 0.1;
    @DecimalMin("0.0") @DecimalMax("1.0") private double chi2Significance = 0.05;
}

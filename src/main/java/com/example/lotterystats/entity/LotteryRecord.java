package com.example.lotterystats.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_lottery_record", indexes = {
    @Index(name = "idx_draw_date", columnList = "draw_date"),
    @Index(name = "idx_number", columnList = "number"),
    @Index(name = "idx_hundreds", columnList = "hundreds"),
    @Index(name = "idx_tens", columnList = "tens"),
    @Index(name = "idx_units", columnList = "units")
})
@Data
public class LotteryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String period;

    @Column(name = "draw_date", nullable = false)
    private LocalDate drawDate;

    @Column(nullable = false, length = 3)
    private String number;

    @Column(nullable = false)
    private Integer hundreds;

    @Column(nullable = false)
    private Integer tens;

    @Column(nullable = false)
    private Integer units;

    // Computed columns are usually handled by database, but in JPA we can map them as read-only or use @Formula
    // However, to strictly follow the "Schema" provided which has "GENERATED ALWAYS AS",
    // we should let the DB handle it and maybe map it as @Column(insertable=false, updatable=false)
    // or just calculate it in Java before saving if the DB doesn't support it (but MySQL 8 does).
    // The proposal says: "redundant fields... generated always as".
    // So in Java entity, we might map them to read them.
    
    @Column(name = "is_triple", insertable = false, updatable = false)
    private Integer isTriple;

    @Column(name = "is_pair", insertable = false, updatable = false)
    private Integer isPair;

    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}

package com.procurement.system.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "vendor_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendorEvaluation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @Column(name = "quality_score")
    private Double qualityScore;

    @Column(name = "delivery_score")
    private Double deliveryScore;

    @Column(name = "price_score")
    private Double priceScore;

    @Column(name = "overall_score")
    private Double overallScore;

    @Column(name = "evaluation_date")
    private LocalDate evaluationDate;

    @Column(columnDefinition = "TEXT")
    private String remarks;
}

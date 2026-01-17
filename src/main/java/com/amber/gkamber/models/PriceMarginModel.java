package com.amber.gkamber.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "product_price_margin")
public class PriceMarginModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ppm_id")
    private Long id;

    @OneToOne(mappedBy = "priceMargin")
    @JsonBackReference
    @ToString.Exclude
    private ProductVendorMapModel productVendorMapModel;

    @Column(name = "ppm_admin_cut_percentage")
    private Integer adminsCutPercentage;


    @Column(name = "ppm_affiliate_cut_percentage")
    private Integer affiliatesCutPercentage;
}

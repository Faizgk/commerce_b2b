package com.amber.gkamber.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "product_vendor_mapping")
public class ProductVendorMapModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pv_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pv_product_id")
    @JsonBackReference
    @ToString.Exclude
    private ProductModel product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pv_vendor_id")
    private UserModel vendor;

    @Column(name = "pv_vendor_product_stock")
    private Long stockCount;

    @Column(name = "pv_product_desc")
    private String vendorSpecificProductDesc;

    @Column(name = "pv_product_price")
    private BigDecimal productPrice;

    @Column(name = "pv_product_images_path")
    private String productImagesPath;

    @Column(name = "pv_del_flg", nullable = false)
    private boolean deleteFlag;

    @Column( name = "pv_crtd_at",nullable = false, updatable = false )
    @CreatedDate
    private Long createdAt;

    @Column( name = "pv_updt_at", nullable = false )
    @LastModifiedDate
    private Long updatedAt;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "pv_price_margin_id", referencedColumnName = "ppm_id")
    @JsonManagedReference
    private PriceMarginModel priceMargin;

    @OneToMany(mappedBy = "productVendorMapModel", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<OrderModel> ordersList;


}

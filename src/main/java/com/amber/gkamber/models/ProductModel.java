package com.amber.gkamber.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class ProductModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "p_id")
    Long id;

    @Column(name = "p_name")
    String productName;

    @Column(name = "p_desc")
    String productDescription;

    @Column(name = "p_total_stock")
    Long stockCount;

    @Column(name = "p_del_flg", nullable = false)
    boolean deleteFlag;

    @ManyToOne
    @JoinColumn(name = "p_category_id")
    @NotNull
    private ProductCategoryModel category;

    @Column( name = "p_crtd_at", updatable = false , nullable = false)
    @CreatedDate
    private Long createdAt;

    @Column( name = "p_updt_at", nullable = false)
    @LastModifiedDate
    private Long updatedAt;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ProductVendorMapModel> vendorListings = new ArrayList<>();

}

package com.amber.gkamber.models;

import com.amber.gkamber.enums.OrderEnum;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "orders")
public class OrderModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "o_id")
    Long id;

    @Column(name = "o_idempotency_key")
    String idempotencyKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @ToString.Exclude
    @JoinColumn(name = "o_product_vendor_map_id", referencedColumnName = "pv_id", nullable = false)
    ProductVendorMapModel productVendorMapModel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @ToString.Exclude
    @JoinColumn(name = "o_ordered_by_id", referencedColumnName = "u_id", nullable = false)
    UserModel orderedBy;

    @Column(name = "o_phone_primary")
    String phonePrimary;

    @Column(name = "o_phone_secondary")
    String phoneSecondary;

    @Column(name = "o_address")
    String address;

    @Column(name = "o_postal_code")
    String postalCode;

    @Column(name = "o_quantity")
    Integer quantity;

    @Column(name = "o_price")
    BigDecimal productOrderPrice;

    @Column(name = "o_status")
    @Enumerated(EnumType.STRING)
    OrderEnum orderStatus;

    @Column(name = "o_del_flg", nullable = false)
    boolean deleteFlag;

    @Column(name = "o_crtd_at", nullable = false, updatable = false)
    @CreatedDate
    Long createdAt;

    @Column(name = "o_updt_at", nullable = false)
    @LastModifiedDate
    Long updatedAt;
}

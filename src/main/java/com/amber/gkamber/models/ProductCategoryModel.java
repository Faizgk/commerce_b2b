package com.amber.gkamber.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.List;

/**
 * A JPA entity for a product category. This allows categories to be managed dynamically in the database.
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "categories")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductCategoryModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pc_id")
    private Long id;

    @Column(name = "pc_name", nullable = false, unique = true)
    private String name;

    @Column(name = "pc_del_flg", nullable = false)
    @JsonIgnore
    private boolean deleteFlag;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonBackReference
    @ToString.Exclude
    private List<ProductModel> categoryProducts;

}
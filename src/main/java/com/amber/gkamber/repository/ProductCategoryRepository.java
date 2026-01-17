package com.amber.gkamber.repository;

import com.amber.gkamber.models.ProductCategoryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for the ProductCategory
 */
@Repository
public interface ProductCategoryRepository extends JpaRepository<ProductCategoryModel, Long> {

    List<ProductCategoryModel> findByDeleteFlagFalse();

    Optional<ProductCategoryModel> findByIdAndDeleteFlagFalse(Long productCategoryId);
}

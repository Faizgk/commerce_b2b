package com.amber.gkamber.repository;

import com.amber.gkamber.models.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductModel, Long> {
    Optional<ProductModel> findByIdAndDeleteFlagFalse(Long id);
    List<ProductModel> findAllByDeleteFlagFalse();


}

package com.amber.gkamber.repository;

import com.amber.gkamber.models.ProductVendorMapModel;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVendorMapRepository extends JpaRepository<ProductVendorMapModel, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT pv FROM ProductVendorMapModel pv WHERE pv.id = ?1 AND pv.product.deleteFlag = false AND pv.vendor.deleteFlag = false AND pv.deleteFlag = false")
    Optional<ProductVendorMapModel> findByIdWithLockAndProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(Long productVendorMapId);

    Optional<ProductVendorMapModel> findByProduct_IdAndVendor_IdAndProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(Long productId, Long vendorId);

    Page<ProductVendorMapModel> findByVendor_IdAndVendor_DeleteFlagFalseAndDeleteFlagFalse(Long vendorId, Pageable pageable);

    Page<ProductVendorMapModel> findByProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(Pageable pageable);

    Optional<ProductVendorMapModel> findByIdAndProduct_DeleteFlagFalseAndVendor_DeleteFlagFalseAndDeleteFlagFalse(Long productVendorMapModelId);


}

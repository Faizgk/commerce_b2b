package com.amber.gkamber.repository;

import com.amber.gkamber.projections.*;
import com.amber.gkamber.enums.OrderEnum;
import com.amber.gkamber.models.OrderModel;
import com.amber.gkamber.models.UserModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<OrderModel, Long> {

    Optional<OrderModel> findByIdAndDeleteFlagFalse(Long orderId);
    Optional<OrderModel> findByIdAndDeleteFlagFalseAndOrderStatusIn(Long orderId, List<OrderEnum> orderEnums);
    Optional<OrderModel> findByIdAndDeleteFlagFalseAndOrderStatus(Long orderId, OrderEnum orderEnum);
    List<OrderModel> findByProductVendorMapModel_IdAndDeleteFlagFalse(Long productVendorMapId);
    Optional<OrderModel> findByIdempotencyKeyAndDeleteFlagFalse(String idempotencyKey);
    boolean existsByIdempotencyKeyAndDeleteFlagFalse(String idempotencyKey);

    Page<OrderModel> findByDeleteFlagFalse(Pageable pageable);

    Page<OrderModel> findByOrderedByAndDeleteFlagFalse(UserModel loggedInUser, Pageable pageable);

    @Query("""
    SELECT o 
    FROM OrderModel o 
    WHERE o.orderedBy.id = :affiliateId 
      AND o.deleteFlag = false
    ORDER BY 
      CASE o.orderStatus 
        WHEN 'SHIPPED' THEN 1
        WHEN 'PENDING' THEN 2
        WHEN 'COMPLETED' THEN 3
        ELSE 4
      END,
      o.createdAt DESC
      """)
    Page<OrderModel> findByOrderedByAndDeleteFlagFalseSortedByOrderStatuses(@Param("affiliateId")Long loggedInAffiliateId, Pageable pageable);

    @Query("""
    SELECT o 
    FROM OrderModel o 
    WHERE o.productVendorMapModel.vendor.id = :vendorId
      AND o.deleteFlag = false
    ORDER BY 
      CASE o.orderStatus 
        WHEN 'PENDING' THEN 1
        WHEN 'SHIPPED' THEN 2
        WHEN 'COMPLETED' THEN 3
        ELSE 4
      END,
      o.createdAt DESC
      """)
    Page<OrderModel> findOrdersToVendorSortedByOrderStatus(@Param("vendorId")Long loggedInVendorId, Pageable pageable);

    Page<OrderModel> findByProductVendorMapModel_Vendor_IdAndDeleteFlagFalse(Long loggedInVendorId, Pageable pageable);

    Page<OrderModel> findByProductVendorMapModel_Vendor_IdAndOrderStatusAndDeleteFlagFalse(Long loggedInVendorId, OrderEnum orderStatuses, Pageable pageable);

    Long countByOrderStatus(OrderEnum orderStatus);

    @Query("SELECT new com.amber.gkamber.projections.OrdersCountByStatus(" +
            "o.orderStatus, " +
            "COUNT(o), " +
            "SUM((o.productOrderPrice * o.productVendorMapModel.priceMargin.adminsCutPercentage / 100) - :shippingPrice)) " +
            "FROM OrderModel o " +
            "WHERE o.createdAt BETWEEN :from AND :to " +
            "GROUP BY o.orderStatus")
    List<OrdersCountByStatus> countOrdersGroupedByStatusBetweenDates(
            @Param("from") Long from,
            @Param("to") Long to, @Param("shippingPrice") Long shippingPrice);


    @Query("""
    SELECT new com.amber.gkamber.projections.TopAffiliateProjection(
        a.userName,
        COUNT(o),
        SUM(o.productOrderPrice * o.productVendorMapModel.priceMargin.affiliatesCutPercentage / 100)
    )
    FROM OrderModel o
    JOIN o.orderedBy a
    WHERE o.createdAt BETWEEN :from AND :to
    GROUP BY a.userName
    ORDER BY SUM(o.productOrderPrice * o.productVendorMapModel.priceMargin.affiliatesCutPercentage / 100) DESC
    """)
    List<TopAffiliateProjection> findTopAffiliatesBetweenDates(Long from, Long to, Pageable pageable);


    @Query("""
            SELECT new com.amber.gkamber.projections.TopVendorProjection(
                v.userName,
                COUNT(o),
                SUM(o.productOrderPrice),
                SUM((o.productOrderPrice * o.productVendorMapModel.priceMargin.adminsCutPercentage / 100) - :shippingPrice)
                        
            )
            FROM OrderModel o
            JOIN o.productVendorMapModel.vendor v
            WHERE o.createdAt BETWEEN :from AND :to
            GROUP BY v.id
            ORDER BY SUM(o.productOrderPrice) DESC
            """)
    List<TopVendorProjection> findTopVendorsBetweenDates(Long from, Long to, Long shippingPrice, Pageable pageable);

    @Query("""
            SELECT new com.amber.gkamber.projections.TopCategoryProjection(
                c.name,
                COUNT(o),
                SUM((o.productOrderPrice * o.productVendorMapModel.priceMargin.adminsCutPercentage / 100) - :shippingPrice)
                        
            )
            FROM OrderModel o
            JOIN o.productVendorMapModel.product.category c
            WHERE o.createdAt BETWEEN :from AND :to
            GROUP BY c.name
            ORDER BY SUM((o.productOrderPrice * o.productVendorMapModel.priceMargin.adminsCutPercentage / 100) - :shippingPrice)
                      DESC
            """)
    List<TopCategoryProjection> findTopCategoriesSoldBetweenDates(Long from, Long to, Long shippingPrice,  Pageable pageable);

    @Query("""
            SELECT new com.amber.gkamber.projections.TopProductProjection(
                p.productName,
                COUNT(o),
                SUM((o.productOrderPrice * o.productVendorMapModel.priceMargin.adminsCutPercentage / 100) - :shippingPrice)
                        ,
                v.userName,
                c.name
            )
            FROM OrderModel o
            JOIN o.productVendorMapModel vpm
            JOIN vpm.product p
            JOIN p.category c
            JOIN vpm.vendor v
            WHERE o.createdAt BETWEEN :from AND :to
            GROUP BY p.productName, v.userName, c.name
            ORDER BY SUM((o.productOrderPrice * o.productVendorMapModel.priceMargin.adminsCutPercentage / 100) - :shippingPrice)
                      DESC
            """)
    List<TopProductProjection> findTopProductsSoldBetweenDates(long from, long to, Long shippingPrice,  Pageable pageable);
}

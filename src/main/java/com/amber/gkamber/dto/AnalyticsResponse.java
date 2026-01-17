package com.amber.gkamber.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsResponse {

    Long from;
    Long to;

    Long totalOrders;
    Long noOfOrdersCompleted;
    Long noOfOrdersShipped;
    Long noOfOrdersPending;

    Double percentOrdersCompleted;
    Double percentOrdersShipped;
    Double percentOrdersPending;

    BigDecimal totalProfit;
    BigDecimal profitOnCompletedOrders;
    BigDecimal profitOnShippedOrders;
    BigDecimal profitOnPendingOrders;
    BigDecimal averageProfitPerOrder;

    List<VendorAnalytics> topVendors;
    List<AffiliateAnalytics> topAffiliates;
    List<CategoryAnalytics> topCategories;
    List<ProductAnalytics> topProducts;

    @Data
    @Builder
    public static class VendorAnalytics {
        String vendorName;
        Long orders;
        BigDecimal revenue;
        BigDecimal adminsProfitFromTheVendor;
    }

    @Data
    @Builder
    public static class AffiliateAnalytics {
        String affiliateName;
        Long orders;
        BigDecimal affiliatesProfit;
        List<ProductAnalytics> topProducts;
    }

    @Data
    @Builder
    public static class CategoryAnalytics {
        String categoryName;
        Long orders;
        BigDecimal profit;
    }

    @Data
    @Builder
    public static class ProductAnalytics {
        String productName;
        Long orders;
        BigDecimal adminsProfit;
        String vendorName; // optional
        String categoryName; // optional
    }
}

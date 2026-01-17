package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.AnalyticsResponse;

import com.amber.gkamber.projections.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;


@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService{

    private final OrderService orderService;

    @Override
    public AnalyticsResponse getAdminAnalytics(long from, long to) {

        AnalyticsResponse.AnalyticsResponseBuilder analyticsResponseBuilder = AnalyticsResponse.builder()
                .from(from)
                .to(to);

        populateOrdersCountAndPercentageOfOrdersByStatus(analyticsResponseBuilder, from, to);

        populateTopVendorsAndAffiliates(analyticsResponseBuilder, from, to, 5);

        populateTopCategoriesAndProducts(analyticsResponseBuilder, from, to, 10);

        return analyticsResponseBuilder.build();
    }

    private void populateTopCategoriesAndProducts(AnalyticsResponse.AnalyticsResponseBuilder analyticsResponseBuilder, long from, long to, int rowCount) {
        List<TopCategoryProjection> topCategoryProjections = orderService.getTopCategoriesSoldBetweenDates(from, to, rowCount);
        List<TopProductProjection> topProductProjections = orderService.getTopProductsSoldBetweenDates(from , to, rowCount);

        List<AnalyticsResponse.CategoryAnalytics> topCategoryAnalytics =  topCategoryProjections.stream().map(this::mapTopProductCategoryProjectionToProductCategoryAnalytics).toList();
        List<AnalyticsResponse.ProductAnalytics> topProductAnalytics =  topProductProjections.stream().map(this::mapTopProductProjectionToProductAnalytics).toList();

        analyticsResponseBuilder
                .topCategories(topCategoryAnalytics)
                .topProducts(topProductAnalytics);

    }

    private void populateTopVendorsAndAffiliates(AnalyticsResponse.AnalyticsResponseBuilder analyticsResponseBuilder, long from, long to, int rowCount) {

        List<TopAffiliateProjection> topAffiliateProjections = orderService.getTopAffiliatesBetweenDates(from, to, rowCount);
        List<TopVendorProjection> topVendorProjections = orderService.getTopVendorsBetweenDates(from, to, rowCount);

        List<AnalyticsResponse.AffiliateAnalytics> affiliateAnalytics = topAffiliateProjections.stream().map(this::mapTopAffiliateProjectionToAffiliateAnalytics).toList();
        List<AnalyticsResponse.VendorAnalytics> vendorAnalytics = topVendorProjections.stream().map(this::mapTopVendorProjectionToVendorAnalytics).toList();

        analyticsResponseBuilder
                .topAffiliates(affiliateAnalytics)
                .topVendors(vendorAnalytics);

    }

    private void populateOrdersCountAndPercentageOfOrdersByStatus(AnalyticsResponse.AnalyticsResponseBuilder analyticsResponseBuilder, long from, long to){
        
        List<OrdersCountByStatus> ordersCountByStatuses =  orderService.getCountOfOrdersGroupedByStatuses(from, to);

        long pendingOrdersCount = 0, shippedOrdersCount = 0, completedOrdersCount = 0;

        BigDecimal pendingProfit = BigDecimal.ZERO, shippedProfit = BigDecimal.ZERO, completedProfit = BigDecimal.ZERO;

        BigDecimal totalProfit;

        for (OrdersCountByStatus entry : ordersCountByStatuses) {
            switch (entry.orderStatus()) {
                case PENDING -> {
                    pendingOrdersCount = entry.count();
                    pendingProfit = entry.profit();
                }
                case SHIPPED -> {
                    shippedOrdersCount = entry.count();
                    shippedProfit = entry.profit();
                }
                case COMPLETED -> {
                    completedOrdersCount = entry.count();
                    completedProfit = entry.profit();
                }
            }
        }

        long totalOrdersCount = pendingOrdersCount + shippedOrdersCount + completedOrdersCount;

        boolean isTotalOrdersCountAboveZero = totalOrdersCount > 0;

        double percentPending = isTotalOrdersCountAboveZero ?  ((pendingOrdersCount * 100.0) / totalOrdersCount) : 0.0;
        double percentShipped = isTotalOrdersCountAboveZero ?  ((shippedOrdersCount * 100.0) / totalOrdersCount) : 0.0;
        double percentCompleted = isTotalOrdersCountAboveZero ?  ((completedOrdersCount * 100.0) / totalOrdersCount) : 0.0;

        totalProfit =  pendingProfit.add(shippedProfit).add(completedProfit) ;

        BigDecimal averageAdminProfitPerOrder = totalOrdersCount > 0
                ? totalProfit.divide(BigDecimal.valueOf(totalOrdersCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        analyticsResponseBuilder
                .noOfOrdersPending(pendingOrdersCount)
                .noOfOrdersShipped(shippedOrdersCount)
                .noOfOrdersCompleted(completedOrdersCount)
                .totalOrders(totalOrdersCount)
                .percentOrdersPending(percentPending)
                .percentOrdersShipped(percentShipped)
                .percentOrdersCompleted(percentCompleted)
                .totalProfit(totalProfit)
                .profitOnPendingOrders(pendingProfit)
                .profitOnShippedOrders(shippedProfit)
                .profitOnCompletedOrders(completedProfit)
                .averageProfitPerOrder(averageAdminProfitPerOrder);


    }

    private AnalyticsResponse.AffiliateAnalytics mapTopAffiliateProjectionToAffiliateAnalytics(TopAffiliateProjection topAffiliateProjection){

        return AnalyticsResponse.AffiliateAnalytics.builder()
                .affiliateName(topAffiliateProjection.affiliateName())
                .affiliatesProfit(topAffiliateProjection.affiliatesProfit())
                .orders(topAffiliateProjection.orders())
                .build();
    }

    private AnalyticsResponse.VendorAnalytics mapTopVendorProjectionToVendorAnalytics(TopVendorProjection topVendorProjection){

        return AnalyticsResponse.VendorAnalytics.builder()
                .vendorName(topVendorProjection.vendorName())
                .orders(topVendorProjection.orders())
                .adminsProfitFromTheVendor(topVendorProjection.adminsProfit())
                .revenue(topVendorProjection.revenue())
                .build();
    }


    private AnalyticsResponse.CategoryAnalytics mapTopProductCategoryProjectionToProductCategoryAnalytics(TopCategoryProjection topCategoryProjection){

        return AnalyticsResponse.CategoryAnalytics.builder()
                .categoryName(topCategoryProjection.categoryName())
                .orders(topCategoryProjection.orders())
                .profit(topCategoryProjection.profit())
                .build();

    }
    private AnalyticsResponse.ProductAnalytics mapTopProductProjectionToProductAnalytics(TopProductProjection topProductProjection){

        return AnalyticsResponse.ProductAnalytics.builder()
                .productName(topProductProjection.productName())
                .categoryName(topProductProjection.categoryName())
                .vendorName(topProductProjection.vendorName())
                .orders(topProductProjection.orders())
                .adminsProfit(topProductProjection.profit())
                .build();
    }

}

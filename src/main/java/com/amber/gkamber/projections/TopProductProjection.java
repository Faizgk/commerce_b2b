package com.amber.gkamber.projections;


import java.math.BigDecimal;

public record TopProductProjection(
        String productName,
        Long orders,
        BigDecimal profit,
        String vendorName,
        String categoryName
) {}
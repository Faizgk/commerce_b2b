package com.amber.gkamber.projections;

import java.math.BigDecimal;

public record TopCategoryProjection(String categoryName, Long orders, BigDecimal profit) {}
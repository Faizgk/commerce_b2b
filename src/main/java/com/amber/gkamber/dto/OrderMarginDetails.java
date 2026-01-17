package com.amber.gkamber.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderMarginDetails {
    OrderDetails orderDetails;
    Integer adminCutPercentage;
    Integer affiliateCutPercentage;
    BigDecimal adminProfit;
    BigDecimal affiliateProfit;
}

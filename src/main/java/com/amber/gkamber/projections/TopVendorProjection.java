package com.amber.gkamber.projections;


import java.math.BigDecimal;

public record TopVendorProjection(    String vendorName,
                                      Long orders,
                                      BigDecimal revenue,
                                      BigDecimal adminsProfit) {

}
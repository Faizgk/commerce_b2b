package com.amber.gkamber.projections;

import com.amber.gkamber.enums.OrderEnum;

import java.math.BigDecimal;


public record OrdersCountByStatus(    OrderEnum orderStatus,
                                      Long count,
                                      BigDecimal profit) {


}

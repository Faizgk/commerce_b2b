package com.amber.gkamber.dto;

import com.amber.gkamber.enums.OrderEnum;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderDetails {
    private Long orderId;
    private Long productId;
    private Long productVendorMapId;
    private String productName;
    private String phonePrimary;
    private String phoneSecondary;
    private String address;
    private String postalCode;
    private Long vendorUserId;
    private String vendorName;
    private OrderEnum orderStatus;
    private BigDecimal orderProductPrice;
    private Long affiliateUserId;
    private String affiliateName;
    private Integer quantity;
    private Long createdAt;
    private Long updatedAt;
}

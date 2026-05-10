package com.amber.gkamber.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

public record StockAdjustmentRequest(
        @NotNull Long productVendorMapId,
        @NotNull Long quantity,
        @NotNull StockOperation operation
) {
}

package com.property.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class FeeGenerateDTO {
    @NotNull(message = "房屋ID不能为空")
    private Long houseId;

    @NotNull(message = "费用类型不能为空")
    private Long feeTypeId;

    @NotBlank(message = "账单月份不能为空")
    private String billMonth;

    private BigDecimal usageAmount;

    @NotNull(message = "账单金额不能为空")
    @DecimalMin(value = "0.00", message = "账单金额不能小于0")
    private BigDecimal amount;

    private Long userId;
}

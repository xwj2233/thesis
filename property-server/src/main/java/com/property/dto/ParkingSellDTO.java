package com.property.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ParkingSellDTO {
    @NotNull(message = "业主ID不能为空")
    private Long ownerId;

    @NotBlank(message = "车牌号不能为空")
    private String carNumber;
}

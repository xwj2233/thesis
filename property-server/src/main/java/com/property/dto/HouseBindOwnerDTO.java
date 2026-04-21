package com.property.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HouseBindOwnerDTO {
    @NotNull(message = "业主ID不能为空")
    private Long ownerId;
}

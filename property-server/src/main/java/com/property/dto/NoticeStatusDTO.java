package com.property.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NoticeStatusDTO {
    @NotNull(message = "status不能为空")
    @Min(value = 0, message = "status取值非法")
    @Max(value = 1, message = "status取值非法")
    private Integer status;
}

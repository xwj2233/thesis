package com.property.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RepairCompleteDTO {
    @NotBlank(message = "处理反馈不能为空")
    @Size(max = 500, message = "处理反馈长度不能超过500个字符")
    private String feedback;
}

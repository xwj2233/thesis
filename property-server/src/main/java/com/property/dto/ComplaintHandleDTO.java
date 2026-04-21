package com.property.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplaintHandleDTO {
    @NotBlank(message = "处理结果不能为空")
    @Size(max = 1000, message = "处理结果长度不能超过1000个字符")
    private String handleResult;
}

package com.property.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
public class ComplaintDTO {
    @NotNull(message = "投诉类型不能为空")
    private Integer type;
    @NotBlank(message = "投诉标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;
    @NotBlank(message = "投诉内容不能为空")
    private String content;
    private String images;
    private Long houseId;
}

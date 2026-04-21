package com.property.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class RepairDTO {
    @NotNull(message = "报修类型不能为空")
    private Integer type;
    @NotBlank(message = "报修标题不能为空")
    private String title;
    @NotBlank(message = "问题描述不能为空")
    private String description;
    private String images;
    private Long houseId;
}

package com.property.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ComplaintRatingDTO {
    @NotNull(message = "满意度不能为空")
    @Min(value = 1, message = "满意度最小为1")
    @Max(value = 5, message = "满意度最大为5")
    private Integer rating;

    @Size(max = 500, message = "评价内容长度不能超过500个字符")
    private String ratingComment;
}

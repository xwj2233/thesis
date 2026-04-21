package com.property.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ParkingRentDTO {
    @NotNull(message = "业主ID不能为空")
    private Long ownerId;

    @NotBlank(message = "车牌号不能为空")
    private String carNumber;

    @NotNull(message = "租赁开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "租赁结束日期不能为空")
    private LocalDate endDate;
}

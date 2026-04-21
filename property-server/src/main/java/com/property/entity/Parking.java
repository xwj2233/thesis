package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("parking")
public class Parking {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String parkingNo;
    private String area;
    private Integer type;
    private Integer status;
    private Long ownerId;
    private BigDecimal price;
    private BigDecimal rentPrice;
    private String carNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String ownerName;
}

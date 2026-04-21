package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("house")
public class House {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long buildingId;
    private String unitNumber;
    private String roomNumber;
    private Integer floor;
    private BigDecimal area;
    private String houseType;
    private Integer status;
    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
    private LocalDate moveInDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}

package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("fee_type")
public class FeeType {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String typeName;
    private String typeCode;
    private BigDecimal unitPrice;
    private String unit;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}

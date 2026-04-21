package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("fee_bill")
public class FeeBill {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String billNo;
    private Long houseId;
    private Long userId;
    private Long feeTypeId;
    private String billMonth;
    private BigDecimal usageAmount;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private Integer status;
    private LocalDateTime payTime;
    private String payMethod;
    private LocalDate dueDate;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String houseName;
    @TableField(exist = false)
    private String feeTypeName;
}

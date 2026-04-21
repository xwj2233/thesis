package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("visitor")
public class Visitor {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String visitorName;
    private String phone;
    private String idCard;
    private String carNumber;
    private Long visitUserId;
    private Long houseId;
    private String visitReason;
    private LocalDateTime visitTime;
    private LocalDateTime leaveTime;
    private Integer status;
    private Integer approveStatus;
    private Long registerId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String visitUserName;
}

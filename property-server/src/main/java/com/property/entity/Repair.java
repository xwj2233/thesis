package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("repair")
public class Repair {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String repairNo;
    private Long userId;
    private Long houseId;
    private Integer type;
    private String title;
    private String description;
    private String images;
    private Integer status;
    private Long handlerId;
    private LocalDateTime handleTime;
    private LocalDateTime completeTime;
    private String feedback;
    private Integer rating;
    private String ratingComment;
    private Integer timeoutHours;
    private Integer isTimeout;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String handlerName;
}

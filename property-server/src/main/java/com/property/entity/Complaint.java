package com.property.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("complaint")
public class Complaint {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String complaintNo;
    private Long userId;
    private Long houseId;
    private Integer type;
    private String title;
    private String content;
    private String images;
    private Integer status;
    private Long handlerId;
    private LocalDateTime handleTime;
    private String handleResult;
    private LocalDateTime completeTime;
    private Integer rating;
    private String ratingComment;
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

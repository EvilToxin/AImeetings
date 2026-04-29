package com.eviltoxin.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String phone;

    private String userName;

    private String password;

    private String avatarUrl;

    private BigDecimal storageUsed;

    private Integer accountStatus; // 0: 未启用，1: 已启用，2: 禁用

    private Integer loginAttempts; // 登录尝试次数，超过5次则冷却

    private LocalDateTime lastLoginTime;

    private LocalDateTime lockUntilTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private Boolean isDeleted;

}

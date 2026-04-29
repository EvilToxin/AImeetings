package com.eviltoxin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_third_party_bind")
public class UserThirdPartyBind implements Serializable {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer platformType;
    private String platformUserId;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime tokenExpiresAt;
    private Boolean isBound;
    private LocalDateTime bindTime;
    private LocalDateTime lastSyncTime;
    private Boolean isDeleted;
}

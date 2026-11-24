package com.gov.service.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.gov.service.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private Long orgId;
    private Long areaId;
    private String deptName;
    private String userType;
    private Integer status;
    private Integer twoFactorEnabled;
    private String otpSecret;
    private Integer failedCount;
    private LocalDateTime lockUntil;
    private LocalDateTime lastLoginAt;
}

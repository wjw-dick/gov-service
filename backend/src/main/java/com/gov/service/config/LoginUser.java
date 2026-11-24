package com.gov.service.config;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
public class LoginUser implements Serializable {
    private Long userId;
    private String username;
    private String realName;
    private Long tenantId;
    private String tenantCode;
    private String tenantName;
    private String userType = "TENANT";
    private List<String> roleCodes = new ArrayList<>();
    private Set<String> perms = new HashSet<>();
    private Long orgId;
    private Long areaId;
    private String deptName;
}

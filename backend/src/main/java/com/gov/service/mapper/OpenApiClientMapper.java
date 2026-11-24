package com.gov.service.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gov.service.domain.OpenApiClient;
import org.apache.ibatis.annotations.Select;

public interface OpenApiClientMapper extends BaseMapper<OpenApiClient> {

    @InterceptorIgnore(tenantLine = "true")
    @Select("select * from open_api_client where app_key = #{appKey} and status = 1 limit 1")
    OpenApiClient selectByAppKeyIgnoreTenant(String appKey);
}

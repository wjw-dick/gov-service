package com.gov.service.laundry;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.service.common.BizException;
import com.gov.service.common.ErrorCode;
import com.gov.service.common.PageResult;
import com.gov.service.config.UserContext;
import com.gov.service.domain.BizLaundryContent;
import com.gov.service.mapper.BizLaundryContentMapper;
import com.gov.service.support.AuditService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LaundryService {
    private final BizLaundryContentMapper mapper;
    private final AuditService auditService;

    public LaundryService(BizLaundryContentMapper mapper, AuditService auditService) {
        this.mapper = mapper;
        this.auditService = auditService;
    }

    public PageResult<BizLaundryContent> page(int page, int size, String status) {
        LambdaQueryWrapper<BizLaundryContent> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(BizLaundryContent::getStatus, status);
        }
        wrapper.orderByDesc(BizLaundryContent::getCreatedAt);
        Page<BizLaundryContent> result = mapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), page, size);
    }

    public Long save(BizLaundryContent content) {
        if (!StringUtils.hasText(content.getTitle())) {
            throw new BizException("服务名称不能为空");
        }
        if (content.getId() == null) {
            content.setStatus("DRAFT");
            content.setCreatedBy(UserContext.getUserId());
            mapper.insert(content);
        } else {
            BizLaundryContent db = mapper.selectById(content.getId());
            if (db == null) {
                throw new BizException(ErrorCode.NOT_FOUND, "服务内容不存在");
            }
            db.setTitle(content.getTitle());
            db.setCategory(content.getCategory());
            db.setPrice(content.getPrice());
            db.setDescription(content.getDescription());
            db.setImages(content.getImages());
            mapper.updateById(db);
        }
        auditService.success("洗衣服务", "保存服务内容", content.getTitle());
        return content.getId();
    }

    public void publish(Long id) {
        BizLaundryContent content = require(id);
        content.setStatus("PUBLISHED");
        content.setPublishedAt(LocalDateTime.now());
        mapper.updateById(content);
        auditService.success("洗衣服务", "发布服务内容", content.getTitle());
    }

    public void revoke(Long id) {
        BizLaundryContent content = require(id);
        content.setStatus("REVOKED");
        content.setRevokedAt(LocalDateTime.now());
        mapper.updateById(content);
        auditService.success("洗衣服务", "撤回服务内容", content.getTitle());
    }

    public void delete(Long id) {
        mapper.deleteById(id);
    }

    public List<BizLaundryContent> appList() {
        return mapper.selectList(new LambdaQueryWrapper<BizLaundryContent>()
                .eq(BizLaundryContent::getStatus, "PUBLISHED")
                .orderByDesc(BizLaundryContent::getPublishedAt));
    }

    private BizLaundryContent require(Long id) {
        BizLaundryContent content = mapper.selectById(id);
        if (content == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "服务内容不存在");
        }
        return content;
    }
}

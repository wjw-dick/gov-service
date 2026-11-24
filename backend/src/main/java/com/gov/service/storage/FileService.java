package com.gov.service.storage;

import com.gov.service.common.BizException;
import com.gov.service.config.TenantContext;
import com.gov.service.domain.SysFile;
import com.gov.service.mapper.SysFileMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class FileService {
    private static final Set<String> ALLOWED = Set.of(
            "jpg", "jpeg", "png", "gif", "bmp", "webp", "pdf", "doc", "docx", "xls", "xlsx", "txt", "zip");

    private final SysFileMapper fileMapper;

    @Value("${app.storage.local-root}")
    private String localRoot;

    @Value("${app.storage.sign-secret}")
    private String signSecret;

    public FileService(SysFileMapper fileMapper) {
        this.fileMapper = fileMapper;
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(localRoot, "tenants"));
    }

    public Map<String, Object> upload(MultipartFile file, String bizType, boolean sensitive) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        String original = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "file";
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            ext = original.substring(dot + 1).toLowerCase();
        }
        if (!ALLOWED.contains(ext)) {
            throw new BizException("不支持的文件类型：" + ext);
        }
        Long tenantId = TenantContext.getOrZero();
        String relative = "tenants/" + tenantId + "/" + (StringUtils.hasText(bizType) ? bizType : "common")
                + "/" + LocalDate.now() + "/" + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = Paths.get(localRoot).resolve(relative);
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BizException("文件保存失败");
        }
        SysFile record = new SysFile();
        record.setBizType(StringUtils.hasText(bizType) ? bizType : "COMMON");
        record.setFileName(original);
        record.setStorageKey(relative);
        record.setSize(file.getSize());
        record.setContentType(file.getContentType());
        record.setIsSensitive(sensitive ? 1 : 0);
        record.setUploadedBy(com.gov.service.config.UserContext.getUserId());
        fileMapper.insert(record);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", record.getId());
        result.put("name", original);
        result.put("size", record.getSize());
        result.put("contentType", record.getContentType());
        result.put("url", signedUrl(record.getId()));
        return result;
    }

    public String signedUrl(Long id) {
        long expire = System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000;
        String sign = sign(id + "." + expire);
        return "/api/v1/files/view/" + id + "?e=" + expire + "&s=" + sign;
    }

    public SysFile require(Long id, Long expire, String sign) {
        SysFile record = fileMapper.selectById(id);
        if (record == null) {
            throw new BizException("文件不存在");
        }
        if (expire == null || expire < System.currentTimeMillis()) {
            throw new BizException("文件链接已过期");
        }
        if (!sign(id + "." + expire).equalsIgnoreCase(sign == null ? "" : sign)) {
            throw new BizException("文件链接签名无效");
        }
        return record;
    }

    public Path pathOf(SysFile record) {
        return Paths.get(localRoot).resolve(record.getStorageKey()).normalize();
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new BizException("文件签名失败");
        }
    }
}

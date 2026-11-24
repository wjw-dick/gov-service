package com.gov.service.web;

import com.gov.service.common.BizException;
import com.gov.service.common.Result;
import com.gov.service.domain.SysFile;
import com.gov.service.storage.FileService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile file,
                            @RequestParam(required = false) String bizType,
                            @RequestParam(required = false, defaultValue = "false") boolean sensitive) {
        return Result.ok(fileService.upload(file, bizType, sensitive));
    }

    @GetMapping("/view/{id}")
    public ResponseEntity<FileSystemResource> view(@PathVariable Long id,
                                                   @RequestParam(required = false) Long e,
                                                   @RequestParam(required = false) String s) {
        SysFile record = fileService.require(id, e, s);
        java.nio.file.Path path = fileService.pathOf(record);
        if (!Files.exists(path)) {
            throw new BizException("文件已丢失，请联系管理员");
        }
        String type = record.getContentType();
        if (type == null) {
            try {
                type = Files.probeContentType(path);
            } catch (Exception ignored) {
                type = MediaType.APPLICATION_OCTET_STREAM_VALUE;
            }
        }
        String filename = URLEncoder.encode(record.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + filename)
                .contentType(MediaType.parseMediaType(type == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : type))
                .body(new FileSystemResource(path));
    }
}

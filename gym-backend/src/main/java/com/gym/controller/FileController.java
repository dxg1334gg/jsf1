package com.gym.controller;

import com.gym.vo.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileController {
    
    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    
    @Value("${file.upload-path}")
    private String configUploadPath;
    
    private String uploadPath;
    
    @PostConstruct
    public void init() {
        File uploadDir = new File(configUploadPath);
        if (!uploadDir.isAbsolute()) {
            String projectPath = System.getProperty("user.dir");
            uploadPath = projectPath + File.separator + configUploadPath.replace("./", "");
        } else {
            uploadPath = configUploadPath;
        }
        if (!uploadPath.endsWith(File.separator)) {
            uploadPath += File.separator;
        }
        logger.info("文件上传路径初始化完成: {}", uploadPath);
        
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            logger.info("创建上传目录: {}, 结果: {}", uploadPath, created);
        }
    }
    
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        logger.info("开始上传文件，原始文件名: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
        
        if (file.isEmpty()) {
            logger.error("文件为空");
            return Result.error("请选择文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            logger.error("文件名无效");
            return Result.error("文件名无效");
        }
        
        String extension = "";
        int lastDotIndex = originalFilename.lastIndexOf(".");
        if (lastDotIndex > 0) {
            extension = originalFilename.substring(lastDotIndex);
        }
        
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;
        
        String fullPath = uploadPath + datePath + "/";
        logger.info("上传路径: {}", fullPath);
        
        File dir = new File(fullPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            logger.info("创建目录: {}, 结果: {}", fullPath, created);
        }
        
        File targetFile = new File(fullPath + newFilename);
        logger.info("目标文件: {}", targetFile.getAbsolutePath());
        
        try {
            file.transferTo(targetFile);
            logger.info("文件上传成功: {}", targetFile.getAbsolutePath());
        } catch (IOException e) {
            logger.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
        
        String url = "/uploads/" + datePath + "/" + newFilename;
        logger.info("返回URL: {}", url);
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("filename", newFilename);
        
        return Result.success(result);
    }
    
    @GetMapping("/view/{year}/{month}/{day}/{filename}")
    public void viewFile(@PathVariable String year, @PathVariable String month, 
                         @PathVariable String day, @PathVariable String filename,
                         javax.servlet.http.HttpServletResponse response) {
        String filePath = uploadPath + year + "/" + month + "/" + day + "/" + filename;
        logger.info("查看文件: {}", filePath);
        
        File file = new File(filePath);
        
        if (!file.exists()) {
            logger.error("文件不存在: {}", filePath);
            response.setStatus(404);
            return;
        }
        
        String contentType = getContentType(filename);
        response.setContentType(contentType);
        
        try (java.io.FileInputStream fis = new java.io.FileInputStream(file);
             java.io.OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        } catch (IOException e) {
            logger.error("读取文件失败: {}", e.getMessage());
            response.setStatus(500);
        }
    }
    
    private String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "bmp":
                return "image/bmp";
            case "webp":
                return "image/webp";
            default:
                return "application/octet-stream";
        }
    }
}

package com.appsbj.starter.util.core;

import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件工具类
 * 提供文件相关的工具方法
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class FileUtil {
    
    /**
     * 根据文件扩展名获取Content-Type
     * 支持常见的文件类型，包括Office文档、图片、压缩包等
     * 
     * @param extension 文件扩展名（不含点号，如 "pdf", "docx"）
     * @return Content-Type字符串，如果无法识别则返回 "application/octet-stream"
     */
    public static String getContentTypeByExtension(String extension) {
        if (!StringUtils.hasText(extension)) {
            return "application/octet-stream";
        }
        
        switch (extension.toLowerCase()) {
            case "pdf":
                return "application/pdf";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls":
                return "application/vnd.ms-excel";
            case "xlsx":
                return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "ppt":
                return "application/vnd.ms-powerpoint";
            case "pptx":
                return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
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
            case "txt":
                return "text/plain";
            case "html":
            case "htm":
                return "text/html";
            case "css":
                return "text/css";
            case "js":
                return "application/javascript";
            case "json":
                return "application/json";
            case "xml":
                return "application/xml";
            case "zip":
                return "application/zip";
            case "rar":
                return "application/x-rar-compressed";
            case "7z":
                return "application/x-7z-compressed";
            case "tar":
                return "application/x-tar";
            case "gz":
                return "application/gzip";
            default:
                return "application/octet-stream";
        }
    }
    
    /**
     * 获取文件扩展名（不含点号）
     * 
     * @param fileName 文件名
     * @return 文件扩展名，如果没有扩展名则返回空字符串
     */
    public static String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1);
        }
        return "";
    }
    
    /**
     * 获取文件名（不含扩展名）
     * 
     * @param fileName 完整文件名
     * @return 不含扩展名的文件名
     */
    public static String getFileNameWithoutExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(0, lastDotIndex);
        }
        return fileName;
    }
    
    /**
     * 对文件名进行URL编码（用于下载时的文件名）
     * 
     * @param fileName 原始文件名
     * @return URL编码后的文件名
     */
    public static String encodeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        
        try {
            return URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString())
                    .replace("+", "%20"); // 将 + 替换为 %20，更符合标准
        } catch (Exception e) {
            return fileName;
        }
    }
    
    /**
     * 格式化文件大小（字节转换为可读格式）
     * 
     * @param sizeInBytes 文件大小（字节）
     * @return 格式化后的文件大小字符串，如 "1.5 MB"
     */
    public static String formatFileSize(long sizeInBytes) {
        if (sizeInBytes < 0) {
            return "0 B";
        }
        
        if (sizeInBytes < 1024) {
            return sizeInBytes + " B";
        }
        
        double sizeInKB = sizeInBytes / 1024.0;
        if (sizeInKB < 1024) {
            return String.format("%.2f KB", sizeInKB);
        }
        
        double sizeInMB = sizeInKB / 1024.0;
        if (sizeInMB < 1024) {
            return String.format("%.2f MB", sizeInMB);
        }
        
        double sizeInGB = sizeInMB / 1024.0;
        return String.format("%.2f GB", sizeInGB);
    }
}

package com.appsbj.starter.system.entity;

import com.appsbj.starter.base.entity.BaseObj;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * 操作日志实体类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "operation_logs")
public class OperationLog extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    /**
     * 操作用户ID
     */
    @Column(name = "user_id")
    private UUID userId;
    
    /**
     * 操作名称（如：创建合同、删除用户等）
     */
    @NotBlank(message = "操作名称不能为空")
    @Size(max = 100, message = "操作名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String operation;
    
    /**
     * 资源类型（如：user, role, tag等）
     */
    @NotBlank(message = "资源类型不能为空")
    @Size(max = 50, message = "资源类型长度不能超过50个字符")
    @Column(name = "resource_type", nullable = false, length = 50)
    private String resourceType;
    
    /**
     * 资源ID（被操作的资源ID）
     */
    @Column(name = "resource_id", columnDefinition = "uuid")
    private UUID resourceId;
    
    /**
     * 操作详情（JSON格式存储详细信息）
     * 注意：虽然数据库定义为jsonb，但JPA中存储为text更简单
     * 如果需要使用JSONB的高级功能，可以使用@Type注解配置自定义类型转换器
     */
    @Column(name = "details", columnDefinition = "text")
    private String details;
    
    /**
     * IP地址
     */
    @Size(max = 45, message = "IP地址长度不能超过45个字符")
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    /**
     * 用户代理（浏览器信息）
     */
    @Column(name = "user_agent", columnDefinition = "text")
    private String userAgent;
    
    // 构造函数
    public OperationLog() {
        // createdAt 由 BaseObj 的 @CreationTimestamp 自动处理
    }
    
    public OperationLog(String operation, String resourceType) {
        this();
        this.operation = operation;
        this.resourceType = resourceType;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public UUID getUserId() {
        return userId;
    }
    
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    
    public String getOperation() {
        return operation;
    }
    
    public void setOperation(String operation) {
        this.operation = operation;
    }
    
    public String getResourceType() {
        return resourceType;
    }
    
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }
    
    public UUID getResourceId() {
        return resourceId;
    }
    
    public void setResourceId(UUID resourceId) {
        this.resourceId = resourceId;
    }
    
    public String getDetails() {
        return details;
    }
    
    public void setDetails(String details) {
        this.details = details;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getUserAgent() {
        return userAgent;
    }
    
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
    
    @Override
    public String toString() {
        return "OperationLog{" +
                "id=" + id +
                ", operation='" + operation + '\'' +
                ", resourceType='" + resourceType + '\'' +
                ", resourceId=" + resourceId +
                ", userId=" + userId +
                '}';
    }
}

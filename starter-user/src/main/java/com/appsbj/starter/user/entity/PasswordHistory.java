package com.appsbj.starter.user.entity;

import com.appsbj.starter.base.entity.BaseObj;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 密码历史记录实体类
 * 用于记录用户修改密码的历史，防止使用最近N次修改过的密码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "password_history", indexes = {
    @Index(name = "idx_password_history_user_id", columnList = "user_id"),
    @Index(name = "idx_password_history_user_created", columnList = "user_id, created_at")
})
public class PasswordHistory extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false, columnDefinition = "uuid")
    private UUID userId;
    
    /**
     * 密码哈希值（BCrypt加密后的密码）
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    
    /**
     * 创建时间（密码修改时间）
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public PasswordHistory() {
        this.createdAt = LocalDateTime.now();
    }
    
    public PasswordHistory(UUID userId, String passwordHash) {
        this();
        this.userId = userId;
        this.passwordHash = passwordHash;
    }
    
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
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

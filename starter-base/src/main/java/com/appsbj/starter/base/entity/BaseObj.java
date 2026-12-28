package com.appsbj.starter.base.entity;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;

/**
 * 通用基础实体，提供创建时间、更新时间、逻辑删除状态
 * 统一状态定义：
 * - 0 = 启用（ENABLED）
 * - -10 = 禁用（DISABLED）
 * - -1 = 删除（DELETED，逻辑删除）
 *
 *  @author XrSigan
 *  @version 1.0.0
 */
@MappedSuperclass
public abstract class BaseObj implements StatusManageable {

    /**
     * 启用状态常量
     * 表示记录正常可用
     */
    public static final Integer ENABLED = 0;

    /**
     * 禁用状态常量
     * 表示记录被禁用，但可以重新启用
     */
    public static final Integer DISABLED = -10;

    /**
     * 删除状态常量
     * 用于逻辑删除，表示记录已被删除
     */
    public static final Integer DELETED = -1;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "status", nullable = false)
    private Integer status = ENABLED;

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}

package com.appsbj.starter.workflow.entity;

import com.appsbj.starter.base.entity.BaseObj;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.SQLRestriction;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 通用审批记录实体类
 * 用于记录各种业务类型的审批流程
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "approval_records")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class ApprovalRecord extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    /**
     * 业务类型，如：order, expense, leave等
     */
    @NotBlank(message = "业务类型不能为空")
    @Size(max = 50, message = "业务类型长度不能超过50个字符")
    @Column(name = "business_type", nullable = false, length = 50)
    private String businessType;
    
    /**
     * 业务ID，关联具体的业务实体
     */
    @NotNull(message = "业务ID不能为空")
    @Column(name = "business_id", nullable = false)
    private UUID businessId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id")
    private ApprovalNode node;
    
    /**
     * 审批人ID（使用 UUID 类型，兼容 PostgreSQL/MySQL）
     */
    @Column(name = "approver_id")
    private UUID approverId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 20)
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;
    
    @Size(max = 1000, message = "审批意见长度不能超过1000个字符")
    @Column(length = 1000)
    private String comment;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    /**
     * 流程实例ID（Flowable流程实例ID）
     */
    @Column(name = "process_instance_id", length = 64)
    private String processInstanceId;
    
    // 时间与状态字段由 BaseObj 提供
    
    // 审批状态枚举
    public enum ApprovalStatus {
        PENDING("待审批"),
        APPROVED("已通过"),
        REJECTED("已拒绝");
        
        private final String description;
        
        ApprovalStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public ApprovalRecord() {}
    
    public ApprovalRecord(String businessType, UUID businessId, UUID approverId) {
        this.businessType = businessType;
        this.businessId = businessId;
        this.approverId = approverId;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getBusinessType() {
        return businessType;
    }
    
    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }
    
    public UUID getBusinessId() {
        return businessId;
    }
    
    public void setBusinessId(UUID businessId) {
        this.businessId = businessId;
    }
    
    public ApprovalNode getNode() {
        return node;
    }
    
    public void setNode(ApprovalNode node) {
        this.node = node;
    }
    
    public UUID getApproverId() {
        return approverId;
    }
    
    public void setApproverId(UUID approverId) {
        this.approverId = approverId;
    }
    
    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(ApprovalStatus status) {
        this.approvalStatus = status;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
    
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }
    
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
    
    public String getProcessInstanceId() {
        return processInstanceId;
    }
    
    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
    }
    
    // 业务方法
    public boolean isPending() {
        return approvalStatus == ApprovalStatus.PENDING;
    }
    
    public boolean isApproved() {
        return approvalStatus == ApprovalStatus.APPROVED;
    }
    
    public boolean isRejected() {
        return approvalStatus == ApprovalStatus.REJECTED;
    }
    
    public void approve(String comment) {
        this.approvalStatus = ApprovalStatus.APPROVED;
        this.comment = comment;
        this.approvedAt = LocalDateTime.now();
    }
    
    public void reject(String comment) {
        this.approvalStatus = ApprovalStatus.REJECTED;
        this.comment = comment;
        this.approvedAt = LocalDateTime.now();
    }
    
    @Override
    public String toString() {
        return "ApprovalRecord{" +
                "id=" + id +
                ", businessType='" + businessType + '\'' +
                ", businessId=" + businessId +
                ", approverId=" + approverId +
                ", status=" + approvalStatus +
                '}';
    }
}

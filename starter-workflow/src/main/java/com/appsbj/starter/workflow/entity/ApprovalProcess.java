package com.appsbj.starter.workflow.entity;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.user.api.UserInfo;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.SQLRestriction;
 
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 审批流程实体类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "approval_processes")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class ApprovalProcess extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @NotBlank(message = "流程名称不能为空")
    @Size(max = 100, message = "流程名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String name;
    
    @Size(max = 500, message = "流程描述长度不能超过500个字符")
    @Column(length = 500)
    private String description;
    
    /**
     * 流程标识，用于关联业务类型，如：order, expense, leave等
     */
    @NotBlank(message = "流程标识不能为空")
    @Size(max = 100, message = "流程标识长度不能超过100个字符")
    @Column(name = "process_key", nullable = false, length = 100)
    private String processKey;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    /**
     * 创建人ID（使用 UUID 类型，兼容 PostgreSQL/MySQL）
     */
    @Column(name = "created_by")
    private UUID createdById;
    
    // 时间与状态字段由 BaseObj 提供
    
    @OneToMany(mappedBy = "process", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ApprovalNode> nodes = new ArrayList<>();
    
    // 构造函数
    public ApprovalProcess() {}
    
    public ApprovalProcess(String name, String processKey) {
        this.name = name;
        this.processKey = processKey;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getProcessKey() {
        return processKey;
    }
    
    public void setProcessKey(String processKey) {
        this.processKey = processKey;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public UUID getCreatedById() {
        return createdById;
    }
    
    public void setCreatedById(UUID createdById) {
        this.createdById = createdById;
    }
    
    public List<ApprovalNode> getNodes() {
        return nodes;
    }
    
    public void setNodes(List<ApprovalNode> nodes) {
        this.nodes = nodes;
    }
    
    // 业务方法
    public boolean isActive() {
        return isActive != null && isActive;
    }
    
    public void activate() {
        this.isActive = true;
    }
    
    public void deactivate() {
        this.isActive = false;
    }
    
    public void addNode(ApprovalNode node) {
        if (nodes == null) {
            nodes = new ArrayList<>();
        }
        nodes.add(node);
        node.setProcess(this);
    }
    
    public void removeNode(ApprovalNode node) {
        if (nodes != null) {
            nodes.remove(node);
            node.setProcess(null);
        }
    }
    
    public List<ApprovalNode> getSortedNodes() {
        if (nodes == null) {
            return new ArrayList<>();
        }
        return nodes.stream()
                .sorted((n1, n2) -> Integer.compare(n1.getNodeOrder(), n2.getNodeOrder()))
                .collect(java.util.stream.Collectors.toList());
    }
    
    @Override
    public String toString() {
        return "ApprovalProcess{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", processKey='" + processKey + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}

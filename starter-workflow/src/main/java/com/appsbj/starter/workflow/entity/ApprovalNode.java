package com.appsbj.starter.workflow.entity;

import com.appsbj.starter.base.entity.BaseObj;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.SQLRestriction;
 
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 审批节点实体类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "approval_nodes")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class ApprovalNode extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @NotNull(message = "审批流程不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "process_id", nullable = false)
    private ApprovalProcess process;
    
    @NotBlank(message = "节点名称不能为空")
    @Size(max = 100, message = "节点名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String nodeName;
    
    @Column(nullable = false)
    private Integer nodeOrder;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApproverType approverType;
    
    @Column
    private UUID approverId; // 用户ID或角色ID
    
    @Column(nullable = false)
    private Boolean isRequired = true;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "node_type", nullable = false, length = 20)
    private NodeType nodeType = NodeType.APPROVAL;
    
    // 时间与状态字段由 BaseObj 提供
    
    @OneToMany(mappedBy = "node", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ApprovalRecord> approvals = new ArrayList<>();
    
    // 审批人类型枚举
    public enum ApproverType {
        USER("用户"),
        ROLE("角色"),
        DEPARTMENT("部门");
        
        private final String description;
        
        ApproverType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 节点类型枚举
    public enum NodeType {
        APPROVAL("审批节点"),
        COMPLETION("完成节点");
        
        private final String description;
        
        NodeType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public ApprovalNode() {}
    
    public ApprovalNode(String nodeName, Integer nodeOrder, ApproverType approverType) {
        this.nodeName = nodeName;
        this.nodeOrder = nodeOrder;
        this.approverType = approverType;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public ApprovalProcess getProcess() {
        return process;
    }
    
    public void setProcess(ApprovalProcess process) {
        this.process = process;
    }
    
    public String getNodeName() {
        return nodeName;
    }
    
    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
    
    public Integer getNodeOrder() {
        return nodeOrder;
    }
    
    public void setNodeOrder(Integer nodeOrder) {
        this.nodeOrder = nodeOrder;
    }
    
    public ApproverType getApproverType() {
        return approverType;
    }
    
    public void setApproverType(ApproverType approverType) {
        this.approverType = approverType;
    }
    
    public UUID getApproverId() {
        return approverId;
    }
    
    public void setApproverId(UUID approverId) {
        this.approverId = approverId;
    }
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public NodeType getNodeType() {
        return nodeType;
    }
    
    public void setNodeType(NodeType nodeType) {
        this.nodeType = nodeType;
    }
    
    public List<ApprovalRecord> getApprovals() {
        return approvals;
    }
    
    public void setApprovals(List<ApprovalRecord> approvals) {
        this.approvals = approvals;
    }
    
    // 业务方法
    public boolean isUserApprover() {
        return approverType == ApproverType.USER;
    }
    
    public boolean isRoleApprover() {
        return approverType == ApproverType.ROLE;
    }
    
    public boolean isDepartmentApprover() {
        return approverType == ApproverType.DEPARTMENT;
    }
    
    public boolean isApprovalNode() {
        return nodeType == NodeType.APPROVAL;
    }
    
    public boolean isCompletionNode() {
        return nodeType == NodeType.COMPLETION;
    }
    
    @Override
    public String toString() {
        return "ApprovalNode{" +
                "id=" + id +
                ", nodeName='" + nodeName + '\'' +
                ", nodeOrder=" + nodeOrder +
                ", approverType=" + approverType +
                '}';
    }
}

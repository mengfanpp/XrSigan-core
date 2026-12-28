package com.appsbj.starter.user.entity;

import com.appsbj.starter.base.entity.BaseObj;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.SQLRestriction;
import java.util.List;
import java.util.UUID;

/**
 * 组织机构实体类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "organizations")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class Organization extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    @NotBlank(message = "组织机构名称不能为空")
    @Size(max = 200, message = "组织机构名称长度不能超过200个字符")
    @Column(nullable = false, length = 200)
    private String name;
    
    @Size(max = 50, message = "组织机构编码长度不能超过50个字符")
    @Column(name = "org_code", unique = true, length = 50)
    private String orgCode;
    
    /**
     * 组织机构类型。
     * <p>历史库可能仍存 {@code COMPANY}（见旧 MySQL ENUM / PostgreSQL 注释）；
     * 新数据优先使用 {@link #HEADQUARTERS}。勿删除 {@code COMPANY}，否则 Hibernate 读旧行会失败。
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "org_type", nullable = false, length = 20)
    private OrgType orgType = OrgType.DEPARTMENT;
    
    /**
     * 上级组织机构（支持层级结构）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Organization parent;
    
    @Size(max = 100, message = "负责人长度不能超过100个字符")
    @Column(name = "manager", length = 100)
    private String manager;
    
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    @Column(name = "phone", length = 20)
    private String phone;
    
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    @Column(name = "email", length = 100)
    private String email;
    
    @Size(max = 500, message = "地址长度不能超过500个字符")
    @Column(length = 500)
    private String address;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;
    
    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    @Column(columnDefinition = "text")
    private String remarks;
    
    /**
     * 临时字段：用于前端树形展示，存储子组织列表
     * 不映射到数据库
     */
    @Transient
    private List<Organization> children = new java.util.ArrayList<>();
    
    /**
     * 组织机构类型枚举
     */
    public enum OrgType {
        /** @deprecated 历史值，语义等同 {@link #HEADQUARTERS}；保留以兼容已有数据 */
        COMPANY("公司"),
        HEADQUARTERS("总部"),
        BRANCH("分支机构"),
        DEPARTMENT("部门"),
        TEAM("团队"),
        OTHER("其他");

        private final String displayName;

        OrgType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        /** 归一化为当前推荐类型（写库 / 展示时可选用） */
        public OrgType normalized() {
            return this == COMPANY ? HEADQUARTERS : this;
        }
    }
    
    // 构造函数
    public Organization() {}
    
    public Organization(String name, OrgType orgType) {
        this.name = name;
        this.orgType = orgType;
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
    
    public String getOrgCode() {
        return orgCode;
    }
    
    public void setOrgCode(String orgCode) {
        this.orgCode = orgCode;
    }
    
    public OrgType getOrgType() {
        return orgType;
    }
    
    public void setOrgType(OrgType orgType) {
        this.orgType = orgType;
    }
    
    public Organization getParent() {
        return parent;
    }
    
    public void setParent(Organization parent) {
        this.parent = parent;
    }
    
    public String getManager() {
        return manager;
    }
    
    public void setManager(String manager) {
        this.manager = manager;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    public String getRemarks() {
        return remarks;
    }
    
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    public List<Organization> getChildren() {
        return children;
    }
    
    public void setChildren(List<Organization> children) {
        this.children = children != null ? children : new java.util.ArrayList<>();
    }
    
    /**
     * 判断是否有子组织
     */
    public boolean hasChildren() {
        return children != null && !children.isEmpty();
    }
    
    @Override
    public String toString() {
        return "Organization{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", orgCode='" + orgCode + '\'' +
                ", orgType=" + orgType +
                ", status=" + getStatus() +
                '}';
    }
}

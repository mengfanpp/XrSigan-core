package com.appsbj.starter.user.entity;

import com.appsbj.starter.base.entity.BaseObj;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.SQLRestriction;
 
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 权限实体类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "permissions")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class Permission extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    @NotBlank(message = "权限名称不能为空")
    @Size(min = 2, max = 100, message = "权限名称长度必须在2-100个字符之间")
    @Column(unique = true, nullable = false, length = 100)
    private String name;
    
    @Size(max = 500, message = "权限描述长度不能超过500个字符")
    @Column(length = 500)
    private String description;
    
    @NotBlank(message = "资源不能为空")
    @Size(max = 100, message = "资源名称长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String resource;
    
    @NotBlank(message = "操作不能为空")
    @Size(max = 50, message = "操作名称长度不能超过50个字符")
    @Column(nullable = false, length = 50)
    private String action;
    
    // 时间与状态字段由 BaseObj 提供
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "permission_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    // 构造函数
    public Permission() {}
    
    public Permission(String name, String resource, String action) {
        this.name = name;
        this.resource = resource;
        this.action = action;
    }
    
    public Permission(String name, String description, String resource, String action) {
        this.name = name;
        this.description = description;
        this.resource = resource;
        this.action = action;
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
    
    public String getResource() {
        return resource;
    }
    
    public void setResource(String resource) {
        this.resource = resource;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    
    
    public Set<Role> getRoles() {
        return roles;
    }
    
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    
    @Override
    public String toString() {
        return "Permission{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", resource='" + resource + '\'' +
                ", action='" + action + '\'' +
                '}';
    }
}

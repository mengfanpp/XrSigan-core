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
 * 角色实体类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "roles")
@SQLRestriction("status != -1") // status != BaseObj.DELETED (-1)
public class Role extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    /**
     * 角色代码（系统内部标识，不可修改）
     * 如：ADMIN, MANAGER, EMPLOYEE 等
     */
    @Size(max = 50, message = "角色代码长度不能超过50个字符")
    @Column(unique = true, length = 50)
    private String code;
    
    @NotBlank(message = "角色名称不能为空")
    @Size(min = 2, max = 50, message = "角色名称长度必须在2-50个字符之间")
    @Column(nullable = false, length = 50)
    private String name;
    
    @Size(max = 500, message = "角色描述长度不能超过500个字符")
    @Column(length = 500)
    private String description;
    
    // 时间与状态字段由 BaseObj 提供
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users = new HashSet<>();
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();
    
    // 构造函数
    public Role() {}
    
    public Role(String name) {
        this.name = name;
    }
    
    public Role(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }
    
    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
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
    
    
    
    public Set<User> getUsers() {
        return users;
    }
    
    public void setUsers(Set<User> users) {
        this.users = users;
    }
    
    public Set<Permission> getPermissions() {
        return permissions;
    }
    
    public void setPermissions(Set<Permission> permissions) {
        this.permissions = permissions;
    }
    
    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}

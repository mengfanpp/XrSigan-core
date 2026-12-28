package com.appsbj.starter.user.entity;

import com.appsbj.starter.base.entity.BaseObj;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
 
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 用户实体类
 * 注意：所有查询（包括登录）都会自动过滤已删除的用户（status = -1）
 * 已删除的用户不会在正常业务中显示，也不会允许登录
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Entity
@Table(name = "users")
public class User extends BaseObj {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(columnDefinition = "uuid")
    private UUID id;
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度至少6个字符")
    @JsonIgnore
    @Column(nullable = false)
    private String password;
    
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Column(unique = true, nullable = false, length = 100)
    private String email;
    
    @NotBlank(message = "真实姓名不能为空")
    @Size(max = 100, message = "真实姓名长度不能超过100个字符")
    @Column(nullable = false, length = 100)
    private String realName;
    
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    @Column(length = 20)
    private String phone;

    /** 性别：0 女，1 男 */
    @Column
    private Integer gender;
    
    /**
     * 三级部门编码（自下而上）
     * org_code: 第三级（最底层）部门编码
     * org_code_1: 第二级部门编码
     * org_code_2: 第一级（最顶层）部门编码
     */
    @Size(max = 50, message = "部门编码长度不能超过50个字符")
    @Column(name = "org_code", length = 50)
    private String orgCode;
    
    @Size(max = 50, message = "部门编码长度不能超过50个字符")
    @Column(name = "org_code_1", length = 50)
    private String orgCode1;
    
    @Size(max = 50, message = "部门编码长度不能超过50个字符")
    @Column(name = "org_code_2", length = 50)
    private String orgCode2;
    
    @Size(max = 100, message = "职位长度不能超过100个字符")
    @Column(length = 100)
    private String position;
    
    /**
     * 密码最后修改时间
     * 用于判断密码是否过期
     */
    @Column(name = "password_changed_at")
    private java.time.LocalDateTime passwordChangedAt;
    
    /**
     * 是否为超级管理员
     * 1=超级管理员，0=普通用户
     * 超级管理员不能编辑、不能删除
     */
    @Column(name = "is_super_admin", nullable = false)
    private Integer isSuperAdmin = UserConstants.NORMAL_USER_FLAG;
    
    // 逻辑删除/状态字段由 BaseObj 提供：status(0正常，-1删除)
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    /**
     * 三级部门名称（用于显示，不映射到数据库）
     * 通过关联查询 organizations 表获取
     */
    @Transient
    private String orgName;
    
    @Transient
    private String orgName1;
    
    @Transient
    private String orgName2;
    
    // 构造函数
    public User() {}
    
    public User(String username, String email, String realName) {
        this.username = username;
        this.email = email;
        this.realName = realName;
    }
    
    // Getter和Setter方法
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getRealName() {
        return realName;
    }
    
    public void setRealName(String realName) {
        this.realName = realName;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }
    
    public String getOrgCode() {
        return orgCode;
    }
    
    public void setOrgCode(String orgCode) {
        this.orgCode = orgCode;
    }
    
    public String getOrgCode1() {
        return orgCode1;
    }
    
    public void setOrgCode1(String orgCode1) {
        this.orgCode1 = orgCode1;
    }
    
    public String getOrgCode2() {
        return orgCode2;
    }
    
    public void setOrgCode2(String orgCode2) {
        this.orgCode2 = orgCode2;
    }
    
    public String getOrgName() {
        return orgName;
    }
    
    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }
    
    public String getOrgName1() {
        return orgName1;
    }
    
    public void setOrgName1(String orgName1) {
        this.orgName1 = orgName1;
    }
    
    public String getOrgName2() {
        return orgName2;
    }
    
    public void setOrgName2(String orgName2) {
        this.orgName2 = orgName2;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }
    
    public java.time.LocalDateTime getPasswordChangedAt() {
        return passwordChangedAt;
    }
    
    public void setPasswordChangedAt(java.time.LocalDateTime passwordChangedAt) {
        this.passwordChangedAt = passwordChangedAt;
    }
    
    public Integer getIsSuperAdmin() {
        return isSuperAdmin;
    }
    
    public void setIsSuperAdmin(Integer isSuperAdmin) {
        this.isSuperAdmin = isSuperAdmin;
    }
    
    /**
     * 判断是否为超级管理员
     * @return true表示是超级管理员，false表示普通用户
     */
    public boolean isSuperAdmin() {
        return isSuperAdmin != null && isSuperAdmin == UserConstants.SUPER_ADMIN_FLAG;
    }
    
    /**
     * 设置用户为超级管理员
     */
    public void setAsSuperAdmin() {
        this.isSuperAdmin = UserConstants.SUPER_ADMIN_FLAG;
    }
    
    /**
     * 设置用户为普通用户
     */
    public void setAsNormalUser() {
        this.isSuperAdmin = UserConstants.NORMAL_USER_FLAG;
    }
    
    
    
    public Set<Role> getRoles() {
        return roles;
    }
    
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    
    // 业务方法
    /**
     * 判断用户是否启用
     * @return true表示启用（status == 0），false表示禁用或已删除
     */
    public boolean isEnabled() {
        return getStatus() != null && getStatus() == BaseObj.ENABLED;
    }
    
    /**
     * 启用用户
     * 设置状态为 0（启用）
     */
    public void enable() {
        setStatus(BaseObj.ENABLED);
    }
    
    /**
     * 禁用用户
     * 设置状态为 -10（禁用），而不是 -1（删除）
     * 禁用用户可以重新启用，删除用户则不能
     */
    public void disable() {
        setStatus(BaseObj.DISABLED);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", realName='" + realName + '\'' +
                ", status=" + getStatus() +
                '}';
    }
}

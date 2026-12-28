package com.appsbj.starter.user.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 用户服务接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface UserService extends BaseService<User, UUID>, UserDetailsService {

    /**
     * 根据ID查找用户
     * 
     * @param id 用户ID
     * @return 用户对象Optional
     */
    Optional<User> findByIdOptional(String id);
    
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户对象
     */
    User findByUsername(String username);
    
    /**
     * 根据邮箱查找用户
     * 
     * @param email 邮箱
     * @return 用户对象
     */
    User findByEmail(String email);
    
    /**
     * 根据条件查找用户
     * 
     * @param keyword 关键词（用户名、真实姓名、邮箱）
     * @param department 部门名称（用于查询组织机构）
     * @param status 状态
     * @param pageable 分页参数
     * @return 用户分页对象
     */
    Page<User> findUsers(String keyword, String department, Integer status, Pageable pageable);
    
    /**
     * 填充用户的部门名称（orgName, orgName1, orgName2）
     * 根据用户的 orgCode, orgCode1, orgCode2 从 organizations 表查询对应的名称
     * 
     * @param users 用户列表
     */
    void fillOrganizationNames(List<User> users);

    /**
     * 检查用户名是否存在
     * 
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查用户名是否存在（排除指定ID）
     * 
     * @param username 用户名
     * @param id 要排除的用户ID
     * @return 是否存在
     */
    boolean existsByUsernameAndIdNot(String username, String id);
    
    /**
     * 检查邮箱是否存在
     * 
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查邮箱是否存在（排除指定ID）
     * 
     * @param email 邮箱
     * @param id 要排除的用户ID
     * @return 是否存在
     */
    boolean existsByEmailAndIdNot(String email, String id);
    
    /**
     * 根据状态统计用户数量
     * 
     * @param status 状态
     * @return 用户数量
     */
    long countByStatus(Integer status);
    
    /**
     * 更新用户密码
     * 
     * @param userId 用户ID
     * @param newPassword 新密码
     */
    void updatePassword(String userId, String newPassword);
    
    /**
     * 更新用户状态
     * 
     * @param userId 用户ID
     * @param status 状态
     */
    void updateStatus(String userId, Integer status);
    
    /**
     * 验证用户密码
     * 
     * @param user 用户
     * @param rawPassword 原始密码
     * @return 密码是否正确
     */
    boolean checkPassword(User user, String rawPassword);
    
    /**
     * 更新用户密码（包含验证、历史检查等）
     * 
     * @param user 用户对象
     * @param newPassword 新密码（原始密码，未加密）
     * @param skipHistoryCheck 是否跳过历史检查（用于管理员重置密码等场景）
     * @return 错误信息，如果为null表示成功
     */
    String updatePassword(User user, String newPassword, boolean skipHistoryCheck);
    
    /**
     * 根据ID列表批量查找用户
     * 
     * @param ids 用户ID集合
     * @return 用户列表
     */
    List<User> findAllById(java.util.Set<UUID> ids);
}

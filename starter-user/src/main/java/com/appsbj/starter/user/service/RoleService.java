package com.appsbj.starter.user.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.user.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * 角色服务接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface RoleService extends BaseService<Role, UUID> {

    
    /**
     * 根据名称查找角色
     * 
     * @param name 角色名称
     * @return 角色对象
     */
    Role findByName(String name);
    
    /**
     * 根据名称模糊查询角色
     * 
     * @param name 角色名称关键字
     * @return 角色列表
     */
    List<Role> findByNameContaining(String name);
    
    /**
     * 根据名称模糊查询角色（分页）
     * 
     * @param name 角色名称关键字
     * @param pageable 分页参数
     * @return 角色分页对象
     */
    Page<Role> findByNameContaining(String name, Pageable pageable);
    
    /**
     * 检查角色名称是否存在
     * 
     * @param name 角色名称
     * @return 是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查角色名称是否存在（排除指定ID）
     * 
     * @param name 角色名称
     * @param id 要排除的角色ID
     * @return 是否存在
     */
    boolean existsByNameAndIdNot(String name, String id);
    
    /**
     * 检查角色是否被用户使用
     * 
     * @param id 角色ID
     * @return 是否被使用
     */
    boolean isUsedByUsers(String id);

    /**
     * 根据用户ID查找角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> findByUserId(String userId);

    /**
     * 根据权限ID查找角色
     * 
     * @param permissionId 权限ID
     * @return 角色列表
     */
    List<Role> findByPermissionId(String permissionId);
}

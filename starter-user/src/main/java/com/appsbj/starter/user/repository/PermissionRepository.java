package com.appsbj.starter.user.repository;

import com.appsbj.starter.user.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 权限Repository接口
 *
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {
    
    /**
     * 查找所有未删除的权限
     * 
     * @param status 要排除的状态（-1表示已删除）
     * @return 权限列表
     */
    @Query("SELECT p FROM Permission p WHERE p.status != :status ORDER BY p.resource, p.action")
    List<Permission> findByStatusNot(@Param("status") Integer status);
    
    /**
     * 根据权限名称查找权限（排除已删除）
     * 
     * @param name 权限名称
     * @return 权限对象Optional
     */
    @Query("SELECT p FROM Permission p WHERE p.name = :name AND p.status != -1")
    java.util.Optional<Permission> findByName(@Param("name") String name);
    
    /**
     * 查找所有未删除的权限
     * 
     * @return 权限列表
     */
    @Query("SELECT p FROM Permission p WHERE p.status != -1 ORDER BY p.resource, p.action")
    List<Permission> findAllNotDeleted();
    
    /**
     * 根据资源和操作查找权限（排除已删除）
     * 用于权限检查，提高查询效率
     * 
     * @param resource 资源名称
     * @param action 操作名称
     * @return 权限对象Optional
     */
    @Query("SELECT p FROM Permission p WHERE p.resource = :resource AND p.action = :action AND p.status != -1")
    Optional<Permission> findByResourceAndAction(@Param("resource") String resource, @Param("action") String action);
    
    /**
     * 根据资源查找所有权限（排除已删除）
     * 用于调试，列出某个资源下的所有可用权限
     * 
     * @param resource 资源名称
     * @return 权限列表
     */
    @Query("SELECT p FROM Permission p WHERE p.resource = :resource AND p.status != -1 ORDER BY p.action")
    List<Permission> findByResource(@Param("resource") String resource);
    
    /**
     * 根据ID列表批量查找权限（排除已删除）
     * 用于批量查询权限，避免N+1查询问题
     * 
     * @param ids 权限ID列表
     * @return 权限列表
     */
    @Query("SELECT p FROM Permission p WHERE p.id IN :ids AND p.status != -1")
    List<Permission> findAllByIdAndStatusNotDeleted(@Param("ids") java.util.Set<UUID> ids);
}

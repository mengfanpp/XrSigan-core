package com.appsbj.starter.user.repository;

import com.appsbj.starter.user.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 角色数据访问层
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    
    /**
     * 根据名称查找角色（排除已删除）
     * 
     * @param name 角色名称
     * @return 角色对象
     */
    @Query("SELECT r FROM Role r WHERE r.name = :name AND r.status != -1")
    Optional<Role> findByName(@Param("name") String name);
    
    /**
     * 根据代码查找角色（用于系统内部标识查找，如 ADMIN，排除已删除）
     * 
     * @param code 角色代码
     * @return 角色对象
     */
    @Query("SELECT r FROM Role r WHERE r.code = :code AND r.status != -1")
    Optional<Role> findByCode(@Param("code") String code);
    
    /**
     * 根据名称模糊查询角色（排除已删除）
     * 
     * @param name 角色名称关键字
     * @return 角色列表
     */
    @Query("SELECT r FROM Role r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')) AND r.status != -1 ORDER BY r.name")
    List<Role> findByNameContainingIgnoreCaseOrderByNameAsc(@Param("name") String name);
    
    /**
     * 根据名称模糊查询角色（分页，排除已删除）
     * 
     * @param name 角色名称关键字
     * @param pageable 分页参数
     * @return 角色分页对象
     */
    @Query("SELECT r FROM Role r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')) AND r.status != -1 ORDER BY r.name")
    Page<Role> findByNameContainingIgnoreCaseOrderByNameAsc(@Param("name") String name, Pageable pageable);
    
    /**
     * 检查角色名称是否存在（排除指定ID和已删除）
     * 
     * @param name 角色名称
     * @param id 要排除的角色ID
     * @return 是否存在
     */
    @Query("SELECT COUNT(r) > 0 FROM Role r WHERE r.name = :name AND r.id != :id AND r.status != -1")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") UUID id);
    
    /**
     * 根据用户ID查找角色（排除已删除）
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId AND r.status != -1 ORDER BY r.name")
    List<Role> findByUsersId(@Param("userId") UUID userId);
    
    /**
     * 根据权限ID查找角色（排除已删除）
     * 
     * @param permissionId 权限ID
     * @return 角色列表
     */
    @Query("SELECT r FROM Role r JOIN r.permissions p WHERE p.id = :permissionId AND r.status != -1 ORDER BY r.name")
    List<Role> findByPermissionsId(@Param("permissionId") UUID permissionId);
    
    /**
     * 查找所有未删除的角色
     * 
     * @return 角色列表
     */
    @Query("SELECT r FROM Role r WHERE r.status != -1 ORDER BY r.name")
    List<Role> findAllNotDeleted();
}

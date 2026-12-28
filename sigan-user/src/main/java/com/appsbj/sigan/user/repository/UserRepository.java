package com.appsbj.sigan.user.repository;

import com.appsbj.sigan.user.entity.User;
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
 * 用户数据访问接口
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    /**
     * 根据用户名查找用户（排除已删除）
     * 
     * @param username 用户名
     * @return 用户对象
     */
    @Query("SELECT u FROM User u WHERE u.username = :username AND u.status != -1")
    Optional<User> findByUsername(@Param("username") String username);
    
    /**
     * 根据邮箱查找用户（排除已删除）
     * 
     * @param email 邮箱
     * @return 用户对象
     */
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.status != -1")
    Optional<User> findByEmail(@Param("email") String email);
    
    /**
     * 检查用户名是否存在（排除已删除）
     * 
     * @param username 用户名
     * @return 是否存在
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.username = :username AND u.status != -1")
    boolean existsByUsername(@Param("username") String username);
    
    /**
     * 检查邮箱是否存在（排除已删除）
     * 
     * @param email 邮箱
     * @return 是否存在
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email AND u.status != -1")
    boolean existsByEmail(@Param("email") String email);
    
    /**
     * 检查用户名是否存在（排除指定ID和已删除）
     * 
     * @param username 用户名
     * @param id 要排除的用户ID
     * @return 是否存在
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.username = :username AND u.id != :id AND u.status != -1")
    boolean existsByUsernameAndIdNot(@Param("username") String username, @Param("id") UUID id);
    
    /**
     * 检查邮箱是否存在（排除指定ID和已删除）
     * 
     * @param email 邮箱
     * @param id 要排除的用户ID
     * @return 是否存在
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email AND u.id != :id AND u.status != -1")
    boolean existsByEmailAndIdNot(@Param("email") String email, @Param("id") UUID id);
    
    /**
     * 根据状态查找用户（排除已删除）
     * 
     * @param status 状态
     * @return 用户列表
     */
    @Query("SELECT u FROM User u WHERE u.status = :status AND u.status != -1 ORDER BY u.createdAt DESC")
    List<User> findByStatus(@Param("status") Integer status);
    
    /**
     * 根据状态查找用户（分页，排除已删除）
     * 
     * @param status 状态
     * @param pageable 分页参数
     * @return 用户分页对象
     */
    @Query("SELECT u FROM User u WHERE u.status = :status AND u.status != -1 ORDER BY u.createdAt DESC")
    Page<User> findByStatus(@Param("status") Integer status, Pageable pageable);
    
    /**
     * 根据状态统计用户数量（排除已删除）
     * 
     * @param status 状态
     * @return 用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status AND u.status != -1")
    long countByStatus(@Param("status") Integer status);
    
    /**
     * 根据关键词查找用户ID列表（用户名或真实姓名模糊匹配，排除已删除）
     * 用于操作日志查询，只返回ID列表以提高性能
     * 
     * @param keyword 关键词
     * @return 匹配的用户ID列表
     */
    @Query("SELECT u.id FROM User u WHERE " +
           "u.status != -1 AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.realName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<UUID> findUserIdsByKeyword(@Param("keyword") String keyword);
    
    /**
     * 根据关键词搜索用户（用户名、真实姓名、邮箱，排除已删除）
     * 
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 用户分页对象
     */
    @Query("SELECT u FROM User u WHERE " +
           "u.status != -1 AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.realName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY u.createdAt DESC")
    Page<User> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据用户名查找用户，并加载角色和权限（使用JOIN FETCH避免懒加载异常）
     * 排除已删除的用户
     * 
     * @param username 用户名
     * @return 用户对象（包含角色和权限）
     */
    @Query("SELECT DISTINCT u FROM User u " +
           "LEFT JOIN FETCH u.roles r " +
           "LEFT JOIN FETCH r.permissions p " +
           "WHERE u.username = :username AND u.status != -1")
    Optional<User> findByUsernameWithRolesAndPermissions(@Param("username") String username);
    
    /**
     * 查找所有未删除的用户
     * 
     * @return 用户列表
     */
    @Query("SELECT u FROM User u WHERE u.status != -1 ORDER BY u.createdAt DESC")
    List<User> findAllNotDeleted();
    
    /**
     * 分页查找所有未删除的用户
     * 
     * @param pageable 分页参数
     * @return 用户分页对象
     */
    @Query("SELECT u FROM User u WHERE u.status != -1 ORDER BY u.createdAt DESC")
    Page<User> findAllNotDeleted(Pageable pageable);
    
    /**
     * 根据ID列表查找未删除的用户
     * 
     * @param ids 用户ID列表
     * @return 用户列表
     */
    @Query("SELECT u FROM User u WHERE u.id IN :ids AND u.status != -1 ORDER BY u.createdAt DESC")
    List<User> findAllByIdAndStatusNotDeleted(@Param("ids") java.util.Set<UUID> ids);
    
    /**
     * 根据部门名称查询用户（通过组织机构编码范围查询）
     * 先根据部门名称从 organizations 表查询到 org_code，然后查询 org_code, org_code_1, org_code_2 在这个范围内的用户
     * 
     * @param keyword 关键词（用户名、真实姓名、邮箱）
     * @param orgCode 组织机构编码（用于匹配 org_code, org_code_1, org_code_2）
     * @param pageable 分页参数
     * @return 用户分页对象
     */
    @Query("SELECT u FROM User u WHERE u.status != -1 AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.realName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))) AND " +
           "(:orgCode IS NULL OR :orgCode = '' OR " +
           "u.orgCode = :orgCode OR u.orgCode1 = :orgCode OR u.orgCode2 = :orgCode) " +
           "ORDER BY u.createdAt DESC")
    Page<User> findByKeywordAndOrgCode(@Param("keyword") String keyword, 
                                       @Param("orgCode") String orgCode, 
                                       Pageable pageable);
    
    /**
     * 根据部门名称查询用户（通过组织机构编码范围查询，带状态筛选）
     * 
     * @param keyword 关键词（用户名、真实姓名、邮箱）
     * @param orgCode 组织机构编码（用于匹配 org_code, org_code_1, org_code_2）
     * @param status 状态
     * @param pageable 分页参数
     * @return 用户分页对象
     */
    @Query("SELECT u FROM User u WHERE u.status != -1 AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.realName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))) AND " +
           "(:orgCode IS NULL OR :orgCode = '' OR " +
           "u.orgCode = :orgCode OR u.orgCode1 = :orgCode OR u.orgCode2 = :orgCode) AND " +
           "(:status IS NULL OR u.status = :status) " +
           "ORDER BY u.createdAt DESC")
    Page<User> findByKeywordAndOrgCodeAndStatus(@Param("keyword") String keyword, 
                                                @Param("orgCode") String orgCode, 
                                                @Param("status") Integer status, 
                                                Pageable pageable);

    /**
     * 按角色代码或角色名称查找未删除用户，并加载角色。
     *
     * @param roleCode 角色代码或名称
     * @return 用户列表
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles r "
            + "WHERE u.status != -1 AND EXISTS ("
            + "SELECT 1 FROM User u2 JOIN u2.roles r2 "
            + "WHERE u2 = u AND (r2.code = :roleCode OR r2.name = :roleCode)) "
            + "ORDER BY u.createdAt DESC")
    List<User> findByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 按部门编码查找未删除用户，并加载角色。
     * 匹配 {@code orgCode}、{@code orgCode1}、{@code orgCode2}。
     *
     * @param orgCode 组织机构编码
     * @return 用户列表
     */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.roles "
            + "WHERE u.status != -1 AND "
            + "(u.orgCode = :orgCode OR u.orgCode1 = :orgCode OR u.orgCode2 = :orgCode) "
            + "ORDER BY u.createdAt DESC")
    List<User> findByOrganizationCode(@Param("orgCode") String orgCode);
}

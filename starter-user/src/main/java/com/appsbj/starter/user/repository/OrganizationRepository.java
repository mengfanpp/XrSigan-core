package com.appsbj.starter.user.repository;

import com.appsbj.starter.user.entity.Organization;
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
 * 组织机构数据访问层
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
    
    /**
     * 根据名称查找组织机构
     * 
     * @param name 组织机构名称
     * @return 组织机构对象
     */
    @Query("SELECT o FROM Organization o WHERE o.name = :name AND o.status != -1")
    Optional<Organization> findByName(@Param("name") String name);
    
    /**
     * 根据编码查找组织机构
     * 
     * @param orgCode 组织机构编码
     * @return 组织机构对象
     */
    @Query("SELECT o FROM Organization o WHERE o.orgCode = :orgCode AND o.status != -1")
    Optional<Organization> findByOrgCode(@Param("orgCode") String orgCode);
    
    /**
     * 根据上级组织机构查找子组织
     * 
     * @param parent 上级组织机构
     * @return 子组织机构列表
     */
    @Query("SELECT o FROM Organization o WHERE o.parent = :parent AND o.status != -1 ORDER BY o.sortOrder, o.name")
    List<Organization> findByParent(@Param("parent") Organization parent);
    
    /**
     * 查找所有顶级组织（没有上级的组织）
     * 
     * @return 顶级组织机构列表
     */
    @Query("SELECT o FROM Organization o WHERE o.parent IS NULL AND o.status != -1 ORDER BY o.sortOrder, o.name")
    List<Organization> findTopLevelOrganizations();
    
    /**
     * 根据关键词搜索（名称、编码、负责人、电话、邮箱）
     * 
     * @param keyword 关键词
     * @return 组织机构列表
     */
    @Query("SELECT o FROM Organization o WHERE o.status != -1 AND " +
           "(o.name LIKE %:keyword% OR o.orgCode LIKE %:keyword% OR " +
           "o.manager LIKE %:keyword% OR o.phone LIKE %:keyword% OR o.email LIKE %:keyword%) " +
           "ORDER BY o.sortOrder, o.name")
    List<Organization> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * 根据关键词和类型搜索（分页）
     * 
     * @param keyword 关键词
     * @param orgType 组织机构类型
     * @param pageable 分页参数
     * @return 组织机构分页对象
     */
    @Query("SELECT o FROM Organization o WHERE o.status != -1 AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "(o.name LIKE %:keyword% OR o.orgCode LIKE %:keyword% OR " +
           "o.manager LIKE %:keyword% OR o.phone LIKE %:keyword% OR o.email LIKE %:keyword%)) AND " +
           "(:orgType IS NULL OR o.orgType = :orgType) " +
           "ORDER BY o.sortOrder, o.name")
    Page<Organization> findByKeywordAndOrgType(@Param("keyword") String keyword,
                                              @Param("orgType") Organization.OrgType orgType,
                                              Pageable pageable);
    
    /**
     * 检查组织机构名称是否存在（排除指定ID）
     * 
     * @param name 组织机构名称
     * @param id 要排除的组织机构ID
     * @return 是否存在
     */
    @Query("SELECT COUNT(o) > 0 FROM Organization o WHERE o.name = :name AND o.id != :id AND o.status != -1")
    boolean existsByNameAndIdNot(@Param("name") String name, @Param("id") UUID id);
    
    /**
     * 检查组织机构编码是否存在（排除指定ID）
     * 
     * @param orgCode 组织机构编码
     * @param id 要排除的组织机构ID
     * @return 是否存在
     */
    @Query("SELECT COUNT(o) > 0 FROM Organization o WHERE o.orgCode = :orgCode AND o.id != :id AND o.status != -1")
    boolean existsByOrgCodeAndIdNot(@Param("orgCode") String orgCode, @Param("id") UUID id);
    
    /**
     * 查找所有未删除的组织机构（用于下拉选择）
     * 使用JOIN FETCH确保parent关系被加载
     * 
     * @return 组织机构列表
     */
    @Query("SELECT DISTINCT o FROM Organization o LEFT JOIN FETCH o.parent WHERE o.status != -1 ORDER BY o.sortOrder, o.name")
    List<Organization> findAllNotDeleted();
}

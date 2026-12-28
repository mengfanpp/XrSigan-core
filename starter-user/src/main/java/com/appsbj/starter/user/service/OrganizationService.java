package com.appsbj.starter.user.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.user.entity.Organization;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

/**
 * 组织机构服务接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface OrganizationService extends BaseService<Organization, UUID> {
    
    /**
     * 根据名称查找组织机构
     * 
     * @param name 组织机构名称
     * @return 组织机构对象
     */
    Organization findByName(String name);
    
    /**
     * 根据编码查找组织机构
     * 
     * @param orgCode 组织机构编码
     * @return 组织机构对象
     */
    Organization findByOrgCode(String orgCode);
    
    /**
     * 根据关键词搜索组织机构
     * 
     * @param keyword 关键词
     * @param orgType 组织机构类型（可选）
     * @param pageable 分页参数
     * @return 组织机构分页对象
     */
    Page<Organization> searchOrganizations(String keyword, Organization.OrgType orgType, Pageable pageable);
    
    /**
     * 检查组织机构名称是否存在
     * 
     * @param name 组织机构名称
     * @return 是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查组织机构名称是否存在（排除指定ID）
     * 
     * @param name 组织机构名称
     * @param id 要排除的组织机构ID
     * @return 是否存在
     */
    boolean existsByNameAndIdNot(String name, String id);
    
    /**
     * 检查组织机构编码是否存在（排除指定ID）
     * 
     * @param orgCode 组织机构编码
     * @param id 要排除的组织机构ID
     * @return 是否存在
     */
    boolean existsByOrgCodeAndIdNot(String orgCode, String id);
    
    /**
     * 查找所有未删除的组织机构（用于下拉选择）
     * 
     * @return 组织机构列表
     */
    List<Organization> findAllNotDeleted();
    
    /**
     * 查找所有顶级组织（没有上级的组织）
     * 
     * @return 顶级组织机构列表
     */
    List<Organization> findTopLevelOrganizations();
    
    /**
     * 根据上级组织机构查找子组织
     * 
     * @param parentId 上级组织机构ID
     * @return 子组织机构列表
     */
    List<Organization> findByParentId(UUID parentId);
}

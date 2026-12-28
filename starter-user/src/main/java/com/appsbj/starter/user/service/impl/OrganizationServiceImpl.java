package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.user.entity.Organization;
import com.appsbj.starter.user.repository.OrganizationRepository;
import com.appsbj.starter.user.service.OrganizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 组织机构服务实现类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class OrganizationServiceImpl extends BaseServiceImpl<Organization, UUID, OrganizationRepository> implements OrganizationService {
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    public OrganizationServiceImpl(OrganizationRepository organizationRepository) {
        super(organizationRepository);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Organization findByName(String name) {
        return organizationRepository.findByName(name).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Organization findByOrgCode(String orgCode) {
        if (orgCode == null || orgCode.trim().isEmpty()) {
            return null;
        }
        return organizationRepository.findByOrgCode(orgCode).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Organization> searchOrganizations(String keyword, Organization.OrgType orgType, Pageable pageable) {
        String keywordStr = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        return organizationRepository.findByKeywordAndOrgType(keywordStr, orgType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return organizationRepository.findByName(name).isPresent();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndIdNot(String name, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return organizationRepository.existsByNameAndIdNot(name, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByOrgCodeAndIdNot(String orgCode, String id) {
        if (orgCode == null || orgCode.trim().isEmpty()) {
            return false;
        }
        try {
            UUID uuid = UUID.fromString(id);
            return organizationRepository.existsByOrgCodeAndIdNot(orgCode, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Organization> findAllNotDeleted() {
        return organizationRepository.findAllNotDeleted();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Organization> findTopLevelOrganizations() {
        return organizationRepository.findTopLevelOrganizations();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Organization> findByParentId(UUID parentId) {
        if (parentId == null) {
            return findTopLevelOrganizations();
        }
        Organization parent = findById(parentId);
        if (parent == null) {
            return List.of();
        }
        return organizationRepository.findByParent(parent);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Organization> findAll(Pageable pageable) {
        return organizationRepository.findByKeywordAndOrgType(null, null, pageable);
    }
}

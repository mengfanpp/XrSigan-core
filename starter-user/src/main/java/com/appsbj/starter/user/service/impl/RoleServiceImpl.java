package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.user.entity.Role;
import com.appsbj.starter.user.repository.RoleRepository;
import com.appsbj.starter.user.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 角色服务实现类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class RoleServiceImpl extends BaseServiceImpl<Role, UUID, RoleRepository> implements RoleService {
    
    @Autowired
    private RoleRepository roleRepository;
    
    public RoleServiceImpl(RoleRepository roleRepository) {
        super(roleRepository);
    }

    
    @Override
    @Transactional(readOnly = true)
    public Role findByName(String name) {
        return roleRepository.findByName(name).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> findByNameContaining(String name) {
        return roleRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Role> findByNameContaining(String name, Pageable pageable) {
        return roleRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        boolean exists = roleRepository.findByName(name).isPresent();
        logger.debug("检查角色名称是否存在: {} -> {}", name, exists);
        return exists;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndIdNot(String name, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return roleRepository.existsByNameAndIdNot(name, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    
    @Override
    @Transactional(readOnly = true)
    public boolean isUsedByUsers(String id) {
        Role role = findById(UUID.fromString(id));
        return role != null && !role.getUsers().isEmpty();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> findByUserId(String userId) {
        try {
            UUID uuid = UUID.fromString(userId);
            return roleRepository.findByUsersId(uuid);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> findByPermissionId(String permissionId) {
        try {
            UUID uuid = UUID.fromString(permissionId);
            return roleRepository.findByPermissionsId(uuid);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }
}

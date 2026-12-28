package com.appsbj.starter.workflow.service.impl;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.workflow.entity.ApprovalProcess;
import com.appsbj.starter.workflow.repository.ApprovalProcessRepository;
import com.appsbj.starter.workflow.service.ApprovalProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 审批流程Service实现类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
@ConditionalOnProperty(prefix = "app.workflow", name = "enabled", havingValue = "true")
public class ApprovalProcessServiceImpl extends BaseServiceImpl<ApprovalProcess, UUID, ApprovalProcessRepository> 
        implements ApprovalProcessService {
    
    @Autowired
    private ApprovalProcessRepository processRepository;
    
    public ApprovalProcessServiceImpl(ApprovalProcessRepository processRepository) {
        super(processRepository);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ApprovalProcess> findAll() {
        return processRepository.findAll().stream()
                .filter(p -> p.getStatus() == null || p.getStatus() != BaseObj.DELETED)
                .collect(java.util.stream.Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<ApprovalProcess> findAll(org.springframework.data.domain.Pageable pageable) {
        // 使用自定义查询方法过滤已删除记录
        return processRepository.findAllNotDeleted(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApprovalProcess findById(UUID id) {
        ApprovalProcess process = processRepository.findById(id).orElse(null);
        if (process != null && process.getStatus() != null && process.getStatus() == BaseObj.DELETED) {
            return null; // 已删除的记录返回null
        }
        return process;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<ApprovalProcess> findByIdOptional(String id) {
        try {
            UUID uuid = UUID.fromString(id);
            ApprovalProcess process = findById(uuid);
            return process != null ? Optional.of(process) : Optional.empty();
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public ApprovalProcess findByName(String name) {
        return processRepository.findByName(name).orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return processRepository.existsByName(name);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndIdNot(String name, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return processRepository.existsByNameAndIdNot(name, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ApprovalProcess> findByProcessKey(String processKey) {
        return processRepository.findByProcessKey(processKey);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ApprovalProcess> findActiveProcessesByProcessKey(String processKey) {
        return processRepository.findByProcessKeyAndIsActiveTrue(processKey);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ApprovalProcess> findActiveProcesses() {
        return processRepository.findByIsActiveTrue();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalProcess> findActiveProcesses(Pageable pageable) {
        return processRepository.findByIsActiveTrue(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ApprovalProcess> searchProcesses(String keyword, Pageable pageable) {
        return processRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public ApprovalProcess toggleStatus(UUID id) {
        ApprovalProcess process = findById(id);
        if (process != null) {
            process.setIsActive(!process.getIsActive());
            return save(process);
        }
        return null;
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countActiveProcesses() {
        return processRepository.countByIsActiveTrue();
    }
}

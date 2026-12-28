package com.appsbj.starter.workflow.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.workflow.entity.ApprovalProcess;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 审批流程Service接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface ApprovalProcessService extends BaseService<ApprovalProcess, UUID> {
    
    /**
     * 根据ID查找流程
     * 
     * @param id 流程ID
     * @return 流程对象Optional
     */
    Optional<ApprovalProcess> findByIdOptional(String id);
    
    /**
     * 根据名称查找流程
     */
    ApprovalProcess findByName(String name);
    
    /**
     * 检查名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查名称是否存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, String id);
    
    /**
     * 根据流程标识查找流程
     */
    List<ApprovalProcess> findByProcessKey(String processKey);
    
    /**
     * 根据流程标识查找活跃的流程
     */
    List<ApprovalProcess> findActiveProcessesByProcessKey(String processKey);
    
    /**
     * 查找活跃的流程
     */
    List<ApprovalProcess> findActiveProcesses();
    
    /**
     * 查找活跃的流程（分页）
     */
    Page<ApprovalProcess> findActiveProcesses(Pageable pageable);
    
    /**
     * 搜索流程
     */
    Page<ApprovalProcess> searchProcesses(String keyword, Pageable pageable);
    
    /**
     * 切换流程状态（启用/停用）
     */
    ApprovalProcess toggleStatus(UUID id);
    
    /**
     * 统计活跃流程数量
     */
    long countActiveProcesses();
}

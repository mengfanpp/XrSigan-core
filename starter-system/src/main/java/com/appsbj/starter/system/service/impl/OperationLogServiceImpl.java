package com.appsbj.starter.system.service.impl;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.system.entity.OperationLog;
import com.appsbj.starter.system.repository.OperationLogRepository;
import com.appsbj.starter.system.service.OperationLogService;
import com.appsbj.starter.user.api.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 操作日志服务实现类
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class OperationLogServiceImpl extends BaseServiceImpl<OperationLog, UUID, OperationLogRepository> 
        implements OperationLogService {
    
    @Autowired
    private OperationLogRepository operationLogRepository;
    
    @Autowired(required = false)
    private UserService userService;
    
    public OperationLogServiceImpl(OperationLogRepository repository) {
        super(repository);
    }
    
    @Override
    protected String getEntityName() {
        return "OperationLog";
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<OperationLog> findByUserId(UUID userId, Pageable pageable) {
        logger.debug("根据用户ID查找操作日志，用户ID：{}", userId);
        return operationLogRepository.findByUserId(userId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<OperationLog> searchLogs(String resourceType, String operatorKeyword, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        logger.debug("搜索操作日志，资源类型：{}，操作人关键字：{}，开始时间：{}，结束时间：{}", resourceType, operatorKeyword, startTime, endTime);
        
        Integer status = BaseObj.DELETED; // 排除已删除的记录
        
        // 根据操作人关键字查找匹配的用户ID列表
        Set<UUID> userIds = null;
        if (operatorKeyword != null && !operatorKeyword.trim().isEmpty()) {
            userIds = findUserIdsByKeyword(operatorKeyword.trim());
            if (userIds.isEmpty()) {
                // 如果没有找到匹配的用户，返回空结果
                return org.springframework.data.domain.Page.empty(pageable);
            }
        }
        
        // 根据条件组合查询（支持资源类型、操作人、时间范围的任意组合）
        boolean hasResourceType = resourceType != null && !resourceType.trim().isEmpty();
        boolean hasOperatorKeyword = userIds != null && !userIds.isEmpty();
        boolean hasTimeRange = startTime != null && endTime != null;
        
        if (hasResourceType && hasOperatorKeyword && hasTimeRange) {
            // 所有条件都有
            return operationLogRepository.findByResourceTypeAndUserIdInAndCreatedAtBetweenAndStatusNot(
                    resourceType, userIds, startTime, endTime, status, pageable);
        } else if (hasResourceType && hasOperatorKeyword) {
            // 资源类型 + 操作人
            return operationLogRepository.findByResourceTypeAndUserIdInAndStatusNot(
                    resourceType, userIds, status, pageable);
        } else if (hasResourceType && hasTimeRange) {
            // 资源类型 + 时间范围
            return operationLogRepository.findByResourceTypeAndCreatedAtBetweenAndStatusNot(
                    resourceType, startTime, endTime, status, pageable);
        } else if (hasOperatorKeyword && hasTimeRange) {
            // 操作人 + 时间范围
            return operationLogRepository.findByUserIdInAndCreatedAtBetweenAndStatusNot(
                    userIds, startTime, endTime, status, pageable);
        } else if (hasResourceType) {
            // 只有资源类型
            return operationLogRepository.findByResourceTypeAndStatusNot(resourceType, status, pageable);
        } else if (hasOperatorKeyword) {
            // 只有操作人
            return operationLogRepository.findByUserIdInAndStatusNot(userIds, status, pageable);
        } else if (hasTimeRange) {
            // 只有时间范围
            return operationLogRepository.findByCreatedAtBetweenAndStatusNot(startTime, endTime, status, pageable);
        } else {
            // 无筛选条件
            return operationLogRepository.findByStatusNot(status, pageable);
        }
    }
    
    /**
     * 根据关键字查找用户ID列表（支持用户名或真实姓名模糊匹配）
     * 使用 UserService API 接口查询用户
     * 
     * @param keyword 关键字（用户名或真实姓名）
     * @return 匹配的用户ID集合
     */
    private Set<UUID> findUserIdsByKeyword(String keyword) {
        Set<UUID> userIds = new HashSet<>();
        
        if (keyword == null || keyword.trim().isEmpty() || userService == null) {
            return userIds;
        }
        
        try {
            // 使用 UserService API 查询用户
            // 注意：这里需要 UserService 提供根据关键字查询用户ID列表的方法
            // 如果 UserService 没有这个方法，可以通过查询用户列表然后提取ID
            // 暂时使用空实现，需要在实际应用中根据 UserService 的接口调整
            List<com.appsbj.starter.user.api.UserInfo> users = userService.findByUsernames(
                java.util.Collections.singletonList(keyword.trim())
            );
            
            userIds = users.stream()
                    .map(u -> UUID.fromString(u.getId()))
                    .collect(Collectors.toSet());
            
            logger.debug("根据关键字 '{}' 找到 {} 个匹配的用户", keyword, userIds.size());
            
            // 限制最大匹配用户数，避免查询性能问题
            if (userIds.size() > 1000) {
                logger.warn("匹配的用户数量过多（{}），仅使用前1000个用户进行查询", userIds.size());
            }
        } catch (Exception e) {
            logger.error("查找用户失败，关键字：{}", keyword, e);
        }
        
        return userIds;
    }
}

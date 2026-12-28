package com.appsbj.starter.system.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.system.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 操作日志服务接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface OperationLogService extends BaseService<OperationLog, UUID> {
    
    /**
     * 根据用户ID查找日志
     * 
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 日志分页对象
     */
    Page<OperationLog> findByUserId(UUID userId, Pageable pageable);
    
    /**
     * 综合查询日志
     * 
     * @param resourceType 资源类型（可选）
     * @param operatorKeyword 操作人关键字（用户名或真实姓名，可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param pageable 分页参数
     * @return 日志分页对象
     */
    Page<OperationLog> searchLogs(String resourceType, String operatorKeyword, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
}

package com.appsbj.starter.workflow.repository;

import com.appsbj.starter.workflow.entity.ApprovalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * 审批记录Repository接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Repository
public interface ApprovalRecordRepository extends JpaRepository<ApprovalRecord, UUID> {
    
    /**
     * 根据业务类型和业务ID查找审批记录（排除已删除）
     */
    @Query("SELECT a FROM ApprovalRecord a WHERE a.businessType = :businessType AND a.businessId = :businessId AND a.status != -1 ORDER BY a.createdAt ASC")
    List<ApprovalRecord> findByBusinessTypeAndBusinessId(@Param("businessType") String businessType, 
                                                          @Param("businessId") UUID businessId);
    
    /**
     * 根据流程实例ID查找审批记录（排除已删除）
     */
    @Query("SELECT a FROM ApprovalRecord a WHERE a.processInstanceId = :processInstanceId AND a.status != -1 ORDER BY a.createdAt ASC")
    List<ApprovalRecord> findByProcessInstanceId(@Param("processInstanceId") String processInstanceId);
    
    /**
     * 根据审批人ID查找审批记录（排除已删除）
     */
    @Query("SELECT a FROM ApprovalRecord a WHERE a.approverId = :approverId AND a.status != -1 ORDER BY a.createdAt DESC")
    List<ApprovalRecord> findByApproverId(@Param("approverId") UUID approverId);
}

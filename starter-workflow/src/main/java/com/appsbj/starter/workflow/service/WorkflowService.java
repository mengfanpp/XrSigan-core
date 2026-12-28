package com.appsbj.starter.workflow.service;

import java.util.Map;

/**
 * 工作流服务接口（通用）
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface WorkflowService {
    /**
     * 启动工作流流程
     * 
     * @param processKey 流程标识
     * @param businessId 业务ID
     * @param variables 流程变量
     * @return 流程实例ID
     */
    String startProcess(String processKey, String businessId, Map<String, Object> variables);
    
    /**
     * 审批任务
     * 
     * @param processInstanceId 流程实例ID
     * @param userId 用户ID
     * @param approved 是否通过
     * @param comment 审批意见
     */
    void approveTask(String processInstanceId, String userId, boolean approved, String comment);
    
    /**
     * 检查流程实例是否还在运行中（是否还有待处理的任务）
     * @param processInstanceId 流程实例ID
     * @return true表示流程还在运行中，false表示流程已结束或不存在
     */
    boolean isProcessActive(String processInstanceId);
    
    /**
     * 检查流程实例是否已完成
     * @param processInstanceId 流程实例ID
     * @return true表示流程已完成，false表示未完成或不存在
     */
    boolean isProcessCompleted(String processInstanceId);
}

package com.appsbj.sigan.workflow.service.impl;

import com.appsbj.sigan.base.exception.ValidationException;
import com.appsbj.sigan.user.api.UserService;
import com.appsbj.sigan.user.entity.Role;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.UserRepository;
import com.appsbj.sigan.user.service.RoleService;
import com.appsbj.sigan.workflow.entity.ApprovalNode;
import com.appsbj.sigan.workflow.entity.ApprovalProcess;
import com.appsbj.sigan.workflow.service.ApprovalProcessService;
import com.appsbj.sigan.workflow.service.WorkflowService;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 工作流服务实现类（通用）
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
@Transactional
@ConditionalOnProperty(prefix = "app.workflow", name = "enabled", havingValue = "true")
public class WorkflowServiceImpl implements WorkflowService {

    @Autowired(required = false)
    private RuntimeService runtimeService;
    
    @Autowired(required = false)
    private TaskService taskService;
    
    @Autowired(required = false)
    private HistoryService historyService;
    
    @Autowired(required = false)
    private ApprovalProcessService approvalProcessService;
    
    @Autowired(required = false)
    private RoleService roleService;
    
    @Autowired(required = false)
    private UserService userService;

    @Autowired(required = false)
    private UserRepository userRepository;

    @Override
    public String startProcess(String processKey, String businessId, Map<String, Object> variables) {
        if (runtimeService == null) {
            return null;
        }
        
        Map<String, Object> vars = new HashMap<>();
        if (variables != null) {
            vars.putAll(variables);
        }
        vars.put("businessId", businessId);
        vars.put("businessType", processKey);
        
        // 根据流程标识查找审批流程
        ApprovalProcess approvalProcess = null;
        if (approvalProcessService != null) {
            List<ApprovalProcess> processes = approvalProcessService.findActiveProcessesByProcessKey(processKey);
            if (!processes.isEmpty()) {
                approvalProcess = processes.get(0); // 取第一个活跃流程
            }
        }
        
        if (approvalProcess != null && approvalProcess.getNodes() != null && !approvalProcess.getNodes().isEmpty()) {
            // 使用自定义多节点流程
            List<ApprovalNode> sortedNodes = approvalProcess.getSortedNodes();
            
            // 构建审批节点信息和候选组列表
            List<Map<String, Object>> nodeInfos = new ArrayList<>();
            List<String> allCandidateGroups = new ArrayList<>();
            
            for (ApprovalNode node : sortedNodes) {
                Map<String, Object> nodeInfo = new HashMap<>();
                nodeInfo.put("nodeId", node.getId().toString());
                nodeInfo.put("nodeName", node.getNodeName());
                nodeInfo.put("nodeOrder", node.getNodeOrder());
                nodeInfo.put("approverType", node.getApproverType().name());
                nodeInfo.put("approverId", node.getApproverId() != null ? node.getApproverId().toString() : null);
                
                // 根据审批人类型获取候选组或候选用户
                if (node.getApproverType() == ApprovalNode.ApproverType.ROLE && node.getApproverId() != null) {
                    // 如果是角色类型，获取角色的 code 或 name
                    if (roleService != null) {
                        Role role = roleService.findById(node.getApproverId());
                        if (role != null) {
                            String roleCode = role.getCode();
                            String roleName = role.getName();
                            // 优先使用 code，如果没有则使用 name
                            String candidateGroup = (roleCode != null && !roleCode.isEmpty()) ? roleCode : roleName;
                            nodeInfo.put("candidateGroup", candidateGroup);
                            if (!allCandidateGroups.contains(candidateGroup)) {
                                allCandidateGroups.add(candidateGroup);
                            }
                        }
                    }
                } else if (node.getApproverType() == ApprovalNode.ApproverType.USER && node.getApproverId() != null) {
                    // 如果是用户类型，设置候选用户
                    if (userService != null) {
                        com.appsbj.sigan.user.api.UserInfo userInfo = userService.findById(node.getApproverId().toString());
                        if (userInfo != null) {
                            nodeInfo.put("candidateUser", userInfo.getUsername());
                        }
                    }
                }
                
                nodeInfos.add(nodeInfo);
            }
            
            // 将所有节点信息存储到流程变量中
            vars.put("approvalNodes", nodeInfos);
            vars.put("currentNodeIndex", 0); // 当前处理的节点索引
            vars.put("allNodesApproved", false); // 初始化：所有节点尚未审批完成
            
            // 设置第一个节点的候选组/候选用户
            if (!nodeInfos.isEmpty()) {
                Map<String, Object> firstNode = nodeInfos.get(0);
                if (firstNode.containsKey("candidateGroup")) {
                    vars.put("approverGroups", firstNode.get("candidateGroup"));
                } else if (firstNode.containsKey("candidateUser")) {
                    vars.put("approverGroups", ""); // 空字符串，避免分配给错误的组
                } else {
                    vars.put("approverGroups", "APPROVER");
                }
                vars.put("currentNodeId", firstNode.get("nodeId"));
            } else {
                vars.put("approverGroups", "APPROVER");
                vars.put("allNodesApproved", true);
            }
        } else {
            // 如果没有配置审批流程，使用默认流程
            vars.put("approverGroups", "APPROVER");
            vars.put("allNodesApproved", false);
        }
        
        // 启动流程实例（使用通用的流程定义key）
        String processDefinitionKey = processKey.toUpperCase() + "_FLOW";
        String processInstanceId;
        try {
            processInstanceId = runtimeService.startProcessInstanceByKey(processDefinitionKey, vars).getId();
        } catch (Exception e) {
            // 如果指定的流程定义不存在，使用默认流程
            processInstanceId = runtimeService.startProcessInstanceByKey("DEFAULT_FLOW", vars).getId();
        }
        
        // 如果第一个节点是 USER 类型，需要在任务创建后设置候选用户
        if (approvalProcess != null && approvalProcess.getNodes() != null && !approvalProcess.getNodes().isEmpty()) {
            List<ApprovalNode> sortedNodes = approvalProcess.getSortedNodes();
            if (!sortedNodes.isEmpty()) {
                ApprovalNode firstNode = sortedNodes.get(0);
                if (firstNode.getApproverType() == ApprovalNode.ApproverType.USER && firstNode.getApproverId() != null) {
                    // 等待任务创建
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    
                    // 查询刚创建的任务
                    if (taskService != null) {
                        List<Task> tasks = taskService.createTaskQuery()
                            .processInstanceId(processInstanceId)
                            .active()
                            .list();
                        
                        // 为任务添加候选用户
                        for (Task task : tasks) {
                            if (userService != null) {
                                com.appsbj.sigan.user.api.UserInfo userInfo = userService.findById(firstNode.getApproverId().toString());
                                if (userInfo != null && userInfo.getUsername() != null) {
                                    taskService.addCandidateUser(task.getId(), userInfo.getUsername());
                                }
                            }
                        }
                    }
                }
            }
        }
        
        return processInstanceId;
    }

    @Override
    public void approveTask(String processInstanceId, String userId, boolean approved, String comment) {
        if (taskService == null || runtimeService == null) {
            return;
        }
        
        // 获取流程变量
        Map<String, Object> processVars = runtimeService.getVariables(processInstanceId);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> approvalNodes = (List<Map<String, Object>>) processVars.get("approvalNodes");
        
        Map<String, Object> nextNodeInfo = null;
        boolean hasNextNode = false;
        
        if (approvalNodes != null && !approvalNodes.isEmpty() && approved) {
            Integer currentNodeIndex = (Integer) processVars.getOrDefault("currentNodeIndex", 0);
            if (currentNodeIndex < approvalNodes.size() - 1) {
                int nextNodeIndex = currentNodeIndex + 1;
                nextNodeInfo = approvalNodes.get(nextNodeIndex);
                hasNextNode = true;
            }
        }
        
        List<Task> tasks = tasksForActor(processInstanceId, userId);
        if (tasks.isEmpty()) {
            throw new ValidationException("当前用户不是该任务的办理人");
        }
        for (Task t : tasks) {
            if (userId != null && (t.getAssignee() == null || t.getAssignee().isBlank())) {
                taskService.claim(t.getId(), userId);
            }
            
            Map<String, Object> vars = new HashMap<>();
            vars.put("approved", approved);
            
            // 检查是否使用了自定义多节点流程
            if (approvalNodes != null && !approvalNodes.isEmpty()) {
                if (approved) {
                    Integer currentNodeIndex = (Integer) processVars.getOrDefault("currentNodeIndex", 0);
                    
                    if (currentNodeIndex < approvalNodes.size() - 1) {
                        int nextNodeIndex = currentNodeIndex + 1;
                        Map<String, Object> nextNode = approvalNodes.get(nextNodeIndex);
                        
                        vars.put("currentNodeIndex", nextNodeIndex);
                        vars.put("currentNodeId", nextNode.get("nodeId"));
                        vars.put("allNodesApproved", false);
                        
                        if (nextNode.containsKey("candidateGroup")) {
                            vars.put("approverGroups", nextNode.get("candidateGroup"));
                        } else if (nextNode.containsKey("candidateUser")) {
                            vars.put("approverGroups", "");
                        } else {
                            vars.put("approverGroups", "APPROVER");
                        }
                        if (nextNode.containsKey("candidateUser")) {
                            vars.put("candidateUser", nextNode.get("candidateUser"));
                        }
                    } else {
                        vars.put("allNodesApproved", true);
                    }
                } else {
                    vars.put("allNodesApproved", true);
                }
            } else {
                vars.put("allNodesApproved", true);
            }
            
            if (comment != null) {
                taskService.addComment(t.getId(), processInstanceId, comment);
            }
            taskService.complete(t.getId(), vars);
        }
        
        // 如果还有下一个节点且是USER类型，需要为新创建的任务设置候选用户
        if (hasNextNode && nextNodeInfo != null && nextNodeInfo.containsKey("candidateUser")) {
            String candidateUser = (String) nextNodeInfo.get("candidateUser");
            if (candidateUser != null && !candidateUser.isEmpty()) {
                int maxRetries = 10;
                int retryDelay = 100;
                
                for (int i = 0; i < maxRetries; i++) {
                    try {
                        Thread.sleep(retryDelay);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    
                    List<Task> newTasks = taskService.createTaskQuery()
                        .processInstanceId(processInstanceId)
                        .active()
                        .list();
                    
                    if (!newTasks.isEmpty()) {
                        for (Task task : newTasks) {
                            taskService.addCandidateUser(task.getId(), candidateUser);
                        }
                        break;
                    }
                }
            }
        }
    }
    
    @Override
    public boolean isProcessActive(String processInstanceId) {
        if (processInstanceId == null || processInstanceId.trim().isEmpty()) {
            return false;
        }
        if (runtimeService == null) {
            return false;
        }
        try {
            long count = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .active()
                    .count();
            return count > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
    private List<Task> tasksForActor(String processInstanceId, String username) {
        if (username == null || username.isBlank()) {
            return List.of();
        }
        List<Task> assigned = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .taskCandidateOrAssigned(username)
                .active()
                .list();
        Set<String> groups = roleCodes(username);
        if (groups.isEmpty()) {
            return assigned;
        }
        List<Task> grouped = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .taskCandidateGroupIn(new ArrayList<>(groups))
                .active()
                .list();
        Map<String, Task> unique = new HashMap<>();
        for (Task task : assigned) {
            unique.put(task.getId(), task);
        }
        for (Task task : grouped) {
            unique.put(task.getId(), task);
        }
        return new ArrayList<>(unique.values());
    }

    private Set<String> roleCodes(String username) {
        Set<String> codes = new HashSet<>();
        if (userRepository == null) {
            return codes;
        }
        User user = userRepository.findByUsernameWithRolesAndPermissions(username).orElse(null);
        if (user == null || user.getRoles() == null) {
            return codes;
        }
        for (Role role : user.getRoles()) {
            if (role.getCode() != null && !role.getCode().isBlank()) {
                codes.add(role.getCode());
            }
            if (role.getName() != null && !role.getName().isBlank()) {
                codes.add(role.getName());
            }
        }
        return codes;
    }

    @Override
    public boolean isProcessCompleted(String processInstanceId) {
        if (processInstanceId == null || processInstanceId.trim().isEmpty()) {
            return false;
        }
        if (historyService == null) {
            return false;
        }
        try {
            long count = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .finished()
                    .count();
            return count > 0;
        } catch (Exception e) {
            return false;
        }
    }
}

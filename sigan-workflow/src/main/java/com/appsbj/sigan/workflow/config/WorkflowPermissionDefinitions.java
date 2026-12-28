package com.appsbj.sigan.workflow.config;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 流程管理模块相关权限定义（仅在 {@link WorkflowModuleProperties#isEnabled()} 为 true 时注册）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class WorkflowPermissionDefinitions {

    private WorkflowPermissionDefinitions() {
    }

    public static final Map<String, String> RESOURCE_DISPLAY_NAMES = Map.of(
            "processes", "流程",
            "tasks", "任务"
    );

    public static final Map<String, String[]> SPECIAL_URL_PERMISSIONS;

    public static final List<String[]> PERMISSION_DEFINITIONS;

    static {
        Map<String, String[]> special = new LinkedHashMap<>();
        special.put("/processes/*/toggle-status", new String[]{"processes", "status"});
        special.put("/tasks/*/approve", new String[]{"tasks", "approve"});
        special.put("/tasks/*/reject", new String[]{"tasks", "reject"});
        SPECIAL_URL_PERMISSIONS = Collections.unmodifiableMap(special);

        PERMISSION_DEFINITIONS = Collections.unmodifiableList(Arrays.asList(
                new String[]{"processes.list", "查看流程列表", "processes", "list"},
                new String[]{"processes.create", "创建审批流程", "processes", "create"},
                new String[]{"processes.read", "查看流程详情", "processes", "read"},
                new String[]{"processes.update", "更新流程信息", "processes", "update"},
                new String[]{"processes.delete", "删除流程", "processes", "delete"},
                new String[]{"processes.status", "启用/禁用流程", "processes", "status"},
                new String[]{"tasks.list", "查看任务列表", "tasks", "list"},
                new String[]{"tasks.read", "查看任务详情", "tasks", "read"},
                new String[]{"tasks.approve", "审批任务", "tasks", "approve"},
                new String[]{"tasks.reject", "拒绝任务", "tasks", "reject"}
        ));
    }

    public static boolean isWorkflowResource(String resource) {
        return "processes".equals(resource) || "tasks".equals(resource);
    }
}

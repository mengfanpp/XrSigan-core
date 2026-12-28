package com.appsbj.sigan.workflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 流程管理模块开关（默认关闭）。
 * <p>
 * 启用方式：{@code app.workflow.enabled=true}，并执行 init_workflow.sql（见 docs/db/WORKFLOW_MODULE.md）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@ConfigurationProperties(prefix = "app.workflow")
public class WorkflowModuleProperties {

    /**
     * 是否启用流程管理（Flowable 引擎 + 审批流程配置 + 待办任务）。
     * 默认 {@code false}，不需要审批流程的业务系统可保持关闭。
     */
    private boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

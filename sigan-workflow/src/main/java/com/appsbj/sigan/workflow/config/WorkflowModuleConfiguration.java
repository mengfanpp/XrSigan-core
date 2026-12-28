package com.appsbj.sigan.workflow.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 始终加载流程模块配置属性（与是否启用模块无关）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Configuration
@EnableConfigurationProperties(WorkflowModuleProperties.class)
public class WorkflowModuleConfiguration {
}

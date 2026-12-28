package com.appsbj.sigan.workflow.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 流程管理模块启用时的 JPA 扫描配置。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Configuration
@ConditionalOnProperty(prefix = "app.workflow", name = "enabled", havingValue = "true")
@EntityScan(basePackages = "com.appsbj.sigan.workflow.entity")
@EnableJpaRepositories(basePackages = "com.appsbj.sigan.workflow.repository")
public class WorkflowAutoConfiguration {
}

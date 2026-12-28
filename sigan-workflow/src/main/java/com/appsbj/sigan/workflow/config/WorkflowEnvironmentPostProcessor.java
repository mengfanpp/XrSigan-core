package com.appsbj.sigan.workflow.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

/**
 * 根据 {@code app.workflow.enabled} 同步 Flowable 自动配置，避免模块关闭时仍创建 ACT_* 表。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class WorkflowEnvironmentPostProcessor implements EnvironmentPostProcessor {

    static final String PROPERTY_SOURCE_NAME = "workflowModuleFlowableDefaults";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        boolean enabled = Boolean.parseBoolean(
                environment.getProperty("app.workflow.enabled", "false"));

        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.flowable.enabled", enabled);
        properties.put("spring.flowable.database-schema-update", enabled);
        properties.put("spring.flowable.check-process-definitions", enabled);

        environment.getPropertySources().addFirst(
                new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
    }
}

package com.appsbj.sigan.workflow.config;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkflowPermissionDefinitionsTest {

    @Test
    void workflowResourcesAndPermissionsAreDefined() {
        assertTrue(WorkflowPermissionDefinitions.isWorkflowResource("processes"));
        assertTrue(WorkflowPermissionDefinitions.isWorkflowResource("tasks"));
        assertFalse(WorkflowPermissionDefinitions.isWorkflowResource("users"));
        assertEquals(10, WorkflowPermissionDefinitions.PERMISSION_DEFINITIONS.size());
        assertEquals("status", WorkflowPermissionDefinitions.SPECIAL_URL_PERMISSIONS.get("/processes/*/toggle-status")[1]);
    }

    @Test
    void moduleIsDisabledByDefaultAndPostProcessorMirrorsTheFlag() {
        assertFalse(new WorkflowModuleProperties().isEnabled());

        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", Map.of("app.workflow.enabled", "true")));
        new WorkflowEnvironmentPostProcessor().postProcessEnvironment(environment, null);
        assertEquals("true", environment.getProperty("spring.flowable.enabled"));
        assertEquals("true", environment.getProperty("spring.flowable.database-schema-update"));
    }
}

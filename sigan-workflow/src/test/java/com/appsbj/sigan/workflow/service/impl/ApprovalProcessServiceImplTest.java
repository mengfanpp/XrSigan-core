package com.appsbj.sigan.workflow.service.impl;

import com.appsbj.sigan.base.entity.BaseObj;
import com.appsbj.sigan.workflow.entity.ApprovalProcess;
import com.appsbj.sigan.workflow.repository.ApprovalProcessRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApprovalProcessServiceImplTest {

    private ApprovalProcessServiceImpl service;
    private ApprovalProcessRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(ApprovalProcessRepository.class);
        service = new ApprovalProcessServiceImpl(repository);
        ReflectionTestUtils.setField(service, "processRepository", repository);
    }

    @Test
    void deletedProcessesAreHiddenAndInvalidIdsAreRejected() {
        UUID id = UUID.randomUUID();
        ApprovalProcess deleted = new ApprovalProcess("old", "leave");
        deleted.setId(id);
        deleted.setStatus(BaseObj.DELETED);
        when(repository.findById(id)).thenReturn(Optional.of(deleted));
        when(repository.findAll()).thenReturn(List.of(deleted, active("live")));

        assertNull(service.findById(id));
        assertEquals(1, service.findAll().size());
        assertTrue(service.findByIdOptional("not-a-uuid").isEmpty());
        assertFalse(service.existsByNameAndIdNot("live", "bad-id"));
    }

    @Test
    void toggleStatusFlipsActiveFlag() {
        UUID id = UUID.randomUUID();
        ApprovalProcess process = active("leave");
        process.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(process));
        when(repository.save(process)).thenReturn(process);

        ApprovalProcess toggled = service.toggleStatus(id);
        assertFalse(toggled.getIsActive());
    }

    private static ApprovalProcess active(String name) {
        ApprovalProcess process = new ApprovalProcess(name, name);
        process.setStatus(BaseObj.ENABLED);
        process.setIsActive(true);
        return process;
    }
}

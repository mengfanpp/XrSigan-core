package com.appsbj.sigan.system.service.impl;

import com.appsbj.sigan.base.entity.BaseObj;
import com.appsbj.sigan.base.exception.ValidationException;
import com.appsbj.sigan.system.dto.TermsRuleFormRequest;
import com.appsbj.sigan.system.entity.TermsRule;
import com.appsbj.sigan.system.repository.TermsRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TermsRuleServiceImplTest {

    private TermsRuleServiceImpl service;
    private TermsRuleRepository repository;

    @BeforeEach
    void setUp() {
        service = new TermsRuleServiceImpl();
        repository = mock(TermsRuleRepository.class);
        ReflectionTestUtils.setField(service, "termsRuleRepository", repository);
    }

    @Test
    void createValidatesAndSavesEnabledRule() {
        when(repository.existsSlugConflict("user-agreement", BaseObj.DELETED, null)).thenReturn(false);
        when(repository.save(any(TermsRule.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TermsRule created = service.create(form("用户协议", "user-agreement", "<p>ok</p>"));
        assertEquals("user-agreement", created.getSlug());
        assertEquals(BaseObj.ENABLED, created.getStatus());
    }

    @Test
    void createRejectsBlankTitleAndConflictingSlug() {
        assertThrows(ValidationException.class, () -> service.create(form(" ", "user-agreement", "body")));
        when(repository.existsSlugConflict("user-agreement", BaseObj.DELETED, null)).thenReturn(true);
        assertThrows(ValidationException.class, () -> service.create(form("用户协议", "user-agreement", "body")));
    }

    @Test
    void publicLookupAndDeleteRewriteSlug() {
        UUID id = UUID.randomUUID();
        TermsRule rule = new TermsRule();
        rule.setId(id);
        rule.setSlug("privacy");
        rule.setTitle("隐私");
        rule.setContent("text");
        rule.setStatus(BaseObj.ENABLED);
        when(repository.findEnabledBySlug("privacy", BaseObj.ENABLED)).thenReturn(Optional.of(rule));
        when(repository.findAllActive(BaseObj.DELETED)).thenReturn(List.of(rule));
        when(repository.findById(id)).thenReturn(Optional.of(rule));
        when(repository.save(rule)).thenReturn(rule);

        assertEquals("privacy", service.findPublicBySlug("Privacy").orElseThrow().slug());
        assertEquals(1, service.listPublic().size());
        service.delete(id);
        assertEquals(BaseObj.DELETED, rule.getStatus());
        assertTrue(rule.getSlug().contains("-d-"));
        verify(repository).save(rule);
    }

    private static TermsRuleFormRequest form(String title, String slug, String content) {
        TermsRuleFormRequest request = new TermsRuleFormRequest();
        request.setTitle(title);
        request.setSlug(slug);
        request.setContent(content);
        request.setSortOrder(1);
        return request;
    }
}

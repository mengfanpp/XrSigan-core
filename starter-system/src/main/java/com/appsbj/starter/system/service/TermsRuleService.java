package com.appsbj.starter.system.service;

import com.appsbj.starter.system.dto.TermsRuleFormRequest;
import com.appsbj.starter.system.dto.TermsRuleView;
import com.appsbj.starter.system.entity.TermsRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 条款与规则（管理端与公开列表）。
 */
public interface TermsRuleService {

    Page<TermsRule> searchForAdmin(String keyword, Integer statusFilter, Pageable pageable);

    Optional<TermsRule> findActiveById(UUID id);

    List<TermsRuleView> listPublic();

    Optional<TermsRuleView> findPublicById(UUID id);

    Optional<TermsRuleView> findPublicBySlug(String slug);

    TermsRule create(TermsRuleFormRequest request);

    TermsRule update(UUID id, TermsRuleFormRequest request);

    void delete(UUID id);

    void enable(UUID id);

    void disable(UUID id);
}

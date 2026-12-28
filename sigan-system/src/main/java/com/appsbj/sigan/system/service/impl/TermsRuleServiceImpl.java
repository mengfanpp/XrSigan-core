package com.appsbj.sigan.system.service.impl;

import com.appsbj.sigan.base.entity.BaseObj;
import com.appsbj.sigan.base.exception.ValidationException;
import com.appsbj.sigan.system.dto.TermsRuleFormRequest;
import com.appsbj.sigan.system.dto.TermsRuleView;
import com.appsbj.sigan.system.entity.TermsRule;
import com.appsbj.sigan.system.repository.TermsRuleRepository;
import com.appsbj.sigan.system.service.TermsRuleService;
import com.appsbj.sigan.system.util.TermsRuleSlugUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * 条款与规则服务实现。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
public class TermsRuleServiceImpl implements TermsRuleService {

    @Autowired
    private TermsRuleRepository termsRuleRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<TermsRule> searchForAdmin(String keyword, Integer statusFilter, Pageable pageable) {
        String kw = keyword == null || keyword.isBlank() ? null : keyword.trim();
        String pattern = kw == null ? null : "%" + kw.toLowerCase(Locale.ROOT) + "%";
        return termsRuleRepository.search(pattern, BaseObj.DELETED, statusFilter, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TermsRule> findActiveById(UUID id) {
        return termsRuleRepository.findById(id)
                .filter(t -> t.getStatus() == null || !BaseObj.DELETED.equals(t.getStatus()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TermsRuleView> listPublic() {
        return termsRuleRepository.findAllActive(BaseObj.DELETED).stream()
                .filter(t -> Integer.valueOf(BaseObj.ENABLED).equals(t.getStatus()))
                .map(TermsRuleServiceImpl::toView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TermsRuleView> findPublicById(UUID id) {
        return findActiveById(id)
                .filter(t -> Integer.valueOf(BaseObj.ENABLED).equals(t.getStatus()))
                .map(TermsRuleServiceImpl::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TermsRuleView> findPublicBySlug(String slug) {
        String normalized = TermsRuleSlugUtil.normalize(slug);
        if (normalized.isBlank()) {
            return Optional.empty();
        }
        return termsRuleRepository.findEnabledBySlug(normalized, BaseObj.ENABLED)
                .map(TermsRuleServiceImpl::toView);
    }

    @Override
    @Transactional
    public TermsRule create(TermsRuleFormRequest request) {
        TermsRule entity = new TermsRule();
        entity.setStatus(BaseObj.ENABLED);
        applyForm(entity, request, null);
        return saveSafely(entity);
    }

    @Override
    @Transactional
    public TermsRule update(UUID id, TermsRuleFormRequest request) {
        TermsRule entity = termsRuleRepository.findById(id)
                .orElseThrow(() -> ValidationException.format("条款与规则不存在"));
        if (BaseObj.DELETED.equals(entity.getStatus())) {
            throw ValidationException.format("条款与规则已删除");
        }
        applyForm(entity, request, id);
        return saveSafely(entity);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        TermsRule entity = termsRuleRepository.findById(id)
                .orElseThrow(() -> ValidationException.format("条款与规则不存在"));
        entity.setSlug(TermsRuleSlugUtil.slugForDeleted(entity.getSlug(), id));
        entity.setStatus(BaseObj.DELETED);
        termsRuleRepository.save(entity);
    }

    @Override
    @Transactional
    public void enable(UUID id) {
        TermsRule entity = termsRuleRepository.findById(id)
                .orElseThrow(() -> ValidationException.format("条款与规则不存在"));
        if (BaseObj.DELETED.equals(entity.getStatus())) {
            throw ValidationException.format("条款与规则已删除");
        }
        assertSlugUnique(entity.getSlug(), id);
        entity.setStatus(BaseObj.ENABLED);
        termsRuleRepository.save(entity);
    }

    @Override
    @Transactional
    public void disable(UUID id) {
        TermsRule entity = termsRuleRepository.findById(id)
                .orElseThrow(() -> ValidationException.format("条款与规则不存在"));
        if (BaseObj.DELETED.equals(entity.getStatus())) {
            throw ValidationException.format("条款与规则已删除");
        }
        entity.setStatus(BaseObj.DISABLED);
        termsRuleRepository.save(entity);
    }

    private static TermsRuleView toView(TermsRule t) {
        return new TermsRuleView(
                t.getId(),
                t.getSlug(),
                t.getTitle(),
                t.getContent(),
                t.getSortOrder(),
                t.getUpdatedAt());
    }

    private TermsRule saveSafely(TermsRule entity) {
        try {
            return termsRuleRepository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            throw ValidationException.format("访问标识已被使用，请更换 slug");
        }
    }

    private void assertSlugUnique(String slug, UUID excludeId) {
        if (termsRuleRepository.existsSlugConflict(slug, BaseObj.DELETED, excludeId)) {
            throw ValidationException.format("访问标识已被使用，请更换 slug");
        }
    }

    private void applyForm(TermsRule entity, TermsRuleFormRequest request, UUID excludeId) {
        String title = request.getTitle() == null ? "" : request.getTitle().trim();
        String content = request.getContent() == null ? "" : request.getContent().trim();
        if (title.isBlank()) {
            throw ValidationException.format("标题不能为空");
        }
        if (content.isBlank()) {
            throw ValidationException.format("内容不能为空");
        }
        String slug = TermsRuleSlugUtil.normalize(request.getSlug());
        TermsRuleSlugUtil.validate(slug);
        assertSlugUnique(slug, excludeId);
        Integer sortOrder = request.getSortOrder();
        entity.setTitle(title);
        entity.setSlug(slug);
        entity.setContent(content);
        entity.setSortOrder(sortOrder == null ? 0 : sortOrder);
    }
}

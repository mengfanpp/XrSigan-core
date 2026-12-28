package com.appsbj.sigan.system.repository;

import com.appsbj.sigan.system.entity.TermsRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 条款与规则数据访问。
 * 查询使用 JPQL，便于 MySQL / PostgreSQL 共用。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface TermsRuleRepository extends JpaRepository<TermsRule, UUID> {

    @Query("""
            SELECT t FROM TermsRule t
            WHERE t.status <> :deleted
            ORDER BY t.sortOrder ASC, t.updatedAt DESC
            """)
    List<TermsRule> findAllActive(@Param("deleted") Integer deleted);

    @Query("""
            SELECT t FROM TermsRule t
            WHERE t.slug = :slug AND t.status = :enabled
            """)
    Optional<TermsRule> findEnabledBySlug(
            @Param("slug") String slug,
            @Param("enabled") Integer enabled);

    @Query("""
            SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END FROM TermsRule t
            WHERE t.slug = :slug AND t.status <> :deleted
            AND (:excludeId IS NULL OR t.id <> :excludeId)
            """)
    boolean existsSlugConflict(
            @Param("slug") String slug,
            @Param("deleted") Integer deleted,
            @Param("excludeId") UUID excludeId);

    @Query("""
            SELECT t FROM TermsRule t
            WHERE t.status <> :deleted
            AND (:pattern IS NULL OR LOWER(t.title) LIKE :pattern OR LOWER(t.slug) LIKE :pattern)
            AND (:st IS NULL OR t.status = :st)
            ORDER BY t.sortOrder ASC, t.updatedAt DESC
            """)
    Page<TermsRule> search(
            @Param("pattern") String pattern,
            @Param("deleted") Integer deleted,
            @Param("st") Integer statusFilter,
            Pageable pageable);
}

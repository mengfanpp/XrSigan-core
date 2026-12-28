package com.appsbj.sigan.system.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 条款与规则展示对象。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public record TermsRuleView(
        UUID id,
        String slug,
        String title,
        String content,
        Integer sortOrder,
        LocalDateTime updatedAt
) {
}

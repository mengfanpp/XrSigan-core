package com.appsbj.starter.system.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TermsRuleView(
        UUID id,
        String slug,
        String title,
        String content,
        Integer sortOrder,
        LocalDateTime updatedAt
) {
}

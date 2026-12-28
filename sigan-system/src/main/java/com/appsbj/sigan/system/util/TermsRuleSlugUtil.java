package com.appsbj.sigan.system.util;

import com.appsbj.sigan.base.exception.ValidationException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 条款 slug：小写字母、数字、连字符，用于公开 URL（如 user-agreement）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class TermsRuleSlugUtil {

    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    public static final int MAX_LENGTH = 64;

    private TermsRuleSlugUtil() {
    }

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.ROOT);
    }

    public static void validate(String slug) {
        String s = normalize(slug);
        if (s.isBlank()) {
            throw ValidationException.format("访问标识（slug）不能为空");
        }
        if (s.length() > MAX_LENGTH) {
            throw ValidationException.format("访问标识长度不能超过 %d 个字符", MAX_LENGTH);
        }
        if (!SLUG_PATTERN.matcher(s).matches()) {
            throw ValidationException.format("访问标识仅允许小写字母、数字与连字符（如 user-agreement）");
        }
    }

    /** 软删除时释放 slug 占用，避免唯一索引冲突。 */
    public static String slugForDeleted(String slug, java.util.UUID id) {
        String base = normalize(slug);
        if (base.isBlank()) {
            return "deleted-" + id.toString().replace("-", "").substring(0, 12);
        }
        String suffix = "-d-" + id.toString().replace("-", "").substring(0, 8);
        int maxBase = MAX_LENGTH - suffix.length();
        if (base.length() > maxBase) {
            base = base.substring(0, maxBase);
        }
        return base + suffix;
    }
}

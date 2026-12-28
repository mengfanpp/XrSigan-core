package com.appsbj.sigan.security.api.scope;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * 当前请求的操作者数据范围。
 * <p>属性键（{@link #getAttribute(String)}）由各业务系统自行定义，底层库不包含业务键名常量。</p>
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class OperatorScope {

    private final OperatorScopeMode mode;
    private final UUID userId;
    private final Map<String, UUID> attributes;

    private OperatorScope(OperatorScopeMode mode, UUID userId, Map<String, UUID> attributes) {
        this.mode = Objects.requireNonNull(mode, "mode");
        this.userId = Objects.requireNonNull(userId, "userId");
        if (attributes == null || attributes.isEmpty()) {
            this.attributes = Map.of();
        } else {
            this.attributes = Collections.unmodifiableMap(new HashMap<>(attributes));
        }
    }

    public static OperatorScope superAdmin(UUID userId) {
        return new OperatorScope(OperatorScopeMode.SUPER_ADMIN, userId, Map.of());
    }

    public static OperatorScope platform(UUID userId) {
        return new OperatorScope(OperatorScopeMode.PLATFORM, userId, Map.of());
    }

    public static OperatorScope scoped(UUID userId, Map<String, UUID> attributes) {
        return new OperatorScope(OperatorScopeMode.SCOPED, userId, attributes);
    }

    public OperatorScopeMode getMode() {
        return mode;
    }

    public UUID getUserId() {
        return userId;
    }

    public Map<String, UUID> getAttributes() {
        return attributes;
    }

    public boolean isPlatformWide() {
        return mode == OperatorScopeMode.SUPER_ADMIN || mode == OperatorScopeMode.PLATFORM;
    }

    public boolean isScoped() {
        return mode == OperatorScopeMode.SCOPED;
    }

    public Optional<UUID> getAttribute(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(attributes.get(key));
    }

    public UUID requireAttribute(String key) {
        return getAttribute(key).orElseThrow(() ->
                new IllegalStateException("OperatorScope 缺少属性: " + key));
    }
}

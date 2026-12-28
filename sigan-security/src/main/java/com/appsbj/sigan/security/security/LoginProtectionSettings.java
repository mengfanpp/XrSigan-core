package com.appsbj.sigan.security.security;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * 登录限流配置（存于 system_configs.login.ratelimit.config）
 *
 * @author XrSigan
 * @version 2.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginProtectionSettings {

    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.shared();

    private boolean failOpen = true;
    private ChannelSettings web = ChannelSettings.defaultWeb();
    private ChannelSettings api = ChannelSettings.defaultApi();

    public static LoginProtectionSettings defaults() {
        LoginProtectionSettings settings = new LoginProtectionSettings();
        settings.setFailOpen(true);
        settings.setWeb(ChannelSettings.defaultWeb());
        settings.setApi(ChannelSettings.defaultApi());
        return settings;
    }

    public static LoginProtectionSettings fromJson(String json) {
        if (json == null || json.isBlank()) {
            return defaults();
        }
        try {
            LoginProtectionSettings settings = OBJECT_MAPPER.readValue(json, LoginProtectionSettings.class);
            if (settings.getWeb() == null) {
                settings.setWeb(ChannelSettings.defaultWeb());
            }
            if (settings.getApi() == null) {
                settings.setApi(ChannelSettings.defaultApi());
            }
            return settings;
        } catch (JacksonException e) {
            return defaults();
        }
    }

    public String toJson() {
        try {
            return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(this);
        } catch (JacksonException e) {
            return "{}";
        }
    }

    public ChannelSettings channel(LoginProtectionChannel channel) {
        return channel == LoginProtectionChannel.API ? api : web;
    }

    public boolean isFailOpen() {
        return failOpen;
    }

    public void setFailOpen(boolean failOpen) {
        this.failOpen = failOpen;
    }

    public ChannelSettings getWeb() {
        return web;
    }

    public void setWeb(ChannelSettings web) {
        this.web = web;
    }

    public ChannelSettings getApi() {
        return api;
    }

    public void setApi(ChannelSettings api) {
        this.api = api;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChannelSettings {
        private boolean enabled = true;
        private RateLimitRule burst = new RateLimitRule(true, 2, 2);
        private RateLimitRule sustained = new RateLimitRule(true, 10, 60);
        private int blockSeconds = 300;
        private int maxFailedAttempts = 5;
        private int lockDurationSeconds = 1800;

        public static ChannelSettings defaultWeb() {
            ChannelSettings settings = new ChannelSettings();
            settings.setEnabled(true);
            settings.setBurst(new RateLimitRule(true, 2, 2));
            settings.setSustained(new RateLimitRule(true, 10, 60));
            settings.setBlockSeconds(300);
            settings.setMaxFailedAttempts(5);
            settings.setLockDurationSeconds(1800);
            return settings;
        }

        public static ChannelSettings defaultApi() {
            ChannelSettings settings = new ChannelSettings();
            settings.setEnabled(true);
            settings.setBurst(new RateLimitRule(true, 5, 2));
            settings.setSustained(new RateLimitRule(true, 20, 60));
            settings.setBlockSeconds(300);
            settings.setMaxFailedAttempts(5);
            settings.setLockDurationSeconds(1800);
            return settings;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public RateLimitRule getBurst() {
            return burst;
        }

        public void setBurst(RateLimitRule burst) {
            this.burst = burst;
        }

        public RateLimitRule getSustained() {
            return sustained;
        }

        public void setSustained(RateLimitRule sustained) {
            this.sustained = sustained;
        }

        public int getBlockSeconds() {
            return blockSeconds;
        }

        public void setBlockSeconds(int blockSeconds) {
            this.blockSeconds = blockSeconds;
        }

        public int getMaxFailedAttempts() {
            return maxFailedAttempts;
        }

        public void setMaxFailedAttempts(int maxFailedAttempts) {
            this.maxFailedAttempts = maxFailedAttempts;
        }

        public int getLockDurationSeconds() {
            return lockDurationSeconds;
        }

        public void setLockDurationSeconds(int lockDurationSeconds) {
            this.lockDurationSeconds = lockDurationSeconds;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RateLimitRule {
        private boolean enabled = true;
        private int limit = 10;
        private int windowSeconds = 60;

        public RateLimitRule() {
        }

        public RateLimitRule(boolean enabled, int limit, int windowSeconds) {
            this.enabled = enabled;
            this.limit = limit;
            this.windowSeconds = windowSeconds;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getLimit() {
            return limit;
        }

        public void setLimit(int limit) {
            this.limit = limit;
        }

        public int getWindowSeconds() {
            return windowSeconds;
        }

        public void setWindowSeconds(int windowSeconds) {
            this.windowSeconds = windowSeconds;
        }
    }
}

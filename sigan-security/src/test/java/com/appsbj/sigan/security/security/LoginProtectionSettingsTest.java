package com.appsbj.sigan.security.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginProtectionSettingsTest {

    @Test
    void defaultsAndJsonRoundTrip() {
        LoginProtectionSettings defaults = LoginProtectionSettings.defaults();
        assertTrue(defaults.isFailOpen());
        assertEquals(2, defaults.channel(LoginProtectionChannel.WEB).getBurst().getLimit());
        assertEquals(5, defaults.channel(LoginProtectionChannel.API).getBurst().getLimit());

        LoginProtectionSettings parsed = LoginProtectionSettings.fromJson(defaults.toJson());
        assertEquals(defaults.getWeb().getMaxFailedAttempts(), parsed.getWeb().getMaxFailedAttempts());
        assertEquals(LoginProtectionSettings.defaults().getApi().getSustained().getLimit(),
                LoginProtectionSettings.fromJson("not-json").getApi().getSustained().getLimit());
        assertEquals(2, LoginProtectionSettings.fromJson(" ").getWeb().getBurst().getLimit());
    }
}

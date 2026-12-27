package com.zyndex.auth;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeviceSessionPrivacyTest {
    @Test void sessionResponseDoesNotExposeReplayableDeviceToken() {
        var device = Map.<String, Object>of("id", 42L, "device_token", "synthetic-device-credential");
        var current = UserController.sessionView(device, "synthetic-device-credential");
        assertEquals(42L, current.get("id"));
        assertEquals(true, current.get("current_device"));
        assertFalse(current.containsKey("device_token"));
        var other = UserController.sessionView(device, "different-synthetic-token");
        assertEquals(false, other.get("current_device"));
        assertFalse(other.containsKey("device_token"));
        assertEquals(false, UserController.sessionView(device, null).get("current_device"));
    }
}

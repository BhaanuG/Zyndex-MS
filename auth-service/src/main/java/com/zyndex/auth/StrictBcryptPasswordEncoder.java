package com.zyndex.auth;

import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Reject inputs that exceed bcrypt's supported byte length rather than silently truncating. */
final class StrictBcryptPasswordEncoder extends BCryptPasswordEncoder {
    static boolean validLength(CharSequence rawPassword) {
        return rawPassword != null && rawPassword.toString().getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @Override public String encode(CharSequence rawPassword) {
        if (!validLength(rawPassword)) throw new IllegalArgumentException("Password exceeds bcrypt's 72-byte limit.");
        return super.encode(rawPassword);
    }

    @Override public boolean matches(CharSequence rawPassword, String encodedPassword) {
        return validLength(rawPassword) && super.matches(rawPassword, encodedPassword);
    }
}

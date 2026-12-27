package com.zyndex.gateway;

/** Accept only bounded compact, signed JWTs. This application never issues JWE tokens. */
final class JwtTokenShape {
    private JwtTokenShape() {}
    static boolean isSignedCompact(String token) {
        return token != null && token.length() <= 8192
                && token.matches("[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+");
    }
}

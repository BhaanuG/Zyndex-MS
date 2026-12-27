package com.zyndex.gateway;

import org.junit.jupiter.api.Test;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class JwtTokenShapeTest {
    @Test void rejectsEncryptedMalformedAndOversizeTokensBeforeLibraryParsing() {
        assertTrue(JwtTokenShape.isSignedCompact("a.b.c"));
        assertFalse(JwtTokenShape.isSignedCompact("a.b.c.d.e"));
        assertFalse(JwtTokenShape.isSignedCompact("a..c"));
        assertFalse(JwtTokenShape.isSignedCompact("a".repeat(8193) + ".b.c"));
    }
    @Test void applicationParserDisablesCompressionButAcceptsRegularSignedToken() {
        var key = Keys.hmacShaKeyFor("synthetic-fixture-signing-key-at-least-32-bytes".getBytes(StandardCharsets.UTF_8));
        String regular = Jwts.builder().subject("fixture").signWith(key).compact();
        String compressed = Jwts.builder().subject("fixture").compressWith(Jwts.ZIP.DEF).signWith(key).compact();
        var parser = Jwts.parser().verifyWith(key).zip().clear().and().build();
        assertEquals("fixture", parser.parseSignedClaims(regular).getPayload().getSubject());
        assertThrows(io.jsonwebtoken.JwtException.class, () -> parser.parseSignedClaims(compressed));
    }
}

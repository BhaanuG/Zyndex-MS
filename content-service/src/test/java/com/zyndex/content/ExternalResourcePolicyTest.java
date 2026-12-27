package com.zyndex.content;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExternalResourcePolicyTest {
    @Test void retrievalIsDisabledWithoutApprovedHost() {
        assertThrows(ApiException.class, () -> ExternalResourcePolicy.requireApproved("https://files.example.test/file.pdf", ""));
    }
    @Test void onlyExactConfiguredHttpsOriginIsAccepted() {
        String hosts = "files.example.test";
        assertEquals("files.example.test", ExternalResourcePolicy.requireApproved("https://files.example.test/file.pdf", hosts).getHost());
        assertThrows(ApiException.class, () -> ExternalResourcePolicy.requireApproved("http://files.example.test/file.pdf", hosts));
        assertThrows(ApiException.class, () -> ExternalResourcePolicy.requireApproved("https://other.example.test/file.pdf", hosts));
        assertThrows(ApiException.class, () -> ExternalResourcePolicy.requireApproved("https://files.example.test:8443/file.pdf", hosts));
        assertThrows(ApiException.class, () -> ExternalResourcePolicy.requireApproved("https://127.0.0.1/file.pdf", "127.0.0.1"));
    }
    @Test void filenamesCannotContainHeaderControlCharacters() {
        assertEquals("report___.pdf", ExternalResourcePolicy.safeFilename("report\r\n\".pdf", "resource"));
    }
}

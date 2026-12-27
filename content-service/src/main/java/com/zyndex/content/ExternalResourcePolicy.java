package com.zyndex.content;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;

/** Legacy external resource retrieval is disabled unless an operator approves an exact HTTPS host. */
final class ExternalResourcePolicy {
    static final int MAX_BYTES = 8 * 1024 * 1024;
    private ExternalResourcePolicy() {}

    static URI requireApproved(String input, String configuredHosts) {
        Set<String> hosts = Arrays.stream((configuredHosts == null ? "" : configuredHosts).split(","))
                .map(String::trim).filter(s -> !s.isBlank()).map(s -> s.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
        try {
            URI uri = URI.create(input);
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || uri.getRawUserInfo() != null
                    || uri.getFragment() != null || (uri.getPort() != -1 && uri.getPort() != 443)
                    || !hosts.contains(host.toLowerCase(Locale.ROOT))
                    || !host.matches("(?i)[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?\\.[a-z]{2,63}")) {
                throw denied();
            }
            return uri;
        } catch (IllegalArgumentException invalid) {
            throw denied();
        }
    }

    static void requirePublicHost(URI uri) throws java.io.IOException {
        for (java.net.InetAddress address : java.net.InetAddress.getAllByName(uri.getHost())) {
            byte[] bytes = address.getAddress();
            boolean nonPublic = address.isAnyLocalAddress() || address.isLoopbackAddress()
                    || address.isLinkLocalAddress() || address.isSiteLocalAddress() || address.isMulticastAddress();
            if (bytes.length == 4) {
                int first = bytes[0] & 255, second = bytes[1] & 255;
                nonPublic |= first == 0 || first >= 224 || (first == 100 && second >= 64 && second <= 127);
            } else if (bytes.length == 16) {
                nonPublic |= (bytes[0] & 254) == 252;
            }
            if (nonPublic) throw denied();
        }
    }

    static String safeFilename(String candidate, String fallback) {
        String input = candidate == null || candidate.isBlank() ? fallback : candidate;
        String safe = (input == null ? "resource" : input).replaceAll("[^a-zA-Z0-9._ -]", "_").trim();
        if (safe.isBlank() || ".".equals(safe) || "..".equals(safe)) return "resource";
        return safe.substring(0, Math.min(safe.length(), 160));
    }

    private static ApiException denied() {
        return new ApiException(HttpStatus.FORBIDDEN, "External resource host is not approved.");
    }
}

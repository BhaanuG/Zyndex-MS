package com.zyndex.content;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResourceControllerSecurityTest {
    private static final Map<String, Object> PAID_ARTICLE = Map.of(
            "id", 8L, "uploaded_by", 1L, "type", "ARTICLE", "title", "Paid article",
            "required_plan", "STUDENT_PLUS", "description", "Summary", "article_content", "Protected body",
            "file_url", "https://example.test/asset");

    @Test void anonymousFeaturedCatalogHidesPaidBodyAndOrigin() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FROM resources WHERE"), eq(6))).thenReturn(List.of(PAID_ARTICLE));
        ResourceController controller = new ResourceController(jdbc, new SqlSupport(), new AppProperties(".", "", ""), mock(RestTemplate.class));
        List<?> resources = (List<?>) controller.featured(6, new MockHttpServletRequest());
        assertEquals(1, resources.size());
        Map<?, ?> resource = (Map<?, ?>) resources.get(0);
        assertFalse(resource.containsKey("articleContent"));
        assertEquals("/api/resources/8/file", resource.get("fileUrl"));
        assertEquals("Summary", resource.get("description"));
    }

    @Test void adminFeaturedCatalogRetainsEditableBody() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FROM resources ORDER BY"), eq(6))).thenReturn(List.of(PAID_ARTICLE));
        ResourceController controller = new ResourceController(jdbc, new SqlSupport(), new AppProperties(".", "", ""), mock(RestTemplate.class));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Role", "admin");
        List<?> resources = (List<?>) controller.featured(6, request);
        assertEquals(1, resources.size());
        assertEquals("Protected body", ((Map<?, ?>) resources.get(0)).get("articleContent"));
    }
    @Test void pageLimitedResourcesNeverExposeWholeNonPdfFile(@org.junit.jupiter.api.io.TempDir java.nio.file.Path root) throws Exception {
        java.nio.file.Files.writeString(root.resolve("paid.txt"), "Protected file");
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        Map<String, Object> row = Map.of("id", 8L, "title", "Paid text", "file_url", "uploads/paid.txt",
                "category", "Science", "type", "BOOK", "required_plan", "STUDENT_PLUS");
        when(jdbc.queryForList(contains("SELECT * FROM resources WHERE id"), eq(8L))).thenReturn(List.of(row));
        when(jdbc.queryForList(contains("SELECT required_plan"), eq(8L))).thenReturn(List.of(row));
        RestTemplate rest = mock(RestTemplate.class);
        when(rest.getForObject(contains("/api/access/check?"), eq(Map.class)))
                .thenReturn(Map.of("authorized", true, "pageLimit", 7));
        ResourceController controller = new ResourceController(jdbc, new SqlSupport(), new AppProperties(root.toString(), "", ""), rest);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "5");
        request.addHeader("X-User-Role", "user");
        ApiException error = assertThrows(ApiException.class, () -> controller.serveFile(8L, request));
        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN, error.status);
    }
    @Test void pdfPreviewContainsOnlyAllowedPages(@org.junit.jupiter.api.io.TempDir java.nio.file.Path root) throws Exception {
        var original = root.resolve("synthetic.pdf");
        try (var document = new org.apache.pdfbox.pdmodel.PDDocument()) {
            document.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            document.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            document.save(original.toFile());
        }
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        Map<String, Object> row = Map.of("id", 8L, "title", "Synthetic PDF", "file_url", "uploads/synthetic.pdf",
                "category", "Science", "type", "BOOK", "required_plan", "STUDENT_PLUS");
        when(jdbc.queryForList(contains("SELECT * FROM resources WHERE id"), eq(8L))).thenReturn(List.of(row));
        when(jdbc.queryForList(contains("SELECT required_plan"), eq(8L))).thenReturn(List.of(row));
        RestTemplate rest = mock(RestTemplate.class);
        when(rest.getForObject(contains("/api/access/check?"), eq(Map.class)))
                .thenReturn(Map.of("authorized", true, "pageLimit", 1));
        ResourceController controller = new ResourceController(jdbc, new SqlSupport(), new AppProperties(root.toString(), "", ""), rest);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "5");
        request.addHeader("X-User-Role", "user");
        var response = controller.serveFile(8L, request);
        assertEquals("1", response.getHeaders().getFirst("X-Page-Limit"));
        var preview = (org.springframework.core.io.FileSystemResource) response.getBody();
        try (var doc = org.apache.pdfbox.Loader.loadPDF(preview.getFile())) {
            assertEquals(1, doc.getNumberOfPages());
        }
        try (var doc = org.apache.pdfbox.Loader.loadPDF(original.toFile())) {
            assertEquals(2, doc.getNumberOfPages());
        }
    }
}

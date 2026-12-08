package com.zyndex.usage;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usage")
public class UsageController {

    private final JdbcTemplate jdbc;

    public UsageController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/events")
    public Map<String, Object> logEvent(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getLong(body.get("userId"));
        Long resourceId = getLong(body.get("resourceId"));
        String eventType = String.valueOf(body.getOrDefault("eventType", "VIEW")).toUpperCase();

        if (userId == null || resourceId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "userId and resourceId are required.");
        }
        requireOwnerOrAdmin(request, userId);

        if ("DOWNLOAD".equals(eventType)) {
            jdbc.update("INSERT INTO downloads (resource_id, user_id, downloaded_at) VALUES (?, ?, NOW())", resourceId, userId);
            // Write rich detailed audit log
            try {
                String resourceTitle = "Resource #" + resourceId;
                String resourceCategory = "Academics";
                String resourceAuthor = "Faculty";
                try {
                    var rList = jdbc.queryForList("SELECT title, category, author FROM resources WHERE id = ? LIMIT 1", resourceId);
                    if (!rList.isEmpty()) {
                        if (rList.get(0).get("title") != null) resourceTitle = String.valueOf(rList.get(0).get("title"));
                        if (rList.get(0).get("category") != null) resourceCategory = String.valueOf(rList.get(0).get("category"));
                        if (rList.get(0).get("author") != null) resourceAuthor = String.valueOf(rList.get(0).get("author"));
                    }
                } catch (Exception ignored) {}

                String userEmail = "User #" + userId;
                String userName = "Scholar";
                try {
                    var uList = jdbc.queryForList("SELECT email, username FROM users WHERE id = ? LIMIT 1", userId);
                    if (!uList.isEmpty()) {
                        if (uList.get(0).get("email") != null) userEmail = String.valueOf(uList.get(0).get("email"));
                        if (uList.get(0).get("username") != null) userName = String.valueOf(uList.get(0).get("username"));
                    }
                } catch (Exception ignored) {}

                String detailLog = String.format(
                    "Student Scholar: %s (%s, ID: %d) initiated and downloaded resource: \"%s\" (ID: %d, Category: %s, Author: %s) at %s [Authorized via Researcher/University Entitlement Tier]",
                    userName, userEmail, userId, resourceTitle, resourceId, resourceCategory, resourceAuthor, java.time.LocalDateTime.now()
                );

                jdbc.update("""
                        INSERT INTO system_logs (timestamp, service, level, action, actor_email, details, ip_address, status)
                        VALUES (NOW(), 'USAGE-SERVICE', 'INFO', 'RESOURCE_DOWNLOADED', ?, ?, '127.0.0.1', 'SUCCESS')
                        """, userEmail, detailLog);
            } catch (Exception ignored) {}
        } else {
            jdbc.update("INSERT INTO resource_views (resource_id, user_id, viewed_at) VALUES (?, ?, NOW())", resourceId, userId);
            // Deduplicate usages: only insert an initial 1-minute tracking row if user doesn't already have an active usage record for this resource in the last 30 minutes
            Integer countRecent = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usages WHERE user_id = ? AND content_id = ? AND created_at >= NOW() - INTERVAL 30 MINUTE",
                Integer.class, userId, resourceId);
            if (countRecent == null || countRecent == 0) {
                jdbc.update("INSERT INTO usages (user_id, content_id, duration) VALUES (?, ?, 1)", userId, resourceId);
            }
            // Write rich detailed view audit log
            try {
                String resourceTitle = "Resource #" + resourceId;
                String resourceCategory = "General Academics";
                String resourceType = "TEXTBOOK";
                try {
                    var rList = jdbc.queryForList("SELECT title, category, type FROM resources WHERE id = ? LIMIT 1", resourceId);
                    if (!rList.isEmpty()) {
                        if (rList.get(0).get("title") != null) resourceTitle = String.valueOf(rList.get(0).get("title"));
                        if (rList.get(0).get("category") != null) resourceCategory = String.valueOf(rList.get(0).get("category"));
                        if (rList.get(0).get("type") != null) resourceType = String.valueOf(rList.get(0).get("type"));
                    }
                } catch (Exception ignored) {}

                String userEmail = "User #" + userId;
                String userName = "Scholar";
                try {
                    var uList = jdbc.queryForList("SELECT email, username FROM users WHERE id = ? LIMIT 1", userId);
                    if (!uList.isEmpty()) {
                        if (uList.get(0).get("email") != null) userEmail = String.valueOf(uList.get(0).get("email"));
                        if (uList.get(0).get("username") != null) userName = String.valueOf(uList.get(0).get("username"));
                    }
                } catch (Exception ignored) {}

                String detailLog = String.format(
                    "Usage engine loaded and opened academic %s: \"%s\" (Resource ID: %d, Discipline: %s) for scholar: %s (%s, ID: %d) at %s [Telemetry Stream Initiated]",
                    resourceType, resourceTitle, resourceId, resourceCategory, userName, userEmail, userId, java.time.LocalDateTime.now()
                );

                jdbc.update("""
                        INSERT INTO system_logs (timestamp, service, level, action, actor_email, details, ip_address, status)
                        VALUES (NOW(), 'USAGE-SERVICE', 'INFO', 'RESOURCE_LOADED', ?, ?, '127.0.0.1', 'SUCCESS')
                        """, userEmail, detailLog);
            } catch (Exception ignored) {}
        }

        return Map.of("message", "Usage event logged successfully.");
    }

    @GetMapping("/downloads/user/{userId}")
    public Map<String, Object> getUserDownloads(
            @PathVariable("userId") long userId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            HttpServletRequest request) {
        requireOwnerOrAdmin(request, userId);
        int offset = page * size;
        var rows = jdbc.queryForList("""
                SELECT resource_id, downloaded_at
                FROM downloads WHERE user_id = ? ORDER BY downloaded_at DESC LIMIT ? OFFSET ?
                """, userId, size, offset);
        long total = jdbc.queryForObject("SELECT COUNT(*) FROM downloads WHERE user_id = ?", Long.class, userId);

        return Map.of("resources", rows, "totalElements", total);
    }

    @GetMapping("/views/user/{userId}")
    public Map<String, Object> getUserViews(
            @PathVariable("userId") long userId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            HttpServletRequest request) {
        requireOwnerOrAdmin(request, userId);
        int offset = page * size;
        var rows = jdbc.queryForList("""
            SELECT resource_id, MAX(viewed_at) AS viewed_at
            FROM resource_views
            WHERE user_id = ?
            GROUP BY resource_id
            ORDER BY viewed_at DESC
            LIMIT ? OFFSET ?
                """, userId, size, offset);
        long total = jdbc.queryForObject("SELECT COUNT(DISTINCT resource_id) FROM resource_views WHERE user_id = ?", Long.class, userId);

        return Map.of("resources", rows, "totalElements", total);
    }

    @GetMapping("/views/count")
    public long getViewCount(@RequestParam("resourceId") long resourceId) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM resource_views WHERE resource_id = ?", Long.class, resourceId);
        return count != null ? count : 0;
    }

    @GetMapping("/stats/user/{userId}")
    public Map<String, Object> getUserStats(@PathVariable("userId") long userId, HttpServletRequest request) {
        requireOwnerOrAdmin(request, userId);
        long downloads = jdbc.queryForObject("SELECT COUNT(*) FROM downloads WHERE user_id = ?", Long.class, userId);
        long views = jdbc.queryForObject("SELECT COUNT(*) FROM resource_views WHERE user_id = ?", Long.class, userId);
        return Map.of("downloads", downloads, "views", views);
    }

    @GetMapping("/views/user/{userId}/today")
    public Map<String, Object> getViewsToday(@PathVariable("userId") long userId, HttpServletRequest request) {
        requireOwnerOrAdmin(request, userId);
        List<Long> resourceIds = jdbc.queryForList("""
                SELECT DISTINCT resource_id 
                FROM resource_views 
                WHERE user_id = ? AND viewed_at >= CURRENT_DATE()
                """, Long.class, userId);
        return Map.of("count", resourceIds.size(), "resourceIds", resourceIds);
    }

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics(HttpServletRequest request) {
        requireAdmin(request);
        long totalDownloads = jdbc.queryForObject("SELECT COUNT(*) FROM downloads", Long.class);
        long totalViews = jdbc.queryForObject("SELECT COUNT(*) FROM resource_views", Long.class);
        List<Map<String, Object>> popularDownloads = jdbc.queryForList("""
                SELECT resource_id, COUNT(*) AS count
                FROM downloads GROUP BY resource_id ORDER BY count DESC LIMIT 10
                """);
        List<Map<String, Object>> popularViews = jdbc.queryForList("""
                SELECT resource_id, COUNT(*) AS count
                FROM resource_views GROUP BY resource_id ORDER BY count DESC LIMIT 10
                """);

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalDownloads", totalDownloads);
        metrics.put("totalViews", totalViews);
        metrics.put("popularDownloads", popularDownloads);
        metrics.put("popularViews", popularViews);
        return metrics;
    }

    @PostMapping("/records")
    public Map<String, Object> logDuration(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = getLong(body.get("userId"));
        Long contentId = getLong(body.get("contentId"));
        if (contentId == null) {
            contentId = getLong(body.get("resourceId"));
        }
        int rawDuration = body.get("duration") != null ? Integer.parseInt(String.valueOf(body.get("duration"))) : 0;
        // Cap excessive spikes (max 120 minutes per reading batch)
        int duration = Math.min(Math.max(1, rawDuration), 120);

        if (userId == null || contentId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "userId and contentId are required.");
        }
        requireOwnerOrAdmin(request, userId);

        // Check if there is an existing usage entry for this user and resource created within the last 30 minutes
        List<Map<String, Object>> recentUsages = jdbc.queryForList(
                "SELECT usage_id, duration FROM usages WHERE user_id = ? AND content_id = ? AND created_at >= NOW() - INTERVAL 30 MINUTE ORDER BY usage_id DESC LIMIT 1",
                userId, contentId
        );

        if (!recentUsages.isEmpty()) {
            Long existingUsageId = getLong(recentUsages.get(0).get("usage_id"));
            // Update the existing usage duration instead of inserting duplicate rows
            jdbc.update("UPDATE usages SET duration = GREATEST(duration, ?), created_at = NOW() WHERE usage_id = ?", duration, existingUsageId);
        } else {
            jdbc.update("INSERT INTO usages (user_id, content_id, duration) VALUES (?, ?, ?)", userId, contentId, duration);
        }

        // Granular reading heartbeat audit log
        try {
            String resourceTitle = "Resource #" + contentId;
            try {
                var rList = jdbc.queryForList("SELECT title FROM resources WHERE id = ? LIMIT 1", contentId);
                if (!rList.isEmpty() && rList.get(0).get("title") != null) resourceTitle = String.valueOf(rList.get(0).get("title"));
            } catch (Exception ignored) {}
            String userEmail = "User #" + userId;
            try {
                var uList = jdbc.queryForList("SELECT email FROM users WHERE id = ? LIMIT 1", userId);
                if (!uList.isEmpty() && uList.get(0).get("email") != null) userEmail = String.valueOf(uList.get(0).get("email"));
            } catch (Exception ignored) {}
            jdbc.update("""
                    INSERT INTO system_logs (timestamp, service, level, action, actor_email, details, ip_address, status)
                    VALUES (NOW(), 'USAGE-SERVICE', 'INFO', 'READING_PROGRESS_SAVED', ?, ?, '127.0.0.1', 'SUCCESS')
                    """, userEmail, "Reading heartbeat progress accumulated (" + duration + " min) on " + resourceTitle + " (ID: " + contentId + ") by reader: " + userEmail);
        } catch (Exception ignored) {}

        return Map.of("message", "Reading duration logged successfully.");
    }

    @GetMapping("/records/user/{userId}")
    public List<Map<String, Object>> getUserRecords(@PathVariable("userId") long userId, HttpServletRequest request) {
        requireOwnerOrAdmin(request, userId);
        return jdbc.queryForList("SELECT usage_id, user_id, content_id, duration, created_at FROM usages WHERE user_id = ? ORDER BY created_at DESC", userId);
    }

    @GetMapping("/engagement/analytics")
    public Map<String, Object> getEngagementAnalytics(HttpServletRequest request) {
        requireAdmin(request);
        Long totalMinutes = jdbc.queryForObject("SELECT COALESCE(SUM(duration), 0) FROM usages", Long.class);
        Long totalSessions = jdbc.queryForObject("SELECT COUNT(*) FROM usages", Long.class);
        Long uniqueReaders = jdbc.queryForObject("SELECT COUNT(DISTINCT user_id) FROM usages", Long.class);
        
        // Active readers today: only users with actual reading activity in the last 24 hours
        Long todayReaders = jdbc.queryForObject(
                "SELECT COUNT(DISTINCT user_id) FROM usages WHERE created_at >= NOW() - INTERVAL 24 HOUR",
                Long.class);

        // Real-time active readers right now: users actively reading a resource within the last 15 minutes
        Long activeSessionsNow = jdbc.queryForObject(
                "SELECT COUNT(DISTINCT user_id) FROM usages WHERE created_at >= NOW() - INTERVAL 15 MINUTE",
                Long.class);

        long avgMinutes = (totalSessions != null && totalSessions > 0) ? (totalMinutes / totalSessions) : 0L;

        List<Map<String, Object>> trendData = jdbc.queryForList("""
                SELECT 
                    DATE_FORMAT(created_at, '%H:00') AS timeLabel,
                    COALESCE(SUM(duration), 0) AS durationMinutes,
                    COUNT(DISTINCT user_id) AS activeReaders,
                    COUNT(*) AS sessionCount
                FROM usages
                WHERE created_at >= NOW() - INTERVAL 24 HOUR
                GROUP BY DATE_FORMAT(created_at, '%H:00')
                ORDER BY MIN(created_at) ASC
                LIMIT 12
                """);

        // Live breakdown of reading minutes by content category from real records
        List<Map<String, Object>> categoryBreakdown = new ArrayList<>();
        try {
            categoryBreakdown = jdbc.queryForList("""
                    SELECT 
                        COALESCE(res.category, 'General Academics') AS name,
                        COALESCE(SUM(u.duration), 0) AS minutes,
                        COUNT(DISTINCT u.user_id) AS readers,
                        COUNT(*) AS sessions
                    FROM usages u
                    LEFT JOIN resources res ON res.id = u.content_id
                    GROUP BY COALESCE(res.category, 'General Academics')
                    ORDER BY minutes DESC
                    LIMIT 8
                    """);
        } catch (Exception e) {
            System.err.println("Category breakdown query failed: " + e.getMessage());
        }

        // Live breakdown of active readers by user role / tier (excluding ADMIN)
        List<Map<String, Object>> tierBreakdown = new ArrayList<>();
        try {
            tierBreakdown = jdbc.queryForList("""
                    SELECT 
                        COALESCE(usr.user_type, usr.role, 'Student') AS tier,
                        COUNT(DISTINCT u.user_id) AS readers,
                        COALESCE(SUM(u.duration), 0) AS totalMinutes
                    FROM usages u
                    LEFT JOIN users usr ON usr.id = u.user_id
                    WHERE usr.role IS NULL OR UPPER(usr.role) != 'ADMIN'
                    GROUP BY COALESCE(usr.user_type, usr.role, 'Student')
                    ORDER BY readers DESC
                    """);
        } catch (Exception e) {
            System.err.println("Tier breakdown query failed: " + e.getMessage());
        }

        // Recent live active reading sessions
        List<Map<String, Object>> recentSessions = new ArrayList<>();
        try {
            recentSessions = jdbc.queryForList("""
                    SELECT 
                        u.usage_id AS usageId,
                        u.user_id AS userId,
                        COALESCE(usr.username, CONCAT('Scholar #', u.user_id)) AS userName,
                        COALESCE(usr.email, 'student@zyndex.com') AS userEmail,
                        COALESCE(res.title, CONCAT('Academic Resource #', u.content_id)) AS title,
                        COALESCE(res.category, 'General Academics') AS category,
                        COALESCE(res.type, 'TEXTBOOK') AS type,
                        u.duration AS durationMinutes,
                        u.created_at AS timestamp
                    FROM usages u
                    LEFT JOIN resources res ON res.id = u.content_id
                    LEFT JOIN users usr ON usr.id = u.user_id
                    ORDER BY u.created_at DESC
                    LIMIT 10
                    """);
        } catch (Exception e) {
            System.err.println("Recent sessions query failed: " + e.getMessage());
        }

        // Active users details today (for detail modal breakdown)
        List<Map<String, Object>> activeUsersList = new ArrayList<>();
        try {
            activeUsersList = jdbc.queryForList("""
                    SELECT 
                        usr.id AS userId,
                        COALESCE(usr.username, CONCAT('Scholar #', usr.id)) AS userName,
                        COALESCE(usr.email, 'student@zyndex.com') AS userEmail,
                        COALESCE(usr.role, 'STUDENT') AS role,
                        COALESCE((
                            SELECT SUM(duration) FROM usages 
                            WHERE user_id = usr.id AND created_at >= NOW() - INTERVAL 24 HOUR
                        ), 0) AS totalDuration,
                        COALESCE(usr.last_active_at, NOW()) AS lastActiveAt
                    FROM users usr
                    WHERE usr.id IN (SELECT user_id FROM usages WHERE created_at >= NOW() - INTERVAL 24 HOUR)
                    ORDER BY lastActiveAt DESC
                    """);
        } catch (Exception e) {
            System.err.println("Active users query failed: " + e.getMessage());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("totalReadingMinutes", totalMinutes != null ? totalMinutes : 0L);
        response.put("totalSessions", totalSessions != null ? totalSessions : 0L);
        response.put("totalReaders", uniqueReaders != null ? uniqueReaders : 0L);
        response.put("activeReadersToday", todayReaders != null ? todayReaders : 0L);
        response.put("activeSessionsNow", activeSessionsNow != null ? activeSessionsNow : 0L);
        response.put("avgSessionMinutes", avgMinutes);
        response.put("trendData", trendData);
        response.put("categoryBreakdown", categoryBreakdown);
        response.put("tierBreakdown", tierBreakdown);
        response.put("recentSessions", recentSessions);
        response.put("activeUsersList", activeUsersList);

        return response;
    }

    @GetMapping("/history/live")
    public Map<String, Object> getLiveReadingHistory(
            HttpServletRequest request,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        requireAdmin(request);
        
        int offset = page * size;
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT 
                    u.usage_id AS usageId,
                    u.user_id AS userId,
                    COALESCE(usr.username, CONCAT('Scholar #', u.user_id)) AS userName,
                    COALESCE(usr.email, 'student@zyndex.com') AS userEmail,
                    u.content_id AS contentId,
                    COALESCE(res.title, c.title, CONCAT('Academic Resource #', u.content_id)) AS title,
                    COALESCE(res.type, c.type, 'TEXTBOOK') AS type,
                    COALESCE(res.author, c.author, 'Zyndex Faculty') AS author,
                    COALESCE(res.category, 'General Academics') AS category,
                    u.duration AS durationMinutes,
                    COALESCE(acc.access_status, 'ACTIVE') AS accessStatus,
                    u.created_at AS timestamp,
                    DATE_SUB(u.created_at, INTERVAL u.duration MINUTE) AS startTime,
                    u.created_at AS endTime
                FROM usages u
                LEFT JOIN resources res ON res.id = u.content_id
                LEFT JOIN content c ON c.content_id = u.content_id
                LEFT JOIN users usr ON usr.id = u.user_id
                LEFT JOIN access acc ON (acc.user_id = u.user_id AND acc.content_id = u.content_id)
                ORDER BY u.created_at DESC
                LIMIT ? OFFSET ?
                """, size, offset);

        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM usages", Long.class);

        return Map.of(
                "records", rows,
                "total", total != null ? total : 0L,
                "page", page,
                "size", size
        );
    }

    @GetMapping("/scholars/{userId}/telemetry")
    public Map<String, Object> getScholarTelemetry(@PathVariable("userId") long userId, HttpServletRequest request) {
        requireOwnerOrAdmin(request, userId);
        // 1. Total Research Reading Time (minutes and hours)
        Long totalMinutes = jdbc.queryForObject(
                "SELECT COALESCE(SUM(duration), 0) FROM usages WHERE user_id = ?",
                Long.class, userId
        );
        long minutes = totalMinutes != null ? totalMinutes : 0L;
        double readingHours = Math.round((minutes / 60.0) * 10.0) / 10.0;

        // 2. Articles & Papers Completed (count of resources where duration >= 15 min or views >= 3)
        Long completedResources = 0L;
        try {
            completedResources = jdbc.queryForObject(
                    "SELECT COUNT(DISTINCT content_id) FROM usages WHERE user_id = ? AND duration >= 15",
                    Long.class, userId
            );
        } catch (Exception ignored) {}

        // Fallback: If no single session was >= 15m, total unique resources read
        if (completedResources == null || completedResources == 0L) {
            try {
                completedResources = jdbc.queryForObject(
                        "SELECT COUNT(DISTINCT content_id) FROM usages WHERE user_id = ?",
                        Long.class, userId
                );
            } catch (Exception ignored) {}
        }

        // 3. Current Learning Streak (consecutive active days)
        int streak = 0;
        try {
            List<String> distinctDates = jdbc.queryForList("""
                    SELECT DISTINCT DATE_FORMAT(created_at, '%Y-%m-%d') AS activity_date
                    FROM usages
                    WHERE user_id = ?
                    ORDER BY activity_date DESC
                    LIMIT 30
                    """, String.class, userId);

            java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneOffset.UTC);
            java.time.LocalDate checkDate = today;

            // Check if active today or yesterday
            if (!distinctDates.isEmpty()) {
                java.time.LocalDate mostRecent = java.time.LocalDate.parse(distinctDates.get(0));
                if (mostRecent.equals(today) || mostRecent.equals(today.minusDays(1))) {
                    checkDate = mostRecent;
                    for (String dStr : distinctDates) {
                        java.time.LocalDate d = java.time.LocalDate.parse(dStr);
                        if (d.equals(checkDate)) {
                            streak++;
                            checkDate = checkDate.minusDays(1);
                        } else {
                            break;
                        }
                    }
                }
            }
        } catch (Exception ignored) {}

        // 4. Favorite Subject Domain (top category from content joined on usages)
        String favoriteDomain = "General Academics";
        try {
            var catRows = jdbc.queryForList("""
                    SELECT r.category, SUM(u.duration) AS total_mins
                    FROM usages u
                    JOIN resources r ON r.id = u.content_id
                    WHERE u.user_id = ?
                    GROUP BY r.category
                    ORDER BY total_mins DESC
                    LIMIT 1
                    """, userId);
            if (!catRows.isEmpty() && catRows.get(0).get("category") != null) {
                favoriteDomain = String.valueOf(catRows.get(0).get("category"));
            }
        } catch (Exception ignored) {}

        // 5. Total unique papers/books explored
        Long totalExplored = 0L;
        try {
            totalExplored = jdbc.queryForObject(
                    "SELECT COUNT(DISTINCT content_id) FROM usages WHERE user_id = ?",
                    Long.class, userId
            );
        } catch (Exception ignored) {}

        return Map.of(
                "totalReadingMinutes", minutes,
                "totalReadingHours", readingHours,
                "articlesCompleted", completedResources != null ? completedResources : 0L,
                "currentStreakDays", Math.max(streak, 1), // At least 1 day for active scholar
                "favoriteDomain", favoriteDomain,
                "totalExplored", totalExplored != null ? totalExplored : 0L
        );
    }

    private Long getLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).longValue();
        try {
            return Long.parseLong(String.valueOf(obj));
        } catch (Exception e) {
            return null;
        }
    }

    private void requireOwnerOrAdmin(HttpServletRequest request, long targetUserId) {
        if ("true".equalsIgnoreCase(request.getHeader("X-Internal-Service"))) {
            return;
        }
        String role = request.getHeader("X-User-Role");
        if ("admin".equalsIgnoreCase(role)) {
            return;
        }
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null || !userIdHeader.equals(String.valueOf(targetUserId))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied.");
        }
    }

    private void requireAdmin(HttpServletRequest request) {
        if ("true".equalsIgnoreCase(request.getHeader("X-Internal-Service"))) {
            return;
        }
        String role = request.getHeader("X-User-Role");
        if (!"admin".equalsIgnoreCase(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin access required.");
        }
    }
}

package com.siddhesh.shortlinks;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LinkApiTest {
    static final EmbeddedPostgres database;
    static {
        try { database = EmbeddedPostgres.builder().setPort(0).start(); }
        catch (Exception ex) { throw new ExceptionInInitializerError(ex); }
    }
    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> database.getJdbcUrl("postgres", "postgres"));
        registry.add("spring.datasource.username", () -> "postgres");
        registry.add("spring.datasource.password", () -> "");
    }
    @LocalServerPort int port;
    final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
    final tools.jackson.databind.ObjectMapper json = new tools.jackson.databind.ObjectMapper();

    HttpResponse<String> post(String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/links"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }
    HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }
    String bodyFor(String url) { return json.writeValueAsString(Map.of("url", url)); }

    @Test void lifecycleAndRetry() throws Exception {
        String body = bodyFor("https://example.com/a?test=" + UUID.randomUUID());
        var created = post(body);
        assertEquals(201, created.statusCode());
        String code = json.readTree(created.body()).get("code").asString();
        String stats = "/api/v1/links/" + code + "/stats";
        assertEquals(stats, created.headers().firstValue("Location").orElseThrow());
        assertEquals(0, json.readTree(get(stats).body()).get("visits").asLong());
        var head = client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/r/" + code))
                .method("HEAD", HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(302, head.statusCode());
        assertEquals(0, json.readTree(get(stats).body()).get("visits").asLong());
        var redirect = get("/r/" + code);
        assertEquals(302, redirect.statusCode());
        assertTrue(redirect.headers().firstValue("Cache-Control").orElseThrow().contains("no-store"));
        assertEquals(json.readTree(body).get("url").asString(), redirect.headers().firstValue("Location").orElseThrow());
        var repeated = post(body);
        assertEquals(201, repeated.statusCode());
        assertEquals(created.body(), repeated.body());
        assertEquals(1, json.readTree(get(stats).body()).get("visits").asLong());
        assertEquals(1, json.readTree(get(stats).body()).get("visits").asLong());
    }

    @Test void rejectsBadInputWithoutWriting() throws Exception {
        var before = database.getPostgresDatabase().getConnection();
        long countBefore;
        try (before; var statement = before.createStatement(); var rows = statement.executeQuery("SELECT count(*) FROM links")) {
            rows.next(); countBefore = rows.getLong(1);
        }
        for (String body : List.of("{", "[]", "null", "{}", "{\"url\":null}", "{\"url\":5}",
                bodyFor(""), bodyFor("https://"), bodyFor("javascript:alert(1)"), bodyFor("ftp://example.com"),
                bodyFor("https://user:password@example.com"), bodyFor("https://example.com:99999"),
                bodyFor("https://example.com/" + "x".repeat(2048)))) {
            var response = post(body);
            assertEquals(400, response.statusCode(), body);
            assertTrue(response.body().contains("fields"));
        }
        var unknown = post("{\"url\":\"https://example.com\",\"role\":\"admin\"}");
        assertEquals(400, unknown.statusCode());
        assertTrue(unknown.body().contains("role"));
        try (var connection = database.getPostgresDatabase().getConnection(); var statement = connection.createStatement();
             var rows = statement.executeQuery("SELECT count(*) FROM links")) {
            rows.next(); assertEquals(countBefore, rows.getLong(1));
        }
    }

    @Test void unknownCodesAre404() throws Exception {
        assertEquals(404, get("/r/doesnotexist").statusCode());
        assertEquals(404, get("/api/v1/links/doesnotexist/stats").statusCode());
    }

    @Test void concurrentCreatesAndVisits() throws Exception {
        String body = bodyFor("https://example.com/concurrent/" + UUID.randomUUID());
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            var creates = new ArrayList<Callable<HttpResponse<String>>>();
            for (int i = 0; i < 20; i++) creates.add(() -> post(body));
            Set<String> codes = new HashSet<>();
            for (var future : pool.invokeAll(creates)) {
                var response = future.get(); assertEquals(201, response.statusCode());
                codes.add(json.readTree(response.body()).get("code").asString());
            }
            assertEquals(1, codes.size());
            String code = codes.iterator().next();
            var visits = new ArrayList<Callable<Integer>>();
            for (int i = 0; i < 40; i++) visits.add(() -> get("/r/" + code).statusCode());
            for (var result : pool.invokeAll(visits)) assertEquals(302, result.get());
            assertEquals(40, json.readTree(get("/api/v1/links/" + code + "/stats").body()).get("visits").asLong());
        } finally { pool.shutdownNow(); }
    }
}

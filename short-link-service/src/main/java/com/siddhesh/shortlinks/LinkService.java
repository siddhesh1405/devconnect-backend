package com.siddhesh.shortlinks;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

@Service
public class LinkService {
    private final LinkRepository repository;

    public LinkService(LinkRepository repository) { this.repository = repository; }

    public String validate(JsonNode body) {
        if (body == null || !body.isObject()) {
            throw invalid("body", "must be a JSON object");
        }
        var errors = new java.util.LinkedHashMap<String, String>();
        body.properties().forEach(entry -> {
            if (!entry.getKey().equals("url")) errors.put(entry.getKey(), "is not allowed");
        });
        JsonNode node = body.get("url");
        String url = null;
        if (node == null || node.isNull()) errors.put("url", "is required");
        else if (!node.isString()) errors.put("url", "must be a string");
        else {
            url = node.asString();
            if (url.isBlank()) errors.put("url", "is required");
            else if (url.length() > 2048) errors.put("url", "must be at most 2048 characters");
            else {
                try {
                    URI uri = new URI(url);
                    if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                            || uri.getHost() == null || uri.getRawUserInfo() != null
                            || uri.getPort() > 65535) {
                        errors.put("url", "must be an absolute HTTP or HTTPS URL with a host and no credentials");
                    }
                } catch (URISyntaxException ex) {
                    errors.put("url", "must be a valid HTTP or HTTPS URL");
                }
            }
        }
        if (!errors.isEmpty()) throw new ApiException(HttpStatus.BAD_REQUEST, "validation_failed", errors);
        return url;
    }

    public Link create(String url) {
        // Preserve the exact validated URL: paths, query strings and fragments can be significant.
        for (int attempt = 0; attempt < 5; attempt++) {
            var existing = repository.findByUrl(url);
            if (existing.isPresent()) return existing.get();
            String code = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            if (repository.insert(code, url)) return new Link(code, url, 0);
            // A concurrent URL insert or rare code collision occurred; read/retry safely.
        }
        return repository.findByUrl(url).orElseThrow(() ->
                new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "please_retry", Map.of()));
    }

    public Link statistics(String code) {
        return repository.findByCode(code).orElseThrow(this::missing);
    }

    public String follow(String code) {
        return repository.incrementAndGetUrl(code).orElseThrow(this::missing);
    }

    private ApiException missing() {
        return new ApiException(HttpStatus.NOT_FOUND, "not_found", Map.of("code", "does not exist"));
    }

    private ApiException invalid(String field, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "validation_failed", Map.of(field, message));
    }
}

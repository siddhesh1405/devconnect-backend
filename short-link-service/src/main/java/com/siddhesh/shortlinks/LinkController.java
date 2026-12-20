package com.siddhesh.shortlinks;

import java.net.URI;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
public class LinkController {
    private final LinkService service;

    public LinkController(LinkService service) { this.service = service; }

    @PostMapping("/api/v1/links")
    public ResponseEntity<Map<String, String>> create(@RequestBody JsonNode body) {
        Link link = service.create(service.validate(body));
        // Stable body for retries; counts are deliberately exposed only by the stats endpoint.
        return ResponseEntity.created(URI.create("/api/v1/links/" + link.code() + "/stats"))
                .cacheControl(CacheControl.noStore())
                .body(Map.of("code", link.code(), "url", link.url(), "shortPath", "/r/" + link.code(),
                        "statsPath", "/api/v1/links/" + link.code() + "/stats"));
    }

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> follow(@PathVariable String code) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(service.follow(code)))
                .cacheControl(CacheControl.noStore()).build();
    }

    @RequestMapping(value = "/r/{code}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> inspectRedirect(@PathVariable String code) {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(service.statistics(code).url()))
                .cacheControl(CacheControl.noStore()).build();
    }

    @GetMapping("/api/v1/links/{code}/stats")
    public ResponseEntity<Link> statistics(@PathVariable String code) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.statistics(code));
    }

    @GetMapping({"/", "/health"})
    public Map<String, String> health() {
        return Map.of("service", "short-link-service", "status", "up");
    }
}

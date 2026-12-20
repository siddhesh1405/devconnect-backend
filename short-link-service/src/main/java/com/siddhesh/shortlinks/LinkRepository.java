package com.siddhesh.shortlinks;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LinkRepository {
    private final JdbcTemplate jdbc;

    public LinkRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Optional<Link> findByUrl(String url) {
        return jdbc.query("SELECT code, url, visits FROM links WHERE url = ?",
                (rs, row) -> new Link(rs.getString("code"), rs.getString("url"), rs.getLong("visits")), url)
                .stream().findFirst();
    }

    public Optional<Link> findByCode(String code) {
        return jdbc.query("SELECT code, url, visits FROM links WHERE code = ?",
                (rs, row) -> new Link(rs.getString("code"), rs.getString("url"), rs.getLong("visits")), code)
                .stream().findFirst();
    }

    public boolean insert(String code, String url) {
        // Both unique constraints are checked by PostgreSQL, including overlapping requests.
        return jdbc.update("INSERT INTO links(code, url) VALUES (?, ?) ON CONFLICT DO NOTHING", code, url) == 1;
    }

    public Optional<String> incrementAndGetUrl(String code) {
        // A single statement avoids a read-modify-write race and does not count unknown codes.
        return jdbc.query("UPDATE links SET visits = visits + 1 WHERE code = ? RETURNING url",
                (rs, row) -> rs.getString("url"), code).stream().findFirst();
    }
}

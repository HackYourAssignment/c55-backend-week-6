package net.hackyourfuture.backend.week6.postify.tracks;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class TrackRepository {

    private final JdbcClient jdbc;

    public TrackRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<TrackInfo> findById(int trackId) {
        return jdbc.sql("""
                SELECT t.track_id, t.track_title, ar.artist_name
                FROM tracks t
                JOIN albums al ON t.album_id = al.album_id
                JOIN artists ar ON al.artist_id = ar.artist_id
                WHERE t.track_id = :id
                """)
                .param("id", trackId)
                .query((rs, rowNum) -> new TrackInfo(
                        rs.getInt("track_id"),
                        rs.getString("track_title"),
                        rs.getString("artist_name")))
                .optional();
    }
}

package net.hackyourfuture.backend.week6.postify.users;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserStatsRepository {

    private final JdbcClient jdbc;

    public UserStatsRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<UserStats> findStatsByUserId(int userId) {
        // Query 1: confirm the user exists and grab profile fields.
        var profile = jdbc.sql("""
                SELECT user_id, user_name, user_country
                FROM users
                WHERE user_id = :id
                """)
                .param("id", userId)
                .query((rs, rowNum) -> new UserProfile(
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getString("user_country")))
                .optional();

        if (profile.isEmpty()) {
            return Optional.empty();
        }

        // Query 2: aggregate listening stats across streams -> tracks -> albums -> artists.
        // favoriteGenre is computed via a correlated scalar subquery with GROUP BY + LIMIT 1.
        UserProfile p = profile.get();
        UserStats stats = jdbc.sql("""
                SELECT
                    COUNT(*)                                                       AS total_streams,
                    COUNT(DISTINCT t.track_id)                                     AS unique_tracks,
                    COUNT(DISTINCT al.artist_id)                                   AS unique_artists,
                    COALESCE(SUM(t.track_duration_s), 0)                           AS total_seconds,
                    (
                        SELECT t2.genre
                        FROM streams s2
                        JOIN tracks t2 ON s2.track_id = t2.track_id
                        WHERE s2.user_id = :id AND t2.genre IS NOT NULL
                        GROUP BY t2.genre
                        ORDER BY COUNT(*) DESC
                        LIMIT 1
                    )                                                              AS favorite_genre
                FROM streams s
                JOIN tracks t  ON s.track_id = t.track_id
                JOIN albums al ON t.album_id = al.album_id
                WHERE s.user_id = :id
                """)
                .param("id", userId)
                .query((rs, rowNum) -> new UserStats(
                        p.userId(),
                        p.userName(),
                        p.userCountry(),
                        rs.getLong("total_streams"),
                        rs.getLong("unique_tracks"),
                        rs.getLong("unique_artists"),
                        rs.getString("favorite_genre"),
                        rs.getLong("total_seconds")))
                .single();

        return Optional.of(stats);
    }

    private record UserProfile(int userId, String userName, String userCountry) {}
}

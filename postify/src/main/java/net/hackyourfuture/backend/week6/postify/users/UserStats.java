package net.hackyourfuture.backend.week6.postify.users;

public record UserStats(
        int userId,
        String userName,
        String userCountry,
        long totalStreams,
        long uniqueTracksStreamed,
        long uniqueArtistsStreamed,
        String favoriteGenre,
        long totalListeningTimeSeconds
) {}

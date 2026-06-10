package net.hackyourfuture.backend.week6.postify.tracks;

public record TrackLyrics(
        int trackId,
        String trackTitle,
        String artistName,
        String lyrics
) {}

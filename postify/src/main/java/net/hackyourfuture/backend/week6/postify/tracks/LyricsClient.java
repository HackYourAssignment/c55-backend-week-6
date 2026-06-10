package net.hackyourfuture.backend.week6.postify.tracks;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class LyricsClient {

    private final RestClient restClient;

    public LyricsClient(@Value("${postify.lyrics-api.base-url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public Optional<String> fetchLyrics(String artistName, String trackTitle) {
        return restClient.get()
                .uri("/v1/{artist}/{title}", artistName, trackTitle)
                .exchange((request, response) -> {
                    if (response.getStatusCode().value() == 404) {
                        return Optional.<String>empty();
                    }
                    if (response.getStatusCode().isError()) {
                        throw new LyricsApiException(
                                "Lyrics API returned " + response.getStatusCode());
                    }
                    LyricsResponse body = response.bodyTo(LyricsResponse.class);
                    if (body == null || body.lyrics() == null || body.lyrics().isBlank()) {
                        return Optional.<String>empty();
                    }
                    return Optional.of(body.lyrics());
                });
    }

    private record LyricsResponse(String lyrics) {}

    public static class LyricsApiException extends RuntimeException {
        public LyricsApiException(String message) {
            super(message);
        }
    }
}

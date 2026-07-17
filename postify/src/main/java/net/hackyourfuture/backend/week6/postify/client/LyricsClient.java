package net.hackyourfuture.backend.week6.postify.client;

import net.hackyourfuture.backend.week6.postify.dto.response.lyric.LyricApiResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Service
public class LyricsClient {
    private final RestClient lyricsRestClient;

    public LyricsClient(@Qualifier("lyricsRestClient") RestClient lyricsRestClient){
        this.lyricsRestClient = lyricsRestClient;
    }

    public Optional<LyricApiResponse> getLyrics(String artistName, String trackTitle){
        try {
            LyricApiResponse response = lyricsRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/{artist}/{title}")
                            .build(artistName, trackTitle))
                    .retrieve()
                    .body(LyricApiResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "Lyrics API returned 200 OK with empty body for artist=%s, title=%s"
                                .formatted(artistName, trackTitle));
            }

            return Optional.of(response);
        } catch(HttpClientErrorException.NotFound ex){
            return Optional.empty();
        }

    }
}

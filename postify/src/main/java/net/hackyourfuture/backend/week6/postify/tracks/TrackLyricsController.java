package net.hackyourfuture.backend.week6.postify.tracks;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TrackLyricsController {

    private final TrackRepository trackRepository;
    private final LyricsClient lyricsClient;

    public TrackLyricsController(TrackRepository trackRepository, LyricsClient lyricsClient) {
        this.trackRepository = trackRepository;
        this.lyricsClient = lyricsClient;
    }

    @GetMapping("/tracks/{id}/lyrics")
    public TrackLyrics getTrackLyrics(@PathVariable int id) {
        TrackInfo track = trackRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Track " + id + " does not exist"));

        String lyrics = lyricsClient.fetchLyrics(track.artistName(), track.trackTitle())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No lyrics available for '" + track.trackTitle()
                                + "' by " + track.artistName()));

        return new TrackLyrics(track.trackId(), track.trackTitle(), track.artistName(), lyrics);
    }
}

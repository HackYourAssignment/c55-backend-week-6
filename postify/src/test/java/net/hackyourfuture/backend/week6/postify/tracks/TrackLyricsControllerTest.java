package net.hackyourfuture.backend.week6.postify.tracks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrackLyricsController.class)
class TrackLyricsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TrackRepository trackRepository;

    @MockitoBean
    private LyricsClient lyricsClient;

    @Test
    void returnsLyricsForExistingTrack() throws Exception {
        TrackInfo track = new TrackInfo(41, "LUNCH", "Billie Eilish");
        when(trackRepository.findById(41)).thenReturn(Optional.of(track));
        when(lyricsClient.fetchLyrics("Billie Eilish", "LUNCH"))
                .thenReturn(Optional.of("I could eat that girl for lunch..."));

        mockMvc.perform(get("/tracks/{id}/lyrics", 41))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackId").value(41))
                .andExpect(jsonPath("$.trackTitle").value("LUNCH"))
                .andExpect(jsonPath("$.artistName").value("Billie Eilish"))
                .andExpect(jsonPath("$.lyrics").value("I could eat that girl for lunch..."));
    }

    @Test
    void returns404WhenTrackDoesNotExist() throws Exception {
        when(trackRepository.findById(9999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/tracks/{id}/lyrics", 9999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Track 9999 does not exist"));
    }

    @Test
    void returns404WhenLyricsApiHasNoLyrics() throws Exception {
        TrackInfo track = new TrackInfo(7, "Some Dutch Song", "Een Artiest");
        when(trackRepository.findById(7)).thenReturn(Optional.of(track));
        when(lyricsClient.fetchLyrics("Een Artiest", "Some Dutch Song"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/tracks/{id}/lyrics", 7))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("No lyrics available for 'Some Dutch Song' by Een Artiest"));
    }
}

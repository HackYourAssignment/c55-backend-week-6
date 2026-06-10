package net.hackyourfuture.backend.week6.postify.users;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserStatsController.class)
class UserStatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserStatsRepository repository;

    @Test
    void returnsUserStatsForExistingUser() throws Exception {
        UserStats stats = new UserStats(
                1,
                "lena_v",
                "NL",
                65,
                34,
                8,
                "Nederpop",
                14021
        );
        when(repository.findStatsByUserId(1)).thenReturn(Optional.of(stats));

        mockMvc.perform(get("/users/{id}/stats", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.userName").value("lena_v"))
                .andExpect(jsonPath("$.totalStreams").value(65))
                .andExpect(jsonPath("$.favoriteGenre").value("Nederpop"))
                .andExpect(jsonPath("$.totalListeningTimeSeconds").value(14021));
    }

    @Test
    void returns404WhenUserDoesNotExist() throws Exception {
        when(repository.findStatsByUserId(9999)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/{id}/stats", 9999))
                .andExpect(status().isNotFound());
    }
}

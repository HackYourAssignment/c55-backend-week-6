package net.hackyourfuture.backend.week6.postify.users;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class UserStatsController {

    private final UserStatsRepository repository;

    public UserStatsController(UserStatsRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/users/{id}/stats")
    public UserStats getUserStats(@PathVariable int id) {
        return repository.findStatsByUserId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}

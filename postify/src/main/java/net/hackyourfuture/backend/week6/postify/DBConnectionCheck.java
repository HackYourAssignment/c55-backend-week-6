package net.hackyourfuture.backend.week6.postify;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DBConnectionCheck {

    private static final Logger log = LoggerFactory.getLogger(DBConnectionCheck.class);

    private final JdbcTemplate jdbcTemplate;

    public DBConnectionCheck(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void checkConnection(){
        String result = this.jdbcTemplate.queryForObject("SELECT 'connected'", String.class);
        log.info("Database status: {}", result);
    }
}

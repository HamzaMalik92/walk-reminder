package com.hamza.walk;

import com.hamza.walk.config.WalkConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "walklog.time=12:00,16:00,17:30")
class WalkConfigBindingTest {

    @Autowired
    WalkConfig walkConfig;

    @Test
    void bindsTimesAsLocalTime() {
        assertEquals(
            List.of(LocalTime.of(12, 0), LocalTime.of(16, 0), LocalTime.of(17, 30)),
            walkConfig.getTime());
    }
}

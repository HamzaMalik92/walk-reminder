package com.hamza.walk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "walklog")
@Data
public class WalkConfig {

    /** Every time we notify at — both the heads-up times and the walk times. */
    private List<LocalTime> time;

    /** How far ahead a heads-up sits before its walk, e.g. 12:25 is the heads-up for 12:30. */
    private Duration leadTime = Duration.ofMinutes(5);
}

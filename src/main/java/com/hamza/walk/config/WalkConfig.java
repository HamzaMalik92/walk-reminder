package com.hamza.walk.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.LocalTime;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "walklog")
@Data
public class WalkConfig {

    /** The times to notify at. */
    private List<LocalTime> time;
}

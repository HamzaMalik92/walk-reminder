package com.hamza.walk.temp;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvFileStore {

    private final Path dataFile;
    private final Path backupFile;

    public CsvFileStore(@Value("${walklog.file-path:db/walklog.log}") String path) {
        this.dataFile = Paths.get(path);
        this.backupFile = Paths.get(path + ".bak");
    }

    // Always call this before any write to the data file
    public void backup() throws IOException {
        if (Files.exists(dataFile)) {
            Files.copy(dataFile, backupFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // Raw read — returns CSV rows as-is, including header
    public List<String> read() throws IOException {
        if (!Files.exists(dataFile)) {
            return new ArrayList<>();
        }
        return Files.readAllLines(dataFile, StandardCharsets.UTF_8);
    }

    // Full overwrite — backs up first, then replaces the whole file
    public synchronized void save(List<String> lines) throws IOException {
        backup();
        Files.write(dataFile, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
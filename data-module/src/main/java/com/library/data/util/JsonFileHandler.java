package com.library.data.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic JSON file handler for reading and writing entity lists.
 *
 * @param <T> the entity type
 */
public class JsonFileHandler<T> {

    private static final Logger log = LoggerFactory.getLogger(JsonFileHandler.class);

    private final ObjectMapper mapper;
    private final File file;
    private final TypeReference<List<T>> typeRef;

    public JsonFileHandler(String filePath, TypeReference<List<T>> typeRef) {
        this.file = new File(filePath);
        this.typeRef = typeRef;
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (!file.exists()) {
                File parent = file.getParentFile();
                if (parent != null) {
                    parent.mkdirs();
                }
                mapper.writeValue(file, new ArrayList<>());
                log.info("Created data file: {}", file.getAbsolutePath());
            }
        } catch (IOException e) {
            log.error("Failed to initialize data file: {}", file.getAbsolutePath(), e);
        }
    }

    public List<T> readAll() {
        try {
            return mapper.readValue(file, typeRef);
        } catch (IOException e) {
            log.error("Failed to read data from: {}", file.getAbsolutePath(), e);
            return new ArrayList<>();
        }
    }

    public void writeAll(List<T> entities) {
        try {
            mapper.writeValue(file, entities);
        } catch (IOException e) {
            log.error("Failed to write data to: {}", file.getAbsolutePath(), e);
        }
    }
}

package com.talentbridge.recruitment.service.impl;

import com.talentbridge.recruitment.service.CvStorage;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LocalCvStorage implements CvStorage {

    private final Path root;

    public LocalCvStorage(@Value("${app.storage.cv-dir}") String directory) throws IOException {
        this.root = Files.createDirectories(Path.of(directory).toAbsolutePath().normalize());
    }

    @Override
    public String store(MultipartFile file, String extension) {
        String name = UUID.randomUUID() + "." + extension; // jamais le nom envoyé par le client
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, root.resolve(name));
            return name;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Resource load(String storedName) {
        Resource resource = new FileSystemResource(root.resolve(storedName));
        if (!resource.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Fichier introuvable");
        return resource;
    }

    @Override
    public void delete(String storedName) {
        try {
            Files.deleteIfExists(root.resolve(storedName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
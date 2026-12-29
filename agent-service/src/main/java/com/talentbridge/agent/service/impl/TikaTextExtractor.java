package com.talentbridge.agent.service.impl;

import com.talentbridge.agent.service.TextExtractor;
import java.io.*;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class TikaTextExtractor implements TextExtractor {

    @Override
    public String extract(byte[] document) {
        Tika tika = new Tika();
        tika.setMaxStringLength(50_000);
        try (InputStream in = new ByteArrayInputStream(document)) {
            String text = tika.parseToString(in).strip();
            if (text.isBlank()) throw unreadable(); // PDF scanné (image)
            return text.replace("\u0000", "");
        } catch (IOException | TikaException e) {
            throw unreadable();
        }
    }

    private ResponseStatusException unreadable() {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "CV illisible ou sans texte");
    }
}
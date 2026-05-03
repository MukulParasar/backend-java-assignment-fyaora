package com.assignment.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * Service layer for the Text Replacement logic (Task 1).
 *
 * <p>Applies the following transformation rules:
 * <ul>
 *   <li>length &lt; 2 → returns 400 Bad Request</li>
 *   <li>length = 2  → returns 200 OK with empty body</li>
 *   <li>length &gt; 2 → replaces first char with '*' and last char with '$'</li>
 * </ul>
 */
@Service
public class TextReplaceService {

    /**
     * Processes the input text and returns the appropriate HTTP response.
     *
     * @param text the raw input string
     * @return a {@link ResponseEntity} containing the transformed text or empty body
     */
    public ResponseEntity<String> replace(String text) {
        int length = text.length();

        // Rule 1: length < 2 → 400 Bad Request
        if (length < 2) {
            return ResponseEntity.badRequest().build();
        }

        // Rule 2: length = 2 → 200 OK with empty body
        if (length == 2) {
            return ResponseEntity.ok("");
        }

        // Rule 3: length > 2 → replace first char with '*' and last char with '$'
        String transformed = "*" + text.substring(1, length - 1) + "$";
        return ResponseEntity.ok(transformed);
    }
}

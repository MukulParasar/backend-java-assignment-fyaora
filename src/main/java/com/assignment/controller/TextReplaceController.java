package com.assignment.controller;

import com.assignment.service.TextReplaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the Text Replacement API (Task 1).
 *
 * <p>Exposes GET /replace endpoint that accepts a text query parameter
 * and returns a transformed string based on length rules:
 * <ul>
 *   <li>length &lt; 2  → 400 Bad Request</li>
 *   <li>length = 2   → 200 OK with empty body</li>
 *   <li>length &gt; 2  → replaces first char with '*' and last char with '$'</li>
 * </ul>
 */
@RestController
public class TextReplaceController {

    private final TextReplaceService textReplaceService;

    public TextReplaceController(TextReplaceService textReplaceService) {
        this.textReplaceService = textReplaceService;
    }

    /**
     * Replaces the first character of the given text with '*' and the last with '$'.
     *
     * @param text the input string supplied as a query parameter
     * @return 400 if text length &lt; 2; 200 with empty body if length = 2;
     *         200 with transformed string if length &gt; 2
     */
    @GetMapping("/replace")
    public ResponseEntity<String> replaceText(@RequestParam String text) {
        return textReplaceService.replace(text);
    }
}

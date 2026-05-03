package com.assignment.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link TextReplaceService}.
 *
 * <p>Covers:
 * <ul>
 *   <li>Edge cases: empty string, single character, two characters</li>
 *   <li>Normal words: letters only, mixed alphanumeric, with special characters</li>
 *   <li>Assignment specification examples</li>
 * </ul>
 */
class TextReplaceServiceTest {

    private TextReplaceService service;

    @BeforeEach
    void setUp() {
        service = new TextReplaceService();
    }

    // ─── Edge Cases: length < 2 → 400 Bad Request ────────────────────────────

    @Test
    @DisplayName("Empty string (length 0) → 400 Bad Request")
    void replace_emptyString_returns400() {
        ResponseEntity<String> response = service.replace("");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Single character (length 1) → 400 Bad Request")
    void replace_singleChar_returns400() {
        ResponseEntity<String> response = service.replace("a");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Single special character (length 1) → 400 Bad Request")
    void replace_singleSpecialChar_returns400() {
        ResponseEntity<String> response = service.replace("#");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ─── Edge Case: length = 2 → 200 OK with empty body ─────────────────────

    @Test
    @DisplayName("Two letters (length 2) → 200 OK with empty body")
    void replace_twoChars_returns200WithEmptyBody() {
        ResponseEntity<String> response = service.replace("ab");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    @DisplayName("Two digits (length 2) → 200 OK with empty body")
    void replace_twoDigits_returns200WithEmptyBody() {
        ResponseEntity<String> response = service.replace("12");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    @Test
    @DisplayName("Two special characters (length 2) → 200 OK with empty body")
    void replace_twoSpecialChars_returns200WithEmptyBody() {
        ResponseEntity<String> response = service.replace("@!");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ─── Edge Case: length = 3 → boundary for replacement logic ─────────────

    @Test
    @DisplayName("Three letters (length 3) → only middle char preserved: *b$")
    void replace_threeChars_returnsCorrectReplacement() {
        ResponseEntity<String> response = service.replace("abc");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*b$");
    }

    // ─── Assignment Specification Examples ───────────────────────────────────

    @Test
    @DisplayName("'elephant' → '*lephan$'")
    void replace_elephant_returnsExpected() {
        ResponseEntity<String> response = service.replace("elephant");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*lephan$");
    }

    @Test
    @DisplayName("'home' → '*om$'")
    void replace_home_returnsExpected() {
        ResponseEntity<String> response = service.replace("home");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*om$");
    }

    @Test
    @DisplayName("'abc#20xyz' → '*bc#20xy$'")
    void replace_mixedAlphanumericSpecial_returnsExpected() {
        ResponseEntity<String> response = service.replace("abc#20xyz");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*bc#20xy$");
    }

    @Test
    @DisplayName("'TetingCodeAssignmentProject' → '*estingCodeAssignmentProjec$'")
    void replace_longWord_returnsExpected() {
        ResponseEntity<String> response = service.replace("TetingCodeAssignmentProject");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*estingCodeAssignmentProjec$");
    }

    @Test
    @DisplayName("'My Test Project' (with spaces) → '*y Test Projec$'")
    void replace_stringWithSpaces_returnsExpected() {
        ResponseEntity<String> response = service.replace("My Test Project");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*y Test Projec$");
    }

    // ─── Mixed Types ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("Numeric string '12345' → '*234$'")
    void replace_numericString_returnsExpected() {
        ResponseEntity<String> response = service.replace("12345");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*234$");
    }

    @Test
    @DisplayName("String with symbols '!@#$%' → '*@#$$'  (last char is '$')")
    void replace_symbolsString_returnsExpected() {
        ResponseEntity<String> response = service.replace("!@#$%");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("*@#$$");
    }

    @Test
    @DisplayName("String with trailing space '  hi  ' → first and last are spaces → '* i $' equivalent")
    void replace_stringWithLeadingTrailingSpaces_works() {
        ResponseEntity<String> response = service.replace("  hi  ");
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo("* hi $");
    }
}

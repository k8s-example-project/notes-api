package shgo.k8s.example.notes_api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for creating a new note.
 *
 * @param title optional title of the note
 * @param text  non-blank text content of the note
 */
public record CreateNoteRequest(String title, @NotBlank String text) {
}

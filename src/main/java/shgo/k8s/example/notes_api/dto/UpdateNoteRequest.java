package shgo.k8s.example.notes_api.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for updating an existing note.
 *
 * @param title optional new title of the note, {@code null} to keep unchanged
 * @param text  non-blank new text of the note
 */
public record UpdateNoteRequest(String title, @NotBlank String text) {
}

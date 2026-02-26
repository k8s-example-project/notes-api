package shgo.k8s.example.notes_api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateNoteRequest(String title, @NotBlank String text) {
}

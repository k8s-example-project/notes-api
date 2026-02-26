package shgo.k8s.example.notes_api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateNoteRequest(String title, @NotBlank String text) {
}

package shgo.k8s.example.notes_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import shgo.k8s.example.notes_api.dto.CreateNoteRequest;
import shgo.k8s.example.notes_api.dto.UpdateNoteRequest;
import shgo.k8s.example.notes_api.entity.Note;
import shgo.k8s.example.notes_api.exception.NoteNotFoundException;
import shgo.k8s.example.notes_api.security.User;
import shgo.k8s.example.notes_api.service.NoteService;

import java.util.Map;

/**
 * REST controller that exposes CRUD operations for notes owned by the authenticated user.
 */
@RestController
@RequestMapping("/api/v1/notes")
@Tag(name = "Notes", description = "Operations for managing user notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    @Operation(summary = "List notes", description = "Returns a paginated list of notes owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Notes retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Note.class))),
            @ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public PagedModel<Note> getNotes(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC)
            @Parameter(description = "Pagination and sorting information") Pageable pageable) {
        return new PagedModel<>(noteService.getNotesByOwnerId(currentUser.getId(), pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get note by id", description = "Returns a single note owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Note found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Note.class))),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "404", description = "Note not found")
    })
    public Note getNote(
            @PathVariable @Parameter(description = "Identifier of the note") String id,
            @AuthenticationPrincipal User currentUser) {
        return noteService.getNote(id, currentUser.getId());
    }

    @PostMapping
    @Operation(summary = "Create note", description = "Creates a new note owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Note created successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Note.class))),
            @ApiResponse(responseCode = "400", description = "Validation failed for the request body"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public ResponseEntity<Note> createNote(
            @Valid @RequestBody @Parameter(description = "Note data to create") CreateNoteRequest request,
            @AuthenticationPrincipal User currentUser) {
        Note note = new Note();
        note.setTitle(request.title());
        note.setText(request.text());
        note.setOwnerId(currentUser.getId());
        Note created = noteService.createNote(note);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update note", description = "Updates the title and/or text of an existing note owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Note updated successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Note.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated"),
            @ApiResponse(responseCode = "404", description = "Note not found")
    })
    public Note updateNote(
            @PathVariable @Parameter(description = "Identifier of the note to update") String id,
            @RequestBody @Parameter(description = "Fields to update") UpdateNoteRequest request,
            @AuthenticationPrincipal User currentUser) {
        return noteService.updateNote(id, currentUser.getId(), request.title(), request.text());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete note", description = "Deletes a note owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Note deleted successfully"),
            @ApiResponse(responseCode = "401", description = "User is not authenticated")
    })
    public void deleteNote(
            @PathVariable @Parameter(description = "Identifier of the note to delete") String id,
            @AuthenticationPrincipal User currentUser) {
        noteService.deleteNote(id, currentUser.getId());
    }

    /**
     * Handles {@link NoteNotFoundException} and converts it to a 404 HTTP response.
     *
     * @param ex thrown exception
     * @return error payload with a human readable message
     */
    @ExceptionHandler(NoteNotFoundException.class)
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Note not found",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class)))
    })
    public ResponseEntity<Map<String, String>> handleNoteNotFound(NoteNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}

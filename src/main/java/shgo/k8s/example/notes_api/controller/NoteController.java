package shgo.k8s.example.notes_api.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public Page<Note> getNotes(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return noteService.getNotesByOwnerId(currentUser.getId(), pageable);
    }

    @GetMapping("/{id}")
    public Note getNote(@PathVariable String id, @AuthenticationPrincipal User currentUser) {
        return noteService.getNote(id, currentUser.getId());
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@Valid @RequestBody CreateNoteRequest request, @AuthenticationPrincipal User currentUser) {
        Note note = new Note();
        note.setTitle(request.title());
        note.setText(request.text());
        note.setOwnerId(currentUser.getId());
        Note created = noteService.createNote(note);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public Note updateNote(@PathVariable String id, @RequestBody UpdateNoteRequest request, @AuthenticationPrincipal User currentUser) {
        return noteService.updateNote(id, currentUser.getId(), request.title(), request.text());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable String id, @AuthenticationPrincipal User currentUser) {
        noteService.deleteNote(id, currentUser.getId());
    }

    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoteNotFound(NoteNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}

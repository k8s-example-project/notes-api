package shgo.k8s.example.notes_api.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import shgo.k8s.example.notes_api.entity.Note;
import shgo.k8s.example.notes_api.exception.NoteNotFoundException;
import shgo.k8s.example.notes_api.repository.NoteRepository;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public Page<Note> getNotesByOwnerId(String ownerId, Pageable pageable) {
        return noteRepository.findByOwnerId(ownerId, pageable);
    }

    public Note getNote(String id, String ownerId) {
        return noteRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + id));
    }

    public Note createNote(Note note) {
        return noteRepository.save(note);
    }

    public Note updateNote(String id, String ownerId, String newTitle, String newText) {
        Note note = getNote(id, ownerId);
        if (newTitle != null) {
            note.setTitle(newTitle);
        }
        if (newText != null) {
            note.setText(newText);
        }
        return noteRepository.save(note);
    }

    public void deleteNote(String id, String ownerId) {
        noteRepository.deleteByIdAndOwnerId(id, ownerId);
    }
}

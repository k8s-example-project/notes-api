package shgo.k8s.example.notes_api.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import shgo.k8s.example.notes_api.entity.Note;
import shgo.k8s.example.notes_api.exception.NoteNotFoundException;
import shgo.k8s.example.notes_api.repository.NoteRepository;

/**
 * Application service that encapsulates business logic for working with notes.
 */
@Slf4j
@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    /**
     * Retrieves a page of notes for the given owner.
     *
     * @param ownerId  identifier of the owner
     * @param pageable pagination and sorting information
     * @return page of notes belonging to the owner
     */
    public Page<Note> getNotesByOwnerId(String ownerId, Pageable pageable) {
        log.info("Getting notes for user with id: {}", ownerId);
        return noteRepository.findByOwnerId(ownerId, pageable);
    }

    /**
     * Retrieves a note by its id and owner id.
     *
     * @param id      identifier of the note
     * @param ownerId identifier of the owner
     * @return found note
     * @throws NoteNotFoundException if no note is found
     */
    public Note getNote(String id, String ownerId) {
        log.info("Getting note with id: {} and user id: {}", id, ownerId);
        return noteRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new NoteNotFoundException("Note not found with id: " + id));
    }

    /**
     * Persists a new note.
     *
     * @param note note to create
     * @return created note
     */
    public Note createNote(Note note) {
        log.info("Creating note for user with id: {}", note.getOwnerId());
        return noteRepository.save(note);
    }

    /**
     * Updates the title and/or text of an existing note.
     *
     * @param id       identifier of the note to update
     * @param ownerId  identifier of the owner
     * @param newTitle new title, or {@code null} to keep the existing one
     * @param newText  new text, or {@code null} to keep the existing one
     * @return updated note
     * @throws NoteNotFoundException if the note does not exist
     */
    public Note updateNote(String id, String ownerId, String newTitle, String newText) {
        Note note = getNote(id, ownerId);
        if (newTitle != null) {
            note.setTitle(newTitle);
        }
        if (newText != null) {
            note.setText(newText);
        }
        log.info("Updating note with id: {} and user id: {}", id, ownerId);
        return noteRepository.save(note);
    }

    /**
     * Deletes a note by its id and owner id.
     *
     * @param id      identifier of the note to delete
     * @param ownerId identifier of the owner
     */
    public void deleteNote(String id, String ownerId) {
        log.info("Deleting note with id: {} and user id: {}", ownerId, id);
        noteRepository.deleteByIdAndOwnerId(id, ownerId);
    }
}

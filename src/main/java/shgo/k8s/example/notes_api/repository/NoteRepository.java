package shgo.k8s.example.notes_api.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import jakarta.transaction.Transactional;
import shgo.k8s.example.notes_api.entity.Note;

/**
 * Spring Data JPA repository for performing persistence operations on {@link Note} entities.
 */
public interface NoteRepository extends JpaRepository<Note, String> {

    /**
     * Finds notes belonging to the given owner.
     *
     * @param ownerId  identifier of the owner
     * @param pageable pagination and sorting information
     * @return page of notes for the owner
     */
    Page<Note> findByOwnerId(String ownerId, Pageable pageable);

    /**
     * Finds a note by its identifier and owner identifier.
     *
     * @param id      identifier of the note
     * @param ownerId identifier of the owner
     * @return optional containing the note if found
     */
    Optional<Note> findByIdAndOwnerId(String id, String ownerId);

    /**
     * Deletes a note by its identifier and owner identifier.
     *
     * @param id      identifier of the note to delete
     * @param ownerId identifier of the owner
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM Note n WHERE n.id = :id AND n.ownerId = :ownerId")
    void deleteByIdAndOwnerId(String id, String ownerId);
}

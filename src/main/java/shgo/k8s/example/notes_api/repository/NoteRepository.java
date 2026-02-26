package shgo.k8s.example.notes_api.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import shgo.k8s.example.notes_api.entity.Note;

public interface NoteRepository extends JpaRepository<Note, String> {

    Page<Note> findByOwnerId(String ownerId, Pageable pageable);

    Optional<Note> findByIdAndOwnerId(String id, String ownerId);

    void deleteByIdAndOwnerId(String id, String ownerId);
}

package shgo.k8s.example.notes_api.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notes")
/**
 * JPA entity that represents a single note owned by a user.
 */
public class Note {

    @Id
    @Column
    private String id;

    @Column
    private String title;

    @NotBlank
    @NotNull
    @Column
    private String text;

    @NotBlank
    @NotNull
    @Column
    private String ownerId;

    @NotNull
    @Column
    private Instant createdAt;

    @NotNull
    @Column
    private Instant updatedAt;

    @PrePersist
    /**
     * Initializes the note identifier and timestamps before the entity is first persisted.
     */
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    /**
     * Updates the {@code updatedAt} timestamp before the entity is updated.
     */
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

}

package nl.spotifyclone.backend.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "liked_tracks", uniqueConstraints = @UniqueConstraint(columnNames = {"library_id", "spotify_id"}))
public class LikedTrack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "library_id", nullable = false, updatable = false)
    private UUID libraryId;

    @Column(name = "spotify_id", length = 22, nullable = false, updatable = false)
    private String spotifyId;

    protected LikedTrack() {
    }

    public LikedTrack(UUID libraryId, String spotifyId) {
        this.libraryId = libraryId;
        this.spotifyId = spotifyId;
    }
}

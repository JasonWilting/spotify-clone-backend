package nl.spotifyclone.backend.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "user_liked_tracks", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "spotify_id"}))
public class LikedTrack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "spotify_id", length = 22, nullable = false, updatable = false)
    private String spotifyId;

    protected LikedTrack() {
    }

    public LikedTrack(Long userId, String spotifyId) {
        this.userId = userId;
        this.spotifyId = spotifyId;
    }
}

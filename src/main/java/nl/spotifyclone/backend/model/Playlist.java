package nl.spotifyclone.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "playlists")
public class Playlist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Nullable for existing playlists created before account ownership was introduced.
    // The creation use case always supplies an owner; legacy rows are never listed.
    @Column(name = "user_id")
    private Long userId;

    protected Playlist() {
    }

    public Playlist(String name) {
        this.name = name;
    }

    public Playlist(Long userId, String name) {
        this.userId = userId;
        this.name = name;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

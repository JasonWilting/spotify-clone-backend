package nl.spotifyclone.backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "playlist_tracks", uniqueConstraints = @UniqueConstraint(columnNames = {"playlist_id", "spotify_id"}))
public class PlaylistTrack {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "playlist_id", nullable = false)
    private Long playlistId;
    @Column(name = "spotify_id", nullable = false, length = 22)
    private String spotifyId;

    protected PlaylistTrack() {}
    public PlaylistTrack(Long playlistId, String spotifyId) {
        this.playlistId = playlistId;
        this.spotifyId = spotifyId;
    }
    public String getSpotifyId() { return spotifyId; }
}

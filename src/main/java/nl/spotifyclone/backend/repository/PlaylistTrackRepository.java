package nl.spotifyclone.backend.repository;

import java.util.List;
import nl.spotifyclone.backend.model.PlaylistTrack;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistTrackRepository extends JpaRepository<PlaylistTrack, Long> {
    void deleteByPlaylistIdAndSpotifyId(Long playlistId, String spotifyId);
    boolean existsByPlaylistIdAndSpotifyId(Long playlistId, String spotifyId);
    List<PlaylistTrack> findByPlaylistIdOrderByIdAsc(Long playlistId);
}

package nl.spotifyclone.backend.usecase;

import java.util.List;
import nl.spotifyclone.backend.model.PlaylistTrack;
import nl.spotifyclone.backend.repository.PlaylistRepository;
import nl.spotifyclone.backend.repository.PlaylistTrackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlaylistTracksUseCase {
    private final PlaylistRepository playlists;
    private final PlaylistTrackRepository tracks;

    public PlaylistTracksUseCase(PlaylistRepository playlists, PlaylistTrackRepository tracks) {
        this.playlists = playlists;
        this.tracks = tracks;
    }

    @Transactional
    public void add(Long userId, Long playlistId, String spotifyId) {
        if (spotifyId == null || !spotifyId.matches("[a-zA-Z0-9]{22}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ongeldig Spotify-nummer.");
        }
        // Serialize additions to the same playlist, including repeated concurrent requests.
        playlists.lockOwnedPlaylist(playlistId, userId).orElseThrow(this::notFound);
        if (!tracks.existsByPlaylistIdAndSpotifyId(playlistId, spotifyId)) {
            tracks.saveAndFlush(new PlaylistTrack(playlistId, spotifyId));
        }
    }

    @Transactional(readOnly = true)
    public List<Long> memberships(Long userId, String spotifyId) {
        return playlists.findByUserIdOrderByIdDesc(userId).stream()
                .filter(p -> tracks.existsByPlaylistIdAndSpotifyId(p.getId(), spotifyId))
                .map(nl.spotifyclone.backend.model.Playlist::getId).toList();
    }

    @Transactional
    public void remove(Long userId, Long playlistId, String spotifyId) {
        if (spotifyId == null || !spotifyId.matches("[a-zA-Z0-9]{22}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ongeldig Spotify-nummer.");
        }
        playlists.lockOwnedPlaylist(playlistId, userId).orElseThrow(this::notFound);
        tracks.deleteByPlaylistIdAndSpotifyId(playlistId, spotifyId);
    }

    @Transactional(readOnly = true)
    public List<String> list(Long userId, Long playlistId) {
        if (!playlists.existsByIdAndUserId(playlistId, userId)) throw notFound();
        return tracks.findByPlaylistIdOrderByIdAsc(playlistId).stream().map(PlaylistTrack::getSpotifyId).toList();
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist niet gevonden.");
    }
}

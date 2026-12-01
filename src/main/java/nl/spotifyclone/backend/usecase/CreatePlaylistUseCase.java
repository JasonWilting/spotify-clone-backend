package nl.spotifyclone.backend.usecase;

import nl.spotifyclone.backend.model.Playlist;
import nl.spotifyclone.backend.repository.PlaylistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CreatePlaylistUseCase {
    private final PlaylistRepository playlists;

    public CreatePlaylistUseCase(PlaylistRepository playlists) {
        this.playlists = playlists;
    }

    public Playlist execute(Long userId, String name) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Log in om playlists te maken.");
        }
        if (name == null || name.isBlank() || name.strip().length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Vul een playlistnaam van 1 tot 255 tekens in.");
        }
        return playlists.saveAndFlush(new Playlist(userId, name.strip()));
    }
}

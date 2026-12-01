package nl.spotifyclone.backend.usecase;

import java.util.List;
import nl.spotifyclone.backend.model.Playlist;
import nl.spotifyclone.backend.repository.PlaylistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ListPlaylistsUseCase {
    private final PlaylistRepository playlists;

    public ListPlaylistsUseCase(PlaylistRepository playlists) {
        this.playlists = playlists;
    }

    public List<Playlist> execute(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Log in om je playlists te bekijken.");
        }
        return playlists.findByUserIdOrderByIdDesc(userId);
    }
}

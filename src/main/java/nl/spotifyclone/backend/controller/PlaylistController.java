package nl.spotifyclone.backend.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import nl.spotifyclone.backend.model.Playlist;
import nl.spotifyclone.backend.repository.UserRepository;
import nl.spotifyclone.backend.usecase.CreatePlaylistUseCase;
import nl.spotifyclone.backend.usecase.ListPlaylistsUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/playlists")
@CrossOrigin(origins = "${app.frontend-origin}", allowCredentials = "true")
public class PlaylistController {
    private final CreatePlaylistUseCase create;
    private final ListPlaylistsUseCase list;
    private final UserRepository users;
    private final String frontendOrigin;

    public PlaylistController(CreatePlaylistUseCase create, ListPlaylistsUseCase list,
                              UserRepository users, @Value("${app.frontend-origin}") String frontendOrigin) {
        this.create = create;
        this.list = list;
        this.users = users;
        this.frontendOrigin = frontendOrigin;
    }

    @GetMapping
    public ResponseEntity<List<PlaylistResponse>> list(HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(list.execute(userId(request)).stream().map(PlaylistResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<PlaylistResponse> create(@RequestBody CreatePlaylistRequest input,
                                                  HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.equals(frontendOrigin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Deze website heeft geen toegang.");
        }
        Playlist playlist = create.execute(userId(request), input.name());
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
                .body(PlaylistResponse.from(playlist));
    }

    private Long userId(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long id) || !users.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Log in om je playlists te gebruiken.");
        }
        return id;
    }

    public record CreatePlaylistRequest(String name) {}
    public record PlaylistResponse(Long id, String name) {
        static PlaylistResponse from(Playlist playlist) {
            return new PlaylistResponse(playlist.getId(), playlist.getName());
        }
    }
}

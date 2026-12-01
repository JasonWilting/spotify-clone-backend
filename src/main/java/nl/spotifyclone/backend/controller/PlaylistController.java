package nl.spotifyclone.backend.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import nl.spotifyclone.backend.model.Playlist;
import nl.spotifyclone.backend.repository.UserRepository;
import nl.spotifyclone.backend.usecase.CreatePlaylistUseCase;
import nl.spotifyclone.backend.usecase.ListPlaylistsUseCase;
import nl.spotifyclone.backend.usecase.PlaylistTracksUseCase;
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
    private final PlaylistTracksUseCase tracks;

    public PlaylistController(CreatePlaylistUseCase create, ListPlaylistsUseCase list,
                              UserRepository users, @Value("${app.frontend-origin}") String frontendOrigin,
                              PlaylistTracksUseCase tracks) {
        this.tracks = tracks;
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

    @GetMapping("/{playlistId}/tracks")
    public ResponseEntity<List<String>> tracks(@PathVariable Long playlistId, HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tracks.list(userId(request), playlistId));
    }

    @GetMapping("/tracks/{spotifyId}/memberships")
    public ResponseEntity<List<Long>> memberships(@PathVariable String spotifyId, HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tracks.memberships(userId(request), spotifyId));
    }

    @DeleteMapping("/{playlistId}/tracks/{spotifyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTrack(@PathVariable Long playlistId, @PathVariable String spotifyId, HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.equals(frontendOrigin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Deze website heeft geen toegang.");
        }
        tracks.remove(userId(request), playlistId, spotifyId);
    }

    @PutMapping("/{playlistId}/tracks/{spotifyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addTrack(@PathVariable Long playlistId, @PathVariable String spotifyId, HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null && !origin.equals(frontendOrigin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Deze website heeft geen toegang.");
        }
        tracks.add(userId(request), playlistId, spotifyId);
    }

    public record CreatePlaylistRequest(String name) {}
    public record PlaylistResponse(Long id, String name) {
        static PlaylistResponse from(Playlist playlist) {
            return new PlaylistResponse(playlist.getId(), playlist.getName());
        }
    }
}

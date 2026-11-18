package nl.spotifyclone.backend.controller;

import java.util.List;

import nl.spotifyclone.backend.service.LikedTrackService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "${app.frontend-origin}", allowCredentials = "true")
@RequestMapping("/api/liked-tracks")
class LikedTrackController {
    private final LikedTrackService tracks;

    LikedTrackController(LikedTrackService tracks) {
        this.tracks = tracks;
    }

    private Long userId(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long id)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Log in om je gelikete nummers te gebruiken.");
        }
        return id;
    }

    @GetMapping
    ResponseEntity<List<String>> list(HttpServletRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tracks.findAll(userId(request)));
    }

    @PutMapping("/{spotifyId:[a-zA-Z0-9]{22}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void save(HttpServletRequest request, @PathVariable String spotifyId) {
        tracks.save(userId(request), spotifyId);
    }

    @DeleteMapping("/{spotifyId:[a-zA-Z0-9]{22}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(HttpServletRequest request, @PathVariable String spotifyId) {
        tracks.remove(userId(request), spotifyId);
    }
}

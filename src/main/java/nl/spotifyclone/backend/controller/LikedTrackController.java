package nl.spotifyclone.backend.controller;

import java.util.List;
import java.util.UUID;

import nl.spotifyclone.backend.service.LikedTrackService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "${app.frontend-origin}")
@RequestMapping("/api/liked-tracks")
class LikedTrackController {
    private final LikedTrackService tracks;

    LikedTrackController(LikedTrackService tracks) {
        this.tracks = tracks;
    }

    @GetMapping
    ResponseEntity<List<String>> list(@RequestHeader("X-Library-Id") UUID libraryId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(tracks.findAll(libraryId));
    }

    @PutMapping("/{spotifyId:[a-zA-Z0-9]{22}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void save(@RequestHeader("X-Library-Id") UUID libraryId, @PathVariable String spotifyId) {
        tracks.save(libraryId, spotifyId);
    }

    @DeleteMapping("/{spotifyId:[a-zA-Z0-9]{22}}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@RequestHeader("X-Library-Id") UUID libraryId, @PathVariable String spotifyId) {
        tracks.remove(libraryId, spotifyId);
    }
}

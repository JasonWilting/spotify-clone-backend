package nl.spotifyclone.backend.controller;

import nl.spotifyclone.backend.service.TrackSearchService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@CrossOrigin(origins = "${app.frontend-origin}")
class SpotifyController {
    private final TrackSearchService trackSearch;

    SpotifyController(TrackSearchService trackSearch) {
        this.trackSearch = trackSearch;
    }

    @GetMapping(path = "/api/tracks/search", produces = MediaType.APPLICATION_JSON_VALUE)
    String searchTracks(@RequestParam("q") String query) {
        if (query.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vul een zoekterm in");
        }
        return trackSearch.searchTracks(query);
    }

    @GetMapping(path = "/api/tracks/{spotifyId:[a-zA-Z0-9]{22}}", produces = MediaType.APPLICATION_JSON_VALUE)
    String getTrack(@PathVariable String spotifyId) {
        return trackSearch.getTrack(spotifyId);
    }
}

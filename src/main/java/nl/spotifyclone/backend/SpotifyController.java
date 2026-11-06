package nl.spotifyclone.backend;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@CrossOrigin(origins = "${app.frontend-origin}")
class SpotifyController {
    private final SpotifyClient spotify;

    SpotifyController(SpotifyClient spotify) {
        this.spotify = spotify;
    }

    @GetMapping(path = "/api/tracks/search", produces = MediaType.APPLICATION_JSON_VALUE)
    String searchTracks(@RequestParam("q") String query) {
        if (query.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vul een zoekterm in");
        }
        return spotify.searchTracks(query.strip());
    }
}

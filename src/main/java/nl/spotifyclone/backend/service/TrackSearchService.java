package nl.spotifyclone.backend.service;

import nl.spotifyclone.backend.client.SpotifyClient;
import org.springframework.stereotype.Service;

@Service
public class TrackSearchService {
    private final SpotifyClient spotify;

    public TrackSearchService(SpotifyClient spotify) {
        this.spotify = spotify;
    }

    public String searchTracks(String query) {
        return spotify.searchTracks(query.strip());
    }

    public String getTrack(String spotifyId) {
        return spotify.getTrack(spotifyId);
    }
}

package nl.spotifyclone.backend.service;

import java.util.List;
import java.util.UUID;

import nl.spotifyclone.backend.model.LikedTrack;
import nl.spotifyclone.backend.repository.LikedTrackRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class LikedTrackService {
    private final LikedTrackRepository tracks;

    public LikedTrackService(LikedTrackRepository tracks) {
        this.tracks = tracks;
    }

    public List<String> findAll(UUID libraryId) {
        return tracks.findSpotifyIds(libraryId);
    }

    public void remove(UUID libraryId, String spotifyId) {
        tracks.removeFromLibrary(libraryId, spotifyId);
    }

    public void save(UUID libraryId, String spotifyId) {
        if (tracks.existsByLibraryIdAndSpotifyId(libraryId, spotifyId)) {
            return;
        }
        try {
            tracks.saveAndFlush(new LikedTrack(libraryId, spotifyId));
        } catch (DataIntegrityViolationException exception) {
            // A concurrent PUT may have saved the same track while this request was inserting it.
            if (!tracks.existsByLibraryIdAndSpotifyId(libraryId, spotifyId)) {
                throw exception;
            }
        }
    }
}

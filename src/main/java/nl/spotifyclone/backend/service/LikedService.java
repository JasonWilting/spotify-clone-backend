package nl.spotifyclone.backend.service;

import java.util.List;

import nl.spotifyclone.backend.model.Liked;
import nl.spotifyclone.backend.repository.LikedRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class LikedService {
    private final LikedRepository tracks;

    public LikedService(LikedRepository tracks) {
        this.tracks = tracks;
    }

    public List<String> findAll(Long userId) {
        return tracks.findSpotifyIds(userId);
    }

    public void remove(Long userId, String spotifyId) {
        tracks.removeFromLibrary(userId, spotifyId);
    }

    public void save(Long userId, String spotifyId) {
        if (tracks.existsByUserIdAndSpotifyId(userId, spotifyId)) {
            return;
        }
        try {
            tracks.saveAndFlush(new Liked(userId, spotifyId));
        } catch (DataIntegrityViolationException exception) {
            // A concurrent PUT may have saved the same track while this request was inserting it.
            if (!tracks.existsByUserIdAndSpotifyId(userId, spotifyId)) {
                throw exception;
            }
        }
    }
}

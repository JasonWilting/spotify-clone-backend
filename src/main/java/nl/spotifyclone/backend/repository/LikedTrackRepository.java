package nl.spotifyclone.backend.repository;

import java.util.List;

import nl.spotifyclone.backend.model.LikedTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface LikedTrackRepository extends JpaRepository<LikedTrack, Long> {
    boolean existsByUserIdAndSpotifyId(Long userId, String spotifyId);

    @Query("select track.spotifyId from LikedTrack track where track.userId = :userId order by track.id desc")
    List<String> findSpotifyIds(Long userId);

    @Modifying
    @Transactional
    @Query("delete from LikedTrack track where track.userId = :userId and track.spotifyId = :spotifyId")
    void removeFromLibrary(Long userId, String spotifyId);
}

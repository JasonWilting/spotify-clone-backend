package nl.spotifyclone.backend.repository;

import java.util.List;

import nl.spotifyclone.backend.model.Liked;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface LikedRepository extends JpaRepository<Liked, Long> {
    boolean existsByUserIdAndSpotifyId(Long userId, String spotifyId);

    @Query("select track.spotifyId from Liked track where track.userId = :userId order by track.id desc")
    List<String> findSpotifyIds(Long userId);

    @Modifying
    @Transactional
    @Query("delete from Liked track where track.userId = :userId and track.spotifyId = :spotifyId")
    void removeFromLibrary(Long userId, String spotifyId);
}

package nl.spotifyclone.backend.repository;

import java.util.List;
import java.util.UUID;

import nl.spotifyclone.backend.model.LikedTrack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface LikedTrackRepository extends JpaRepository<LikedTrack, Long> {
    boolean existsByLibraryIdAndSpotifyId(UUID libraryId, String spotifyId);

    @Query("select track.spotifyId from LikedTrack track where track.libraryId = :libraryId order by track.id desc")
    List<String> findSpotifyIds(UUID libraryId);

    @Modifying
    @Transactional
    @Query("delete from LikedTrack track where track.libraryId = :libraryId and track.spotifyId = :spotifyId")
    void removeFromLibrary(UUID libraryId, String spotifyId);
}

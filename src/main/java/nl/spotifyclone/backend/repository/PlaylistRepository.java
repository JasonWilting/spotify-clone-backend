package nl.spotifyclone.backend.repository;

import nl.spotifyclone.backend.model.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from Playlist p where p.id = :id and p.userId = :userId")
    java.util.Optional<Playlist> lockOwnedPlaylist(Long id, Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
    java.util.List<Playlist> findByUserIdOrderByIdDesc(Long userId);
}

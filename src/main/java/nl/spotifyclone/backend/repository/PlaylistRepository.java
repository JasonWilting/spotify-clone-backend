package nl.spotifyclone.backend.repository;

import nl.spotifyclone.backend.model.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
    java.util.List<Playlist> findByUserIdOrderByIdDesc(Long userId);
}

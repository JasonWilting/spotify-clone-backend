package nl.spotifyclone.backend.repository;

import java.util.Optional;
import nl.spotifyclone.backend.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
}

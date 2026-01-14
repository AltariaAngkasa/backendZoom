package zoom_backend.zoom.repository;

import zoom_backend.zoom.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Mencari user berdasarkan username (untuk Login)
    Optional<User> findByUsername(String username);
}
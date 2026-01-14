package zoom_backend.zoom.repository;

import zoom_backend.zoom.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Long> {
    // Mencari shift yang sedang aktif (untuk dipilih kasir saat login)
    Optional<Shift> findByIsActiveTrue();
}
package zoom_backend.zoom.repository;

import zoom_backend.zoom.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
    // Mencari meja berdasarkan lokasi (Billiard / Bar)
    // List<DiningTable> findByLocation(ProductLocation location);

    List<DiningTable> findByDeletedFalse();

    List<DiningTable> findByLocationAndDeletedFalse(ProductLocation location);
}
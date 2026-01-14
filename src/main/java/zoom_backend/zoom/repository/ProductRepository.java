package zoom_backend.zoom.repository;

import zoom_backend.zoom.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // Mencari produk berdasarkan lokasi (Billiard / Bar)
    //List<Product> findByLocation(ProductLocation location);
    List<Product> findByDeletedFalse();
    List<Product> findByLocationAndDeletedFalse(ProductLocation location);
    // List<Product> findByIsPaidTrueAndEndTimeBetween(LocalDateTime start, LocalDateTime end);
}
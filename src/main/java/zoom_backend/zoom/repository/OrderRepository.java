package zoom_backend.zoom.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zoom_backend.zoom.model.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByTableIdAndIsPaidFalse(Long tableId);
    List<Order> findByIsPaidTrueAndEndTimeBetween(LocalDateTime start, LocalDateTime end);
}
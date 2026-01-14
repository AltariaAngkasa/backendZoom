package zoom_backend.zoom.repository;
import zoom_backend.zoom.model.*;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    //List<OrderItem> findByOrderId(Long orderId);
    //List<OrderItem> findByOrderIdAndDeletedFalse(Long orderId);
    //List<OrderItem> findByDeletedFalse();
    // List<OrderItem> productMonthlyReport(LocalDateTime start, LocalDateTime end);
}
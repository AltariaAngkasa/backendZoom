package zoom_backend.zoom.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName; // Opsional
    

    // Relasi ke Meja
    @ManyToOne
    @JoinColumn(name = "table_id")
    private DiningTable table;

    // Relasi ke Shift (Agar tau omzet shift ini berapa)
    @ManyToOne
    @JoinColumn(name = "shift_id")
    private Shift shift;

    // Timer Logic
    private LocalDateTime startTime; // Waktu mulai sewa meja
    private LocalDateTime endTime;   // Waktu selesai sewa meja
    private boolean isTimeLimit;     // True = Paket Jam, False = Bebas (Open)
    private Integer durationMinutes; // Jika paket jam, berapa menit

    private Double totalPrice;
    private String paymentMethod; // CASH, DEBIT, QRIS
    private boolean isPaid = false; // False = Belum bayar (Open Bill)

    private String staffName; // Nama pelayan yang melayani order ini

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    // Getter Setter untuk items
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    private boolean isInternalOrder = false;
}
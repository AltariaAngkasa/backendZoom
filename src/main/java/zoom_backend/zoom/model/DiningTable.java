package zoom_backend.zoom.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "dining_tables")
public class DiningTable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // Contoh: "Meja Billiard 1", "Meja Bar 3"

    @Enumerated(EnumType.STRING)
    private ProductLocation location; // Meja ini milik Bar atau Billiard

    private String category; 
    
    private Double pricePerHour; // Harga sewa per jam khusus meja ini

    private boolean isOccupied = false; // Status sedang dipakai atau tidak
    private boolean deleted = false;
}
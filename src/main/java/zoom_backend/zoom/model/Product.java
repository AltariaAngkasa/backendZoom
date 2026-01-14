package zoom_backend.zoom.model;

import java.time.LocalDateTime;
import java.util.ArrayList; 
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double price;

    
    private Integer stock; // Bisa null jika kategori TABLE_RENTAL

    private String imagePath; // Lokasi file gambar
    private boolean deleted = false;


    @Enumerated(EnumType.STRING)
    private ProductCategory category; // FOOD, DRINK, TABLE_RENTAL

    @Enumerated(EnumType.STRING)
    private ProductLocation location; // BAR, BILLIARD

    private String description;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @OneToMany(mappedBy = "parentProduct", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonProperty("packet_items") // Supaya klop sama JSON Flutter
    private List<PacketItem> packetItems = new ArrayList<>();
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
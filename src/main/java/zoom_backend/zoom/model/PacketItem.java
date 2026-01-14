package zoom_backend.zoom.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "packet_items")
public class PacketItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Produk Paketnya (Misal: Paket Combo 1)
    @ManyToOne
    @JoinColumn(name = "parent_product_id", nullable = false)
    @JsonIgnore // Agar tidak looping JSON saat di-fetch
    private Product parentProduct;

    // Produk Isinya (Misal: Nasi Goreng)
    @ManyToOne
    @JoinColumn(name = "child_product_id", nullable = false)
    private Product childProduct;

    private Integer quantity;

    // --- Helper untuk menerima JSON dari Flutter (product_id) ---
    @Transient // Tidak disimpan di database, cuma buat baca JSON
    @JsonProperty("product_id")
    private Long tempChildProductId;
    
    // --- Helper untuk kirim JSON ke Flutter (product_name) ---
    @JsonProperty("product_name")
    public String getProductName() {
        return childProduct != null ? childProduct.getName() : null;
    }
    
    @JsonProperty("product_id") // Override getter biar outputnya ID
    public Long getChildProductId() {
        return childProduct != null ? childProduct.getId() : null;
    }
}
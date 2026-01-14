package zoom_backend.zoom.model;

import jakarta.persistence.*;
import lombok.Data;

@Data // Lombok otomatis buat Getter, Setter, toString
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Nanti kita encrypt

    private String fullName;

    @Enumerated(EnumType.STRING)
    private Role role;
    
    // Status apakah user aktif atau sudah resign/dihapus
    private boolean isActive = true; 
}
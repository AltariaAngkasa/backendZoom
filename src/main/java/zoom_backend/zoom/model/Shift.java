package zoom_backend.zoom.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "shifts")
public class Shift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

   @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    @Column(columnDefinition = "TIME") // Paksa tipe kolom di database
    private LocalTime startTime;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    @Column(columnDefinition = "TIME")
    private LocalTime endTime;

    // Realisasi Waktu (Saat kasir login/logout)
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;

    private Double startCash; // Saldo awal (Opsional)
    private Double endCash;   // Saldo akhir saat tutup shift
    
    @JsonProperty("active") 
    private boolean isActive = true;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User cashier; // Kasir yang mengambil shift ini
}
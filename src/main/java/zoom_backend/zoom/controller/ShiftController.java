package zoom_backend.zoom.controller;

import zoom_backend.zoom.model.*;
import zoom_backend.zoom.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/shifts")
@CrossOrigin(origins = "*")
public class ShiftController {

    @Autowired
    private ShiftRepository shiftRepository;

    // Ambil semua shift (History shift)
    @GetMapping
    public List<Shift> getAllShifts() {
        return shiftRepository.findAll();
    }

    // Manager membuat Shift Baru (Jadwal)
    @PostMapping("/create")
    public Shift createShift(@RequestBody Shift shift) {

        shift.setActive(true); 
        return shiftRepository.save(shift);
    }

    @GetMapping("/active")
    public List<Shift> getActiveShifts() {
        // Anda perlu buat method findByIsActiveTrue di Repository, atau filter manual stream
        // Cara simpel filter manual:
        return shiftRepository.findAll().stream()
                .filter(Shift::isActive)
                .toList();
    }

    @PostMapping("/save")
    public ResponseEntity<Shift> saveShift(@RequestBody Shift shift) {
        return ResponseEntity.ok(shiftRepository.save(shift));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        return shiftRepository.findById(id).map(shift -> {
            shift.setActive(!shift.isActive()); // Balik status
            return ResponseEntity.ok(shiftRepository.save(shift));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Autowired
    private UserRepository userRepository; // Tambahkan ini

    // API: Kasir Memilih Shift dan Input Saldo Awal
    @PostMapping("/join")
    public ResponseEntity<?> joinShift(@RequestBody Map<String, Object> payload) {
        Long shiftId = Long.valueOf(payload.get("shiftId").toString());
        Long userId = Long.valueOf(payload.get("userId").toString());
        Double startCash = Double.valueOf(payload.get("startCash").toString());

        Optional<Shift> shiftOpt = shiftRepository.findById(shiftId);
        Optional<User> userOpt = userRepository.findById(userId);

        if (shiftOpt.isPresent() && userOpt.isPresent()) {
            Shift shift = shiftOpt.get();
            User cashier = userOpt.get();
            
            shift.setCashier(cashier);
            shift.setActualStartTime(LocalDateTime.now());
            shift.setStartCash(startCash);
            
            // Simpan update
            shiftRepository.save(shift);
            return ResponseEntity.ok(shift);
        } else {
            return ResponseEntity.badRequest().body("Shift atau User tidak ditemukan");
        }
    }
}
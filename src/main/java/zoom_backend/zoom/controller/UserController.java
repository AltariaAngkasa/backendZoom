package zoom_backend.zoom.controller;

import zoom_backend.zoom.repository.*;
import zoom_backend.zoom.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*") // Penting: Agar Flutter bisa akses API ini
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // API Login Sederhana
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        return userRepository.findByUsername(username)
                .map(user -> {
                    if (user.getPassword().equals(password)) {
                        // Password cocok, return data user
                        return ResponseEntity.ok(user);
                    } else {
                        // Password salah
                        return ResponseEntity.status(401).body("Password Salah");
                    }
                })
                .orElse(ResponseEntity.status(404).body("User tidak ditemukan"));
    }

    // API Get All Users (Hanya Manager yang boleh lihat nanti)
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    // API Tambah User (Fitur Manager nambah kasir)
    @PostMapping("/add")
    public User addUser(@RequestBody User user) {
        // Default password jika tidak diisi (opsional logic)
        return userRepository.save(user);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username sudah dipakai!");
        }
        // Set default active
        user.setActive(true);
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }
    
    // API untuk mengambil semua user (Untuk list staff di manager)
    @GetMapping("/all")
    public List<User> getAllUsersList() {
        return userRepository.findAll();
    }

    // API Hapus User
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
    }

    
}
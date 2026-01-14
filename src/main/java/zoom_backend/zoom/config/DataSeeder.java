package zoom_backend.zoom.config;

import zoom_backend.zoom.repository.*;
import zoom_backend.zoom.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        // Cek apakah database user kosong
        if (userRepository.count() == 0) {
            System.out.println("--- DB Kosong: Membuat Akun Manager Default ---");

            User manager = new User();
            manager.setUsername("manager1");
            manager.setPassword("password123"); // Nanti kita enkripsi di tahap security
            manager.setFullName("Manager Utama");
            manager.setRole(Role.MANAGER);
            manager.setActive(true);

            userRepository.save(manager);

            System.out.println("--- Sukses: Akun 'manager1' password 'password123' telah dibuat ---");
        }
    }
}
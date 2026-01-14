// package zoom_backend.zoom.controller;

// import zoom_backend.zoom.model.*;
// import zoom_backend.zoom.repository.*;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;

// @RestController
// @RequestMapping("/api/tables")
// @CrossOrigin(origins = "*")
// public class DiningTableController {

//     @Autowired
//     private DiningTableRepository diningTableRepository;

//     @GetMapping
//     public List<DiningTable> getAllTables() {
//         return diningTableRepository.findAll();
//     }

//     @PostMapping("/save")
//     public DiningTable saveTable(@RequestBody DiningTable table) {
//         return diningTableRepository.save(table);
//     }
    
//     @DeleteMapping("/{id}")
//     public void deleteTable(@PathVariable Long id) {
//         diningTableRepository.deleteById(id);
//     }
// }
package zoom_backend.zoom.controller;

import zoom_backend.zoom.model.DiningTable;
import zoom_backend.zoom.model.ProductLocation;
import zoom_backend.zoom.repository.DiningTableRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@CrossOrigin(origins = "*")
public class DiningTableController {

    @Autowired
    private DiningTableRepository diningTableRepository;

    // Ambil semua meja AKTIF
    @GetMapping
    public List<DiningTable> getAllTables() {
        return diningTableRepository.findByDeletedFalse();
    }

    // Ambil meja berdasarkan lokasi (opsional tapi rapi)
    @GetMapping("/location/{location}")
    public List<DiningTable> getTablesByLocation(@PathVariable ProductLocation location) {
        return diningTableRepository.findByLocationAndDeletedFalse(location);
    }

    // Simpan / update meja
    @PostMapping("/save")
    public DiningTable saveTable(@RequestBody DiningTable table) {
        return diningTableRepository.save(table);
    }

    // SOFT DELETE meja
    @DeleteMapping("/{id}")
    public void deleteTable(@PathVariable Long id) {
        DiningTable table = diningTableRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Table not found"));

        table.setDeleted(true);
        diningTableRepository.save(table);
    }
}

// package zoom_backend.zoom.controller;

// import zoom_backend.zoom.repository.*;
// import zoom_backend.zoom.model.*;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;

// @RestController
// @RequestMapping("/api/products")
// @CrossOrigin(origins = "*")
// public class ProductController {

//     @Autowired
//     private ProductRepository productRepository;

//     @GetMapping
//     public List<Product> getAllProducts() {
//         return productRepository.findAll();
//     }

//     @GetMapping("/location/{location}")
//     public List<Product> getProductsByLocation(@PathVariable ProductLocation location) {
//         return productRepository.findByLocation(location);
//     }

//     @PostMapping("/save")
//     public Product saveProduct(@RequestBody Product product) {
//         return productRepository.save(product);
//     }

//     // Hapus Produk
//     @DeleteMapping("/{id}")
//     public void deleteProduct(@PathVariable Long id) {
//         productRepository.deleteById(id);
//     }
// }

package zoom_backend.zoom.controller;

import zoom_backend.zoom.repository.ProductRepository;
import zoom_backend.zoom.model.Product;
import zoom_backend.zoom.model.ProductLocation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import zoom_backend.zoom.repository.OrderItemRepository;
import zoom_backend.zoom.model.PacketItem; // Tambah import
import zoom_backend.zoom.model.ProductCategory;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // Ambil semua produk AKTIF (bukan deleted)
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findByDeletedFalse();
    }

    @GetMapping("/monthlystock")
    public List<Product> getAllProductsStock() {
        return productRepository.findByDeletedFalse();
    }



    // Ambil produk berdasarkan lokasi (hanya yang aktif)
    @GetMapping("/location/{location}")
    public List<Product> getProductsByLocation(@PathVariable ProductLocation location) {
        return productRepository.findByLocationAndDeletedFalse(location);
    }

    // Simpan / Update produk
    // @PostMapping("/save")
    // public Product saveProduct(@RequestBody Product product) {
    //     return productRepository.save(product);
    // }
    @PostMapping("/save")
    public ResponseEntity<?> saveProduct(@RequestBody Product product) {
        try {
            // Jika kategori PAKET, kita harus set relasinya manual
            if (product.getCategory() == ProductCategory.PAKET && product.getPacketItems() != null) {
                for (PacketItem item : product.getPacketItems()) {
                    // 1. Set Parent ke produk ini sendiri
                    item.setParentProduct(product);
                    
                    // 2. Cari Child Product berdasarkan ID yang dikirim Flutter
                    if (item.getTempChildProductId() != null) {
                        Product child = productRepository.findById(item.getTempChildProductId())
                                .orElseThrow(() -> new RuntimeException("Produk komponen ID " + item.getTempChildProductId() + " tidak ditemukan"));
                        item.setChildProduct(child);
                    }
                }
            }
            
            Product savedProduct = productRepository.save(product);
            return ResponseEntity.ok(savedProduct);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error saving product: " + e.getMessage());
        }
    }
    // SOFT DELETE produk (TIDAK hapus fisik)
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setDeleted(true);
        productRepository.save(product);
    }

    // @PutMapping("/{id}")
    // public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
    //     return productRepository.findById(id).map(existingProduct -> {
    //         // Update semua field
    //         existingProduct.setName(productDetails.getName());
    //         existingProduct.setPrice(productDetails.getPrice());
    //         existingProduct.setStock(productDetails.getStock());
    //         existingProduct.setLocation(productDetails.getLocation());
    //         existingProduct.setCategory(productDetails.getCategory());
    //         existingProduct.setDescription(productDetails.getDescription());
    //         existingProduct.setUpdatedAt(LocalDateTime.now());

    //         return ResponseEntity.ok(productRepository.save(existingProduct));
    //     }).orElse(ResponseEntity.notFound().build());
    // }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        return productRepository.findById(id).map(existingProduct -> {
            
            existingProduct.setName(productDetails.getName());
            existingProduct.setPrice(productDetails.getPrice());
            existingProduct.setStock(productDetails.getStock());
            existingProduct.setLocation(productDetails.getLocation());
            existingProduct.setCategory(productDetails.getCategory());
            existingProduct.setDescription(productDetails.getDescription());
            existingProduct.setUpdatedAt(LocalDateTime.now());

            // LOGIKA UPDATE PAKET ITEM
            if (existingProduct.getCategory() == ProductCategory.PAKET) {
                // Hapus item lama (orphanRemoval = true di Entity akan menghapus dr DB)
                existingProduct.getPacketItems().clear();

                // Masukkan item baru
                if (productDetails.getPacketItems() != null) {
                    for (PacketItem newItem : productDetails.getPacketItems()) {
                        newItem.setParentProduct(existingProduct); // Link ke parent yg existing
                        
                        // Cari child product di DB
                        if (newItem.getTempChildProductId() != null) {
                            Product child = productRepository.findById(newItem.getTempChildProductId())
                                .orElseThrow(() -> new RuntimeException("Child product not found"));
                            newItem.setChildProduct(child);
                        }
                        
                        existingProduct.getPacketItems().add(newItem);
                    }
                }
            }

            return ResponseEntity.ok(productRepository.save(existingProduct));
        }).orElse(ResponseEntity.notFound().build());
    }
}

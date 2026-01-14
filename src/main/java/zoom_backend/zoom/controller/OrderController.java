package zoom_backend.zoom.controller;

import zoom_backend.zoom.model.*;
import zoom_backend.zoom.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.time.Duration;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired private OrderRepository orderRepository;
    @Autowired private DiningTableRepository tableRepository;
    @Autowired private ShiftRepository shiftRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private OrderItemRepository orderItemRepository;

    // API: Ambil Order yang sedang aktif di meja tertentu (untuk Resume Timer jika app restart)
    @GetMapping("/active/table/{tableId}")
    public ResponseEntity<?> getActiveOrderByTable(@PathVariable Long tableId) {
        // Cari order yang mejanya tableId DAN belum dibayar (isPaid = false)
        Optional<Order> order = orderRepository.findByTableIdAndIsPaidFalse(tableId);
        if (order.isPresent()) {
            return ResponseEntity.ok(order.get());
        }
        return ResponseEntity.noContent().build();
    }

    // API: Mulai Sewa Meja (Start Timer)
    @PostMapping("/start-table")
    public ResponseEntity<?> startTableSession(@RequestBody Map<String, Object> payload) {
        Long tableId = Long.valueOf(payload.get("tableId").toString());
        Long shiftId = Long.valueOf(payload.get("shiftId").toString());
        String customerName = payload.get("customerName").toString();
        String staffName = payload.get("staffName").toString();
        
        // Mode: "OPEN" atau "FIXED"
        boolean isTimeLimit = (boolean) payload.get("isTimeLimit"); 
        Integer durationMinutes = isTimeLimit ? (Integer) payload.get("durationMinutes") : 0;

        Optional<DiningTable> tableOpt = tableRepository.findById(tableId);
        Optional<Shift> shiftOpt = shiftRepository.findById(shiftId);

        if (tableOpt.isPresent() && shiftOpt.isPresent()) {
            DiningTable table = tableOpt.get();
            
            // Cek apakah meja sudah terisi
            if (table.isOccupied()) {
                return ResponseEntity.badRequest().body("Meja sedang terisi!");
            }

            // Ubah status meja jadi terisi
            table.setOccupied(true);
            tableRepository.save(table);

            // Buat Order Baru
            Order order = new Order();
            order.setTable(table);
            order.setShift(shiftOpt.get());
            order.setCustomerName(customerName);
            order.setStaffName(staffName);
            order.setStartTime(LocalDateTime.now());
            order.setTimeLimit(isTimeLimit);
            order.setDurationMinutes(durationMinutes);
            order.setPaid(false);
            order.setTotalPrice(0.0); // Harga dihitung nanti saat stop

            Order savedOrder = orderRepository.save(order);
            return ResponseEntity.ok(savedOrder);
        }
        return ResponseEntity.badRequest().body("Data Meja/Shift tidak valid");
    }

    @PostMapping("/add-item")
    @Transactional
    public ResponseEntity<?> addItem(@RequestBody Map<String, Object> payload) {
        Long orderId = Long.valueOf(payload.get("orderId").toString());
        Long productId = Long.valueOf(payload.get("productId").toString());
        Integer quantity = (Integer) payload.get("quantity");

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        Optional<Product> productOpt = productRepository.findById(productId);

        if (orderOpt.isPresent() && productOpt.isPresent()) {
            Order order = orderOpt.get();
            Product product = productOpt.get();

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setSubtotal(product.getPrice() * quantity);

            orderItemRepository.save(item);
            decreaseStockRecursive(product, quantity);
            

            return ResponseEntity.ok(item);
        }
        return ResponseEntity.badRequest().body("Order/Produk tidak valid");
    }

    private void decreaseStockRecursive(Product product, int qtyOrdered) {
        // 1. Kurangi stok produk itu sendiri (Jika stok tidak null)
        // Table Rental biasanya stok null, jadi dilewati
        // if (product.getStock() != null) {
        //     int newStock = product.getStock() - qtyOrdered;
        //     product.setStock(newStock); // Boleh negatif jika ingin tracking hutang stok, atau di if >= 0
        //     productRepository.save(product);
        // }
        if (product.getStock() != null) {
            int currentStock = product.getStock();

            if (qtyOrdered > currentStock) {
                throw new IllegalStateException(
                    "Stok " + product.getName() + " tidak mencukupi"
                );
            }

            product.setStock(currentStock - qtyOrdered);
            productRepository.save(product);
        }

        // 2. CEK APAKAH INI PAKET? (Kunci Masalah Anda Ada di Sini)
        if (product.getCategory() == ProductCategory.PAKET && product.getPacketItems() != null) {
            
            // Loop semua isi paket (Nasi, Teh, dll)
            for (PacketItem item : product.getPacketItems()) {
                Product childProduct = item.getChildProduct();
                
                int totalQtyToReduce = qtyOrdered * item.getQuantity();
                decreaseStockRecursive(childProduct, totalQtyToReduce);
            }
        }
    }

    

    @PostMapping("/stop")
    public ResponseEntity<?> stopOrder(@RequestBody Map<String, Object> payload) {
        Long orderId = Long.valueOf(payload.get("orderId").toString());
        boolean isInternal = payload.containsKey("isInternal")
        && Boolean.parseBoolean(payload.get("isInternal").toString());
        Optional<Order> orderOpt = orderRepository.findById(orderId);

        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.isPaid()) return ResponseEntity.badRequest().body("Order sudah lunas");

            // 1. Hitung Durasi
            LocalDateTime endTime = LocalDateTime.now();
            order.setEndTime(endTime);
            long seconds = java.time.Duration.between(order.getStartTime(), endTime).getSeconds();
            int billedHours = (int) Math.ceil(seconds / 3600.0);
            if (billedHours == 0) billedHours = 1;

            // 2. Hitung Harga Sewa Meja (Base)
            DiningTable table = order.getTable();
            Double tableRate = table.getPricePerHour();
            if (tableRate == null || tableRate <= 0) tableRate = 50000.0;
            double tableCost = billedHours * tableRate;

            // 3. Hitung Harga FnB (Base)
            double fnbCost = 0.0;
            List<OrderItem> items = order.getItems();
            if (items != null) {
                for (OrderItem item : items) fnbCost += item.getSubtotal();
            }
            // 4. Nama staff
            // String staffName = payload.containsKey("staffName") ? payload.get("staffName").toString() : "Admin";
            // order.setStaffName(staffName);

            // --- LOGIKA PAJAK & SERVICE DINAMIS ---
            double tableTaxRate = 0.0;
            double serviceRate = 0.0;
            double fnbTaxRate = 0.0; 

            ProductLocation loc = table.getLocation();
            String category = table.getCategory() != null ? table.getCategory().toUpperCase() : "";

            if (!isInternal) {
                fnbTaxRate = 0.00;

                if (loc == ProductLocation.BILLIARD) {
                    tableTaxRate = 0.10;
                    serviceRate = 0.10;
                } else if (loc == ProductLocation.BAR) {
                    tableTaxRate = 0.10;
                    serviceRate = 0.15;
                } else if (loc == ProductLocation.KARAOKE) {
                    serviceRate = 0.05;
                    if (category.contains("VIP") || category.contains("VVIP")) {
                        tableTaxRate = 0.40;
                    } else {
                        tableTaxRate = 0.30;
                }
            }
            // if (loc == ProductLocation.BILLIARD) {
            //     // Billiard: Tax 10%, Service 10%
            //     tableTaxRate = 0.10;
            //     serviceRate = 0.10;
            // } else if (loc == ProductLocation.BAR) {
            //     // Bar: Tax 10%, Service 15%
            //     tableTaxRate = 0.10;
            //     serviceRate = 0.15;
            // } else if (loc == ProductLocation.KARAOKE) {
            //     // Karaoke: Service 5%
            //     serviceRate = 0.05;
                
            //     // Logic Tax Karaoke (45% vs 35%)
            //     if (category.contains("VIP") || category.contains("VVIP")) {
            //         tableTaxRate = 0.45; // 45% untuk VIP
            //     } else {
            //         tableTaxRate = 0.35; // 35% untuk Reguler
            //     }
            // }

            // A. Hitung Nominal Tax & Service
            double tableTaxAmount = tableCost * tableTaxRate;
            double fnbTaxAmount = fnbCost * fnbTaxRate;
            
            // Service Charge biasanya dihitung dari Subtotal (Meja + FnB) sebelum pajak
            double subTotalRaw = tableCost + fnbCost;
            double serviceAmount = subTotalRaw * serviceRate;

            // B. Grand Total
            double grandTotal = subTotalRaw + tableTaxAmount + fnbTaxAmount + serviceAmount;
            // --------------------------------------

            order.setTotalPrice(grandTotal);
            order.setPaid(true);

            // Bersihkan Meja
            table.setOccupied(false);
            tableRepository.save(table);
            orderRepository.save(order);

            // Return Data Struk
            Map<String, Object> response = new HashMap<>();
            response.put("billedHours", billedHours);
            response.put("tableCost", tableCost);
            response.put("fnbCost", fnbCost);
            response.put("staffName", order.getStaffName());
            
            // Info Persentase untuk ditampilkan di struk
            response.put("taxName", loc == ProductLocation.KARAOKE ? "Entertainment Tax" : "PB1 Tax");
            response.put("taxRate", (tableTaxRate * 100) + "%");
            response.put("serviceRate", (serviceRate * 100) + "%");

            response.put("tableTaxAmount", tableTaxAmount);
            response.put("fnbTaxAmount", fnbTaxAmount);
            response.put("serviceAmount", serviceAmount);
            
            response.put("grandTotal", grandTotal);
            response.put("items", items);
            
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body("Error");
    }
    return ResponseEntity.badRequest().body("Order tidak ditemukan");
}
}
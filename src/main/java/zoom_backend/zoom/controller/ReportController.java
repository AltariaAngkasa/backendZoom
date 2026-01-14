package zoom_backend.zoom.controller;

import zoom_backend.zoom.repository.*;
import zoom_backend.zoom.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private OrderRepository orderRepository;

    @GetMapping("/monthly")
    public ResponseEntity<?> getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year) {

        // Tentukan tanggal awal dan akhir bulan
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.atEndOfMonth().atTime(23, 59, 59);

        // Ambil data
        List<Order> orders = orderRepository.findByIsPaidTrueAndEndTimeBetween(start, end);

        // Hitung Ringkasan
        double totalRevenue = 0;
        int totalTransactions = orders.size();

        for (Order o : orders) {
            totalRevenue += o.getTotalPrice();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("month", month);
        result.put("year", year);
        result.put("totalRevenue", totalRevenue);
        result.put("totalTransactions", totalTransactions);
        result.put("orders", orders);

        return ResponseEntity.ok(result);
    }
}
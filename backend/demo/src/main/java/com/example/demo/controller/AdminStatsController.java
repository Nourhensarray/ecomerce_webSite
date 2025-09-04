package com.example.demo.controller;

import com.example.demo.model.SalesPerDayDTO;
import com.example.demo.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/admin/stats")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminStatsController {

    @Autowired
    private OrderRepository orderRepository;

    // --- Statistiques globales : total ventes, nb commandes, clients uniques,
    // panier moyen ---
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalVentes", orderRepository.getTotalSales());
        stats.put("nombreCommandes", orderRepository.countNonPendingOrders());
        stats.put("clientsUniques", orderRepository.countDistinctCustomers());
        stats.put("panierMoyen", orderRepository.getAverageBasket());
        return stats;
    }

    // --- Ventes par jour sur une période ---
    @GetMapping("/sales-per-day")
    public List<SalesPerDayDTO> getSalesPerDay(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        Timestamp startTimestamp = Timestamp.valueOf(start.atStartOfDay());
        Timestamp endTimestamp = Timestamp.valueOf(end.plusDays(1).atStartOfDay()); // inclure le jour de fin
        return orderRepository.getDailySalesBetween(startTimestamp, endTimestamp);
    }
}

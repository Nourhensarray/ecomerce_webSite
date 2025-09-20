package com.example.demo.controller;

import com.example.demo.model.SalesPerDayDTO;
import com.example.demo.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminStatsController {

    private final OrderService orderService;

    @Autowired
    public AdminStatsController(OrderService orderService) {
        this.orderService = orderService;
    }

    // --- Statistiques globales : total ventes, nb commandes, clients uniques, panier moyen ---
    @GetMapping("/overview")
    public Map<String, Object> getOverview(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return orderService.getOverviewStats(start.toString(), end.toString());
    }

    // --- Ventes par jour sur une période ---
    @GetMapping("/sales-per-day")
    public List<SalesPerDayDTO> getSalesPerDay(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return orderService.getSalesPerDayBetween(start.toString(), end.toString());
    }
}

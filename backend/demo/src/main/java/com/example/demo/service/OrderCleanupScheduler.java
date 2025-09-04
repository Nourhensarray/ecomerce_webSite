package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OrderCleanupScheduler {
    @Autowired
    private OrderService orderService;

    @Scheduled(cron = "0 0 2 * * ?") // tous les jours à 02h
    public void autoDeleteOldDeliveredOrders() {
        orderService.deleteOldDeliveredOrders();
    }
}

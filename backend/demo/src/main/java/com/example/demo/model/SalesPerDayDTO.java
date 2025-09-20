package com.example.demo.model;

import java.util.Date;

public class SalesPerDayDTO {
    private java.sql.Date saleDate;
    private Double totalSales;
    private Long totalOrders;

    public SalesPerDayDTO(java.sql.Date saleDate, Double totalSales, Long totalOrders) {
        this.saleDate = saleDate;
        this.totalSales = totalSales;
        this.totalOrders = totalOrders;
    }
    public Date getSaleDate() {
        return saleDate;
    }

    public Double getTotalSales() {
        return totalSales;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }
    // getters & setters
}

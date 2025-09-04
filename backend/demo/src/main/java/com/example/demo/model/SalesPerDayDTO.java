package com.example.demo.model;

import java.sql.Date; // Note: java.sql.Date
import java.io.Serializable;

public class SalesPerDayDTO implements Serializable {

    private Date date;
    private Double totalSales;
    private Long orderCount;

    // Constructor matching the query types
    public SalesPerDayDTO(Date date, Double totalSales, Long orderCount) {
        this.date = date;
        this.totalSales = totalSales;
        this.orderCount = orderCount;
    }

    // Getters and setters
    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Double getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(Double totalSales) {
        this.totalSales = totalSales;
    }

    public Long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Long orderCount) {
        this.orderCount = orderCount;
    }
}

package com.example.demo.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String detail;
    private String img;
    private Double price;
    private int qtedispo;
    private String sizes;
    private String type;
    private String category;

    // ✅ Ajoute ici getters et setters (via IDE ou Lombok)
    
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDetail() {
        return detail;
    }

    public String getImg() {
        return img;
    }

    public double getPrice() {
        return price;
    }

    public int getQtedispo() {
        return qtedispo;
    }

    public String getSizes() {
        return sizes;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public void setQtedispo(int qtedispo) {
        this.qtedispo = qtedispo;
    }

    public void setSizes(String sizes) {
        this.sizes = sizes;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

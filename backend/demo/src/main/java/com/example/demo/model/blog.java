package com.example.demo.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "blog")
public class blog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private int idb;
    private String title;
    private LocalDate date;
    private String lien;
    private String descr;
    private String img;

    // Constructeurs
    public blog() {
    }

    public blog(int idb, String title, LocalDate date, String lien, String descr, String img) {
        this.idb = idb;
        this.title = title;
        this.date = date;
        this.lien = lien;
        this.descr = descr;
        this.img = img;
    }

    // Getters et Setters
    public int getIdb() {
        return idb;
    }

    public void setIdb(int idb) {
        this.idb = idb;
    }

    public String getimg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public String getDescr() {
        return descr;
    }

    public void setDescr(String descr) {
        this.descr = descr;
    }

    @Override
    public String toString() {
        return "Blog{" +
                "idb=" + idb +
                ", title='" + title + '\'' +
                ", date=" + date +
                ", lien='" + lien + '\'' +
                ", descr='" + descr + '\'' +
                '}';
    }
}

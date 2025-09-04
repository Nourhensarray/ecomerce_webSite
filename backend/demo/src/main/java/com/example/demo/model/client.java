package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "client")
public class client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // No additional code needed here
    private int id;
    private String password;
    private String email;
    private String gender;
    private String name;
    private String type;
    private String Address;

    public client() {
    }

    public client(int id, String password, String name, String gender, String email, String type, String Address) {
        this.id = id;
        this.password = password;
        this.Address = Address;
        this.name = name;
        this.gender = gender;
        this.email = email;
        this.type = type;
    }

    public String gettype() {
        return type;
    }

    public void setAddress(String address) {
        Address = address;
    }

    public String getAddress() {
        return Address;
    }

    public void settype(String email) {
        this.type = email;
    }

    // Getters et Setters
    public int getid() {
        return id;
    }

    public void setid(int id) {
        this.id = id;
    }

    public String getemail() {
        return email;
    }

    public void setemail(String email) {
        this.email = email;
    }

    public String getpassword() {
        return password;
    }

    public void setpassword(String password) {
        this.password = password;
    }

    public String getname() {
        return name;
    }

    public void setname(String name) {
        this.name = name;
    }

    public String getgender() {
        return gender;
    }

    public void setgender(String gender) {
        this.gender = gender;
    }

}

package com.example.demo.controller;

import com.example.demo.repository.homeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.product;

import java.util.List;

@RestController
@RequestMapping("/api/home")
@CrossOrigin(origins = "http://localhost:3000")
public class homeController {

    @Autowired
    private homeRepository homeRepository;

    @GetMapping
    public List<product> getAllProducts() {
        return homeRepository.findAll();
    }
}

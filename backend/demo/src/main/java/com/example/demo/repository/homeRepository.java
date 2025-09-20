package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Product;

public interface homeRepository extends JpaRepository<Product, Long> {

}

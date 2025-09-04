package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.blog;

import java.util.List;

public interface blogRepository extends JpaRepository<blog, Integer> {
    List<blog> findTop6ByOrderByDateDesc(); // tri du plus récent au plus ancien
}

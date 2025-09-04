package com.example.demo.controller;

import com.example.demo.repository.blogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.blog;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
@CrossOrigin(origins = "http://localhost:3000")
public class blogController {

    @Autowired
    private blogRepository blogRepository;

    // GET /api/blogs/latest
    // @GetMapping("/latest")
    // public List<blog> getLatestSixBlogs() {
    // return blogRepository.findTop6ByOrderByDateDesc();
    @GetMapping
    public List<blog> getAllBlogs() {
        return blogRepository.findAll();
    }
}

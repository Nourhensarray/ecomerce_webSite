package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.repository.ClientRepository;

@Service
public class UserService {
    @Autowired
    private ClientRepository userRepository;

    public int findUserIdByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(client -> client.getid())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

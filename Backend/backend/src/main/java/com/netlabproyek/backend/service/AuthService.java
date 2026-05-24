package com.netlabproyek.backend.service;

import com.netlabproyek.backend.dto.LoginRequest;
import com.netlabproyek.backend.dto.RegisterRequest;
import com.netlabproyek.backend.entity.User;
import com.netlabproyek.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public String registerUser(RegisterRequest request) {
        // 1. Cek apakah username sudah ada
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username sudah digunakan!");
        }

        // 2. Buat entitas User baru
        User newUser = new User();
        newUser.setUsername(request.getUsername());

        // 3. Hash password sebelum disimpan
        newUser.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        // 4. Simpan ke database
        userRepository.save(newUser);

        return "Registrasi berhasil!";
    }

    public String loginUser(LoginRequest request) {
        // 1. Cari user berdasarkan username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Username tidak ditemukan!"));

        // 2. Cocokkan password mentah dengan hash di database
        // Gunakan passwordEncoder.matches(), BUKAN equals() biasa
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Password salah!");
        }

        // 3. Jika lolos, kembalikan pesan sukses
        // (Nanti bisa di-upgrade untuk mengembalikan UUID atau Token JWT)
        return "Login berhasil! Selamat bermain, " + user.getUsername();
    }
}
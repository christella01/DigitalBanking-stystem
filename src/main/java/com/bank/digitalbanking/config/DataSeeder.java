package com.bank.digitalbanking.config;

import com.bank.digitalbanking.entity.Employee;
import com.bank.digitalbanking.entity.Role;
import com.bank.digitalbanking.entity.User;
import com.bank.digitalbanking.repository.EmployeeRepository;
import com.bank.digitalbanking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder encoder;
    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(adminEmail)) return;
        User admin = userRepository.save(User.builder()
                .email(adminEmail).password(encoder.encode(adminPassword))
                .role(Role.SUPER_ADMIN).build());
        employeeRepository.save(Employee.builder()
                .user(admin).fullName("System Administrator").branch("HEAD_OFFICE").build());
    }
}

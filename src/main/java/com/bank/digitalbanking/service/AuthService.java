package com.bank.digitalbanking.service;

import com.bank.digitalbanking.dto.AuthDtos.AuthResponse;
import com.bank.digitalbanking.dto.AuthDtos.LoginRequest;
import com.bank.digitalbanking.dto.AuthDtos.RegisterRequest;
import com.bank.digitalbanking.entity.AuditLog;
import com.bank.digitalbanking.entity.Customer;
import com.bank.digitalbanking.entity.Role;
import com.bank.digitalbanking.entity.User;
import com.bank.digitalbanking.exception.BusinessException;
import com.bank.digitalbanking.repository.AuditLogRepository;
import com.bank.digitalbanking.repository.CustomerRepository;
import com.bank.digitalbanking.repository.UserRepository;
import com.bank.digitalbanking.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        User user = userRepository.findByEmail(req.email()).orElseThrow();
        audit(user.getEmail(), "LOGIN", "Successful login");
        return toResponse(user);
    }

    /** Public self-registration: ALWAYS creates a CUSTOMER, never an employee. */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email()))
            throw new BusinessException("Email already registered");
        if (customerRepository.existsByNationalId(req.nationalId()))
            throw new BusinessException("National ID already registered");

        User user = userRepository.save(User.builder()
                .email(req.email()).password(encoder.encode(req.password()))
                .role(Role.CUSTOMER).build());
        customerRepository.save(Customer.builder()
                .user(user).firstName(req.firstName()).lastName(req.lastName())
                .nationalId(req.nationalId()).phone(req.phone()).address(req.address()).build());
        audit(user.getEmail(), "REGISTER", "Customer self-registered");
        return toResponse(user);
    }

    private AuthResponse toResponse(User u) {
        return new AuthResponse(jwtService.generateToken(u.getEmail(), u.getRole().name()),
                "Bearer", jwtService.getExpirationMs(), u.getRole().name());
    }

    private void audit(String actor, String action, String details) {
        auditLogRepository.save(AuditLog.builder().actor(actor).action(action).details(details).build());
    }
}

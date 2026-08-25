package com.smartbank.service.impl;

import com.smartbank.dto.AuthResponse;
import com.smartbank.dto.LoginRequest;
import com.smartbank.dto.RegisterRequest;
import com.smartbank.entity.Account;
import com.smartbank.entity.AccountStatus;
import com.smartbank.entity.Role;
import com.smartbank.entity.User;
import com.smartbank.exception.EmailAlreadyExistsException;
import com.smartbank.exception.InvalidCredentialsException;
import com.smartbank.exception.UserNotFoundException;
import com.smartbank.repository.AccountRepository;
import com.smartbank.repository.RoleRepository;
import com.smartbank.repository.UserRepository;
import com.smartbank.security.JwtUtils;
import com.smartbank.service.AuthService;
import com.smartbank.util.AccountNumberGenerator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final AccountNumberGenerator accountNumberGenerator;

    public AuthServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtUtils jwtUtils,
            AccountNumberGenerator accountNumberGenerator) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email is already registered: " + request.getEmail());
        }
        
        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName("ROLE_CUSTOMER");
                    return roleRepository.save(role);
                });

        // 4. During registration: Automatically create an account, Set account status to ACTIVE, Set initial balance to 0
        Account newAccount = new Account();

        newAccount.setAccountNumber(accountNumberGenerator.generateAccountNumber());
        newAccount.setBalance(BigDecimal.ZERO);
        newAccount.setStatus(AccountStatus.ACTIVE);
        newAccount.setCreatedAt(LocalDateTime.now());

        User user = new User();

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(request.getEmail().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone().trim());
        user.setCreatedAt(LocalDateTime.now());
        user.setRole(customerRole);
        user.setAccount(newAccount);



        User savedUser = userRepository.save(user);

        String token = jwtUtils.generateTokenFromEmail(
                savedUser.getEmail(),
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getRole().getName()
        );
        
        
        AuthResponse response = new AuthResponse();

        response.setToken(token);
        response.setTokenType("Bearer");
        response.setId(savedUser.getId());
        response.setEmail(savedUser.getEmail());
        response.setFirstName(savedUser.getFirstName());
        response.setLastName(savedUser.getLastName());
        response.setRole(savedUser.getRole().getName());
        response.setAccountNumber(savedUser.getAccount().getAccountNumber());
        response.setBalance(savedUser.getAccount().getBalance());
        response.setAccountStatus(savedUser.getAccount().getStatus().name());

        return response;

    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().toLowerCase().trim(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtils.generateToken(authentication);

            User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                    .orElseThrow(() -> new UserNotFoundException("User not found with email: " + request.getEmail()));

            String accountNumber = user.getAccount() != null ? user.getAccount().getAccountNumber() : null;
            BigDecimal balance = user.getAccount() != null ? user.getAccount().getBalance() : BigDecimal.ZERO;
            String accountStatus = user.getAccount() != null ? user.getAccount().getStatus().name() : null;
            
            AuthResponse response = new AuthResponse();

            response.setToken(token);
            response.setTokenType("Bearer");
            response.setId(user.getId());
            response.setEmail(user.getEmail());
            response.setFirstName(user.getFirstName());
            response.setLastName(user.getLastName());
            response.setRole(user.getRole().getName());
            response.setAccountNumber(accountNumber);
            response.setBalance(balance);
            response.setAccountStatus(accountStatus);

            return response;


        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
    }
}

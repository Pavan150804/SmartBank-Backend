package com.smartbank.util;

import com.smartbank.entity.Account;
import com.smartbank.entity.AccountStatus;
import com.smartbank.entity.Role;
import com.smartbank.entity.User;
import com.smartbank.repository.AccountRepository;
import com.smartbank.repository.RoleRepository;
import com.smartbank.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountNumberGenerator accountNumberGenerator;

    public DataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            AccountNumberGenerator accountNumberGenerator) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Override
    @Transactional
    public void run(String... args) {

        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
            logger.info("Initializing ROLE_ADMIN");

            Role role = new Role();
            role.setName("ROLE_ADMIN");

            return roleRepository.save(role);
        });

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER").orElseGet(() -> {
            logger.info("Initializing ROLE_CUSTOMER");

            Role role = new Role();
            role.setName("ROLE_CUSTOMER");

            return roleRepository.save(role);
        });

        if (!userRepository.existsByEmail("admin@smartbank.com")) {

            logger.info("Creating default admin account: admin@smartbank.com");

            Account adminAccount = new Account();
            adminAccount.setAccountNumber(accountNumberGenerator.generateAccountNumber());
            adminAccount.setBalance(BigDecimal.valueOf(100000.00));
            adminAccount.setStatus(AccountStatus.ACTIVE);
            adminAccount.setCreatedAt(LocalDateTime.now());

            User adminUser = new User();
            adminUser.setFirstName("System");
            adminUser.setLastName("Administrator");
            adminUser.setEmail("admin@smartbank.com");
            adminUser.setPassword(passwordEncoder.encode("Admin@123"));
            adminUser.setPhone("9876543210");
            adminUser.setCreatedAt(LocalDateTime.now());
            adminUser.setRole(adminRole);
            adminUser.setAccount(adminAccount);

            userRepository.save(adminUser);

            logger.info("Default admin user created successfully.");
        }
    }
}


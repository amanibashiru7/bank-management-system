package com.bank.bms.config;

import com.bank.bms.entity.*;
import com.bank.bms.repository.*;
import com.bank.bms.util.ReferenceGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds the database with default Admin/Teller users and a few sample
 * customers and accounts so the app is usable immediately after startup.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataInitializer(UserRepository userRepository,
                           CustomerRepository customerRepository,
                           AccountRepository accountRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) return;

        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .email("admin@springbank.com")
                    .phone("+255700000001")
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build());
        }

        if (!userRepository.existsByUsername("teller1")) {
            userRepository.save(User.builder()
                    .username("teller1")
                    .password(passwordEncoder.encode("teller123"))
                    .fullName("John Teller")
                    .email("teller1@springbank.com")
                    .phone("+255700000002")
                    .role(Role.TELLER)
                    .enabled(true)
                    .build());
        }

        if (customerRepository.count() == 0) {
            Customer c1 = customerRepository.save(Customer.builder()
                    .firstName("Asha").middleName("M").lastName("Mwajuma")
                    .gender(Gender.FEMALE).dateOfBirth(LocalDate.of(1992, 5, 14))
                    .nationalId("NID-0001").phone("+255711111111")
                    .email("asha@example.com").address("Mlimani St").city("Dar es Salaam")
                    .status(CustomerStatus.ACTIVE).build());

            Customer c2 = customerRepository.save(Customer.builder()
                    .firstName("Baraka").lastName("Joseph")
                    .gender(Gender.MALE).dateOfBirth(LocalDate.of(1988, 11, 2))
                    .nationalId("NID-0002").phone("+255722222222")
                    .email("baraka@example.com").address("Uhuru Rd").city("Arusha")
                    .status(CustomerStatus.ACTIVE).build());

            accountRepository.save(Account.builder()
                    .accountNumber(ReferenceGenerator.accountNumber())
                    .customer(c1).accountType(AccountType.SAVINGS)
                    .balance(new BigDecimal("500000.00")).status(AccountStatus.ACTIVE).build());

            accountRepository.save(Account.builder()
                    .accountNumber(ReferenceGenerator.accountNumber())
                    .customer(c2).accountType(AccountType.CURRENT)
                    .balance(new BigDecimal("1200000.00")).status(AccountStatus.ACTIVE).build());
        }
    }
}

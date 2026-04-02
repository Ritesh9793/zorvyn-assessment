package com.zorvyn.assignment.config;

import com.zorvyn.assignment.entity.AppUser;
import com.zorvyn.assignment.entity.FinanceRecord;
import com.zorvyn.assignment.enums.RecordType;
import com.zorvyn.assignment.enums.Role;
import com.zorvyn.assignment.enums.UserStatus;
import com.zorvyn.assignment.repository.AppUserRepository;
import com.zorvyn.assignment.repository.FinanceRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(AppUserRepository userRepository, FinanceRecordRepository financeRecordRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            AppUser admin = buildUser("admin", "admin123", "System Admin", Role.ADMIN, UserStatus.ACTIVE, passwordEncoder);
            AppUser analyst = buildUser("analyst", "analyst123", "Data Analyst", Role.ANALYST, UserStatus.ACTIVE, passwordEncoder);
            AppUser viewer = buildUser("viewer", "viewer123", "Dashboard Viewer", Role.VIEWER, UserStatus.ACTIVE, passwordEncoder);
            AppUser inactive = buildUser("inactive", "inactive123", "Inactive User", Role.ANALYST, UserStatus.INACTIVE, passwordEncoder);

            userRepository.saveAll(List.of(admin, analyst, viewer, inactive));

            financeRecordRepository.saveAll(List.of(
                    buildRecord(new BigDecimal("12000.00"), RecordType.INCOME, "Salary", LocalDate.now().minusDays(25), "Monthly salary", admin),
                    buildRecord(new BigDecimal("1800.00"), RecordType.EXPENSE, "Rent", LocalDate.now().minusDays(20), "Apartment rent", admin),
                    buildRecord(new BigDecimal("950.50"), RecordType.EXPENSE, "Groceries", LocalDate.now().minusDays(12), "Supermarket shopping", admin),
                    buildRecord(new BigDecimal("2200.00"), RecordType.INCOME, "Freelance", LocalDate.now().minusDays(8), "Consulting work", analyst),
                    buildRecord(new BigDecimal("640.00"), RecordType.EXPENSE, "Utilities", LocalDate.now().minusDays(3), "Bills and electricity", analyst),
                    buildRecord(new BigDecimal("300.00"), RecordType.EXPENSE, "Transport", LocalDate.now().minusDays(1), "Cab and fuel", admin)
            ));
        };
    }

    private AppUser buildUser(String username, String password, String fullName, Role role, UserStatus status, PasswordEncoder encoder) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setStatus(status);
        return user;
    }

    private FinanceRecord buildRecord(BigDecimal amount, RecordType type, String category, LocalDate date, String notes, AppUser createdBy) {
        FinanceRecord record = new FinanceRecord();
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category);
        record.setRecordDate(date);
        record.setNotes(notes);
        record.setCreatedBy(createdBy);
        return record;
    }
}

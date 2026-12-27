package com.staj.talepyonetimi.seed;

import com.staj.talepyonetimi.enums.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import com.staj.talepyonetimi.model.Department;
import com.staj.talepyonetimi.model.User;
import com.staj.talepyonetimi.repository.DepartmentRepository;
import com.staj.talepyonetimi.repository.UserRepository;

public class DataSeeder {
    private final PasswordEncoder encoder;

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public DataSeeder(
            DepartmentRepository departmentRepository,
            UserRepository userRepository,
            PasswordEncoder encoder
    ) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    @Transactional
    public void seed() {
        if (!userRepository.findAll().isEmpty()) {
            return;
        }

        Department informationTechnology = new Department(
            null,
            "Bilgi İşlem",
            true
        );

        departmentRepository.save(informationTechnology);

        User personnel = new User(
            null,
            "personel",
            encoder.encode("1234"),
            "Harun Personel",
            Role.PERSONNEL,
            informationTechnology,
            true
        );

        User technician = new User(
            null,
            "teknisyen",
            encoder.encode("1234"),
            "Fazıl Teknisyen",
            Role.TECHNICIAN,
            informationTechnology,
            true
        );

        User manager = new User(
            null,
            "yonetici",
            encoder.encode("1234"),
            "Büşra Yönetici",
            Role.UNIT_MANAGER,
            informationTechnology,
            true
        );

        User admin = new User(
            null,
            "admin",
            encoder.encode("1234"),
            "Sistem Yöneticisi - Mümtaz KUZDERE",
            Role.ADMIN,
            informationTechnology,
            true
        );

        userRepository.save(personnel);
        userRepository.save(technician);
        userRepository.save(manager);
        userRepository.save(admin);
    }
}

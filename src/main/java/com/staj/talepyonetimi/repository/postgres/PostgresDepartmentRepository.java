package com.staj.talepyonetimi.repository.postgres;

import com.staj.talepyonetimi.model.Department;
import com.staj.talepyonetimi.repository.DepartmentRepository;
import org.springframework.data.repository.Repository;

public interface PostgresDepartmentRepository extends DepartmentRepository, Repository<Department, String> {
    boolean existsByNameIgnoreCase(String name);

    default boolean existsByName(String name) {
        return existsByNameIgnoreCase(name);
    }
}

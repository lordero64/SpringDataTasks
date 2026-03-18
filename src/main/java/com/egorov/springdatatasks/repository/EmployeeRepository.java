package com.egorov.springdatatasks.repository;

import com.egorov.springdatatasks.entity.Employee;
import com.egorov.springdatatasks.projection.EmployeeProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    List<EmployeeProjection> findAllProjectedBy();

    List<EmployeeProjection> findByDepartmentId(Long departmentId);

    Optional<EmployeeProjection> findProjectedById(Long id);
}

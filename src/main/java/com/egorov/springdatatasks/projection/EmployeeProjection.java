package com.egorov.springdatatasks.projection;

import org.springframework.beans.factory.annotation.Value;

public interface EmployeeProjection {
    @Value("#{target.position}")
    String getPosition();

    @Value("#{target.department.name}")
    String getDepartmentName();

    @Value("#{target.firstName + ' ' + target.lastName}")
    String getFullName();
}

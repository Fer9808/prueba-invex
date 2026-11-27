package com.invex.employee.repository;

import com.invex.employee.domain.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("""
            SELECT e FROM Employee e
            WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%'))
               OR LOWER(e.middleName) LIKE LOWER(CONCAT('%', :name, '%'))
               OR LOWER(e.paternalSurname) LIKE LOWER(CONCAT('%', :name, '%'))
               OR LOWER(e.maternalSurname) LIKE LOWER(CONCAT('%', :name, '%'))
            ORDER BY e.id
            """)
    List<Employee> searchByName(@Param("name") String name);
}

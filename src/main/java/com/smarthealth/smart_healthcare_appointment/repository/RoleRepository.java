package com.smarthealth.smart_healthcare_appointment.repository;

import com.smarthealth.smart_healthcare_appointment.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);

}

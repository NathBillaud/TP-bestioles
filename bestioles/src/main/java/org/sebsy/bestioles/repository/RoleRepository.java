package org.sebsy.bestioles.repository;

import org.sebsy.bestioles.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    long deleteByLabel(String label);
}

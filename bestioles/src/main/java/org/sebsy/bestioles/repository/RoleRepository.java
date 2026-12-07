package org.sebsy.bestioles.repository;

import org.sebsy.bestioles.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RestResource;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    @RestResource(exported = false)
    long deleteByLabel(String label);
}

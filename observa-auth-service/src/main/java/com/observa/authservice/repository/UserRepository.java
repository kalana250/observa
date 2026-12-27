package com.observa.authservice.repository;


import com.observa.authservice.model.Role;
import com.observa.authservice.model.User;
import com.observa.authservice.model.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByOrganizationId(UUID organizationId);

    List<User> findByOrganizationIdAndRole(UUID organizationId, Role role);

    List<User> findByOrganizationIdAndStatus(UUID organizationId, UserStatus status);

    @Query("SELECT COUNT(u) FROM User u WHERE u.organization.id = :orgId")
    long countByOrganizationId(UUID orgId);

    @Query("SELECT u FROM User u WHERE u.organization.id = :orgId " +
            "AND u.status = 'ACTIVE' ORDER BY u.createdAt DESC")
    List<User> findActiveUsersByOrganization(UUID orgId);
}
package com.nevhuram.management.users;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AccountRepository extends JpaRepository<StaffAccount, UUID> {
    Optional<StaffAccount> findByUsername(String username);
    boolean existsByRole(Role role);
    long countByRoleAndActiveTrue(Role role);
}

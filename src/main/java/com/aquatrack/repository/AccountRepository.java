package com.aquatrack.repository;

import com.aquatrack.model.Account;
import com.aquatrack.model.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    List<Account> findByRoleOrderByNameAsc(Role role);
}

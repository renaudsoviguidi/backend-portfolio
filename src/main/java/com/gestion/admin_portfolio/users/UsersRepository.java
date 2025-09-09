package com.gestion.admin_portfolio.users;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<UsersModel, Long> {

    Optional<Object> findByUsername(String username);

    @Query(value = "SELECT * FROM users u WHERE u.username = ?1", nativeQuery = true)
    UsersModel getTheUser(String username);

    Optional<Object> findByEmail(String email);

    /// - check if username already exists
    Boolean existsByUsername(String username);

    /// - check  if telephone already exists
    Boolean existsByTelephone(String telephone);

    @Query("SELECT u FROM UsersModel u LEFT JOIN FETCH u.roles ur LEFT JOIN FETCH ur.role WHERE u.id = :id")
    Optional<UsersModel> findUserWithRolesById(@PathVariable("id") Long id);

    boolean existsByUsernameAndIdNot(String username, Long id);

    @Query("SELECT DISTINCT u FROM UsersModel u LEFT JOIN FETCH u.roles ur LEFT JOIN FETCH ur.role")
    Page<UsersModel> findAllWithRoles(Pageable pageable);

    Optional<UsersModel> findUserWithRolesByRef(String ref);

    Optional<Object> findByRef(String ref);
}
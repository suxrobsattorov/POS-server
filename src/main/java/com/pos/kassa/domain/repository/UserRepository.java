package com.pos.kassa.domain.repository;

import com.pos.kassa.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByPinCode(String pinCode);
    boolean existsByUsername(String username);
    boolean existsByPinCode(String pinCode);
    boolean existsByPinCodeAndIdNot(String pinCode, Long id);

    /** Rol bo'yicha filter */
    Page<User> findByRole(User.Role role, Pageable pageable);

    /** Qidiruv (username yoki fullName) */
    @Query("SELECT u FROM User u WHERE LOWER(u.username) LIKE CONCAT('%', :search, '%') OR LOWER(u.fullName) LIKE CONCAT('%', :search, '%')")
    Page<User> findBySearch(@Param("search") String search, Pageable pageable);

    /** Rol + qidiruv kombinatsiyasi */
    @Query("SELECT u FROM User u WHERE u.role = :role AND (LOWER(u.username) LIKE CONCAT('%', :search, '%') OR LOWER(u.fullName) LIKE CONCAT('%', :search, '%'))")
    Page<User> findByRoleAndSearch(@Param("role") User.Role role, @Param("search") String search, Pageable pageable);
}

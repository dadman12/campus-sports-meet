package com.sports.meet.backend.repository;

import com.sports.meet.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByStudent(String student);
    boolean existsByUsername(String username);
    boolean existsByStudent(String student);

    @Query("SELECT u FROM User u WHERE u.role = :role")
    List<User> findByRole(@Param("role") String role);

    @Query("SELECT u FROM User u WHERE u.role = 'athlete'")
    List<User> findAllAthletes();

    @Query("SELECT u FROM User u WHERE u.role = 'judge'")
    List<User> findAllJudges();
}
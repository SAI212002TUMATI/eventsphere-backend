package com.example.eventsphere.repository;

import com.example.eventsphere.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. Existing method for Login/Auth
    Optional<User> findByEmail(String email);

    // 2. Count Total Users for the Admin Dashboard "Big Numbers"
    @Query("SELECT COUNT(u) FROM User u")
    long countTotalUsers();

    // 3. Count only regular Users (excluding Admins)
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'USER'")
    long countRegularUsers();

    /**
     * NEW: Fetch all users along with the count of events they have registered for.
     * This returns a List of Object arrays.
     * result[0] = User Object
     * result[1] = Registration Count (Long)
     */
    @Query("SELECT u, (SELECT COUNT(r) FROM Registration r WHERE r.user.id = u.id) FROM User u")
    List<Object[]> findAllUsersWithRegistrationCount();
}
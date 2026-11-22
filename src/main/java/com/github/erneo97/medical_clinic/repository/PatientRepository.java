package com.github.erneo97.medical_clinic.repository;

import com.github.erneo97.medical_clinic.model.Patient;
import com.github.erneo97.medical_clinic.model.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"user"})
    @Query("SELECT p from Patient p ")
    List<Patient> findAllWithUser();

    void deleteById(Long id);

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE User u
        SET u.password = :password
        WHERE u.id = (SELECT p.user.id FROM Patient p WHERE p.id = :id)
    """)
    void updatePassword(@Param("id") Long id, @Param("password") String password);

    @Query("""
        SELECT p
        FROM Patient p
        WHERE lower(p.lastName) like lower(concat('%', :fragment, '%'))
            or lower(p.firstName) like lower(concat('%', :fragment, '%'))
    """)
    List<Patient> searchByName(@Param("fragment") String fragment);

    boolean existsByIdAndUser_Role(Long id, Role role);
}
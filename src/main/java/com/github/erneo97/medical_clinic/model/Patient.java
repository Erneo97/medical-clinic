package com.github.erneo97.medical_clinic.model;

import jakarta.persistence.*;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;
import jakarta.persistence.*;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Builder
@Table(name = "patients")
@AllArgsConstructor
@NoArgsConstructor
public class Patient {
    private final static int MAX_LENGHT_NUMBER_DATA = 20;
    private final static int MAX_LENGHT_NAME_DATA = 100;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, unique = true, length = MAX_LENGHT_NUMBER_DATA)
    private String idCardNo;

    @Column(nullable = false, length = MAX_LENGHT_NAME_DATA)
    private String firstName;

    @Column(nullable = false, length = MAX_LENGHT_NAME_DATA)
    private String lastName;

    @Column(length = MAX_LENGHT_NUMBER_DATA)
    private String phoneNumber;

    @Column(nullable = false)
    private LocalDate birthday;

    public Patient(String firstName) {
        this.firstName = firstName;
    }

    public String getEmail() {
        return this.user.getEmail();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Patient other)) {
            return false;
        }
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}


package com.github.erneo97.medical_clinic.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "doctors")
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Doctor {
    private final static int MAX_LENGTH_NAME_DATA = 100;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    // Konto doktora nie powinno istnieć bez doktora ale samo konto nie musi zostać usunięte gdy uuwamy doktora - może być też pacjentem naszej placówki
    @OneToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = MAX_LENGTH_NAME_DATA)
    private String firstName;

    @Column(nullable = false, length = MAX_LENGTH_NAME_DATA)
    private String lastName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Specialization specialization;

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "doctors")
    @Builder.Default
    private Set<Facility> facilities = new HashSet<>();

    public void addFacility(Facility facility) {
        facility.addDoctor(this);
    }

    public void removeFacility(Facility facility) {
        facility.removeDoctor(this);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Doctor other)) {
            return false;
        }
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

package com.github.erneo97.medical_clinic.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class DoctorTest {

    @Test
    void addFacilityNextRemoveFacility_facilityListEmpty() {
        // given
        Doctor doctor = new Doctor();
        Facility facility = new Facility();

        // when
        doctor.addFacility(facility);

        // then
        assertThat(doctor.getFacilities()).containsExactly(facility);
        assertThat(facility.getDoctors()).containsExactly(doctor);

        // when
        doctor.removeFacility(facility);

        // then
        assertThat(facility.getDoctors()).isEmpty();
        assertThat(doctor.getFacilities()).isEmpty();
    }
}
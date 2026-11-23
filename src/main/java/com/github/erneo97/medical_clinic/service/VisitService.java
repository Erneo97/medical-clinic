package com.github.erneo97.medical_clinic.service;

import com.github.erneo97.medical_clinic.dto.visit.VisitCreateCommand;
import com.github.erneo97.medical_clinic.exception.*;
import com.github.erneo97.medical_clinic.mapper.VisitMapper;
import com.github.erneo97.medical_clinic.model.Doctor;
import com.github.erneo97.medical_clinic.model.Patient;
import com.github.erneo97.medical_clinic.model.Visit;
import com.github.erneo97.medical_clinic.repository.VisitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class VisitService {
    private static final Duration QUARTER = Duration.ofMinutes(15);
    private static final List<String> SORTABLE = List.of("startsAt", "endsAt");
    private final VisitRepository visitRepository;
    private final VisitMapper visitMapper;
    private final DoctorService doctorService;
    private final PatientService patientService;

    private final Clock clock;

    @Transactional(readOnly = true)
    public Page<Visit> findAll(Pageable pageable) {
        validateSort(pageable.getSort());
        return visitRepository.findAll(pageable);
    }

    @Transactional
    public Visit create(VisitCreateCommand command) {
        validateSlot(command.startsAt(), command.endsAt());
        checkOverlap(command.doctorId(), command.startsAt(), command.endsAt());
        Doctor doctor = doctorService.getDoctorById(command.doctorId());
        Visit visit = visitMapper.toVisit(command);
        visit.setDoctor(doctor);
        Visit savedVisit = visitRepository.save(visit);
        log.info("create new visit {}, doctor: {}; startsAt: {} endAt: {}", savedVisit.getId(), savedVisit.getDoctor().getId(), savedVisit.getStartsAt(), savedVisit.getEndsAt());
        return savedVisit;
    }

    @Transactional(readOnly = true)
    public List<Visit> findAllByDoctorId(Long doctorId) {
        doctorService.checkDoctorExistOrThrowException(doctorId);
        return visitRepository.findByDoctorIdOrderByStartsAtAsc(doctorId);
    }

    @Transactional(readOnly = true)
    public List<Visit> findFuterAllByDoctorId(Long doctorId) {
        doctorService.checkDoctorExistOrThrowException(doctorId);
        return visitRepository.findByDoctorIdAndStartsAtAfterOrderByStartsAtAsc(doctorId, LocalDateTime.now(clock));
    }

    @Transactional
    public Visit bookVisit(Long id, Long patientId) {
        Visit visit = this.findVisitByIdOrException(id);
        if (!visit.isAvaliable()) {
            throw new VisitAlreadyBookedException("This visit is booked");
        }
        if (visit.isInPastAccordingClock(clock)) {
            throw new VisitInPastException("The visit has already taken place");
        }
        Patient patient = patientService.findById(patientId);
        visit.setPatient(patient);
        log.info("visit is booked {} by {}", visit.getId(), visit.getPatient().getId());
        return visit;
    }

    @Transactional(readOnly = true)
    public Visit findVisitByIdOrException(Long id) {
        return visitRepository.findById(id).orElseThrow(() -> new VisitNotFoundException(String.format("Visit with id %d not exist", id)));
    }

    @Transactional(readOnly = true)
    public long countFreeSlots(Long doctorId, LocalDate day) {
        LocalDateTime start = day.atStartOfDay();
        LocalDateTime end = day.plusDays(1).atStartOfDay();
        long freeSlots = visitRepository.countFreeSlots(doctorId, start, end);
        log.debug("cont of free days {},  doctor: {}, date: {}", freeSlots, doctorId, day);
        return freeSlots;
    }

    @Transactional(readOnly = true)
    public List<Visit> getPatientVisit(Long patientId) {
        patientService.checkPatientExistOrThrowException(patientId);
        return visitRepository.findByPatientIdOrderByStartsAtAsc(patientId);}

    @Transactional
    public List<Visit> substitute(Long doctorId, Long substituteId) {
        doctorService.checkDoctorExistOrThrowException(doctorId);
        Doctor doctorSubstitute = doctorService.getDoctorById(substituteId);
        List<Visit> visits = findFuterAllByDoctorId(doctorId);
        substituteVisitsToDoctor(visits, doctorSubstitute);
        return visits;
    }

    private void substituteVisitsToDoctor(List<Visit> visits, Doctor doctor) {
        for (Visit visit : visits) {
            checkOverlap(doctor.getId(), visit.getStartsAt(), visit.getEndsAt());
            log.info("change doctor for visit: {}, old doctor {} new doctor {}",  visit.getId(), visit.getDoctor().getId(), doctor.getId());
            visit.setDoctor(doctor);
        }
    }

    private void validateSort(Sort sort) {
        sort.stream().iterator().forEachRemaining(order -> {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidSortPropertyException(
                        order.getProperty(),
                        SORTABLE
                );
            }
        });
    }

    private void validateSlot(LocalDateTime slotStart, LocalDateTime slotEnd) {
        if (slotStart.isBefore(LocalDateTime.now(clock)) || slotEnd.isBefore(LocalDateTime.now(clock))) {
            throw new InvalidVisitException("Slot Start Date or Slot End Dates are in past");
        }
        if (slotStart.getMinute() % 15 != 0 || slotStart.getSecond() != 0 || slotStart.getNano() != 0) {
            throw new InvalidVisitException("a session must start on a full quarter-hour");
        }
        Duration length = Duration.between(slotStart, slotEnd);
        if (!length.isPositive() || length.toNanos() % QUARTER.toNanos() != 0) {
            throw new InvalidVisitException(
                    "session length must be a positive multiple of 15 minutes");
        }
    }

    private void checkOverlap(Long doctorId, LocalDateTime start, LocalDateTime end) {
        log.debug("Check whether the visits dates overlap {}: {} - {}", doctorId, start, end);
        if (visitRepository.existsByDoctorIdAndStartsAtBeforeAndEndsAtAfter(
                doctorId, end, start)) {
            throw new VisitOverlapsException(String.format("Visit already exists for Doctor on that time %s - %s", start.toString(), end.toString()));
        }
    }
}

package com.github.erneo97.medical_clinic.controller;

import com.github.erneo97.medical_clinic.dto.BookingSummaryDto;
import com.github.erneo97.medical_clinic.dto.PageResponse;
import com.github.erneo97.medical_clinic.dto.visit.VisitCreateCommand;
import com.github.erneo97.medical_clinic.dto.visit.VisitDto;
import com.github.erneo97.medical_clinic.facade.VisitBookingFacade;
import com.github.erneo97.medical_clinic.mapper.VisitMapper;
import com.github.erneo97.medical_clinic.service.VisitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping(value = "/visits")
@RequiredArgsConstructor
public class VisitController {
    private final VisitService visitService;
    private final VisitMapper visitMapper;
    private final VisitBookingFacade visitBookingFacade;

    @GetMapping
    public PageResponse<VisitDto> findAll(@PageableDefault(size = 5, sort = "startsAt") Pageable pageable) {
        return PageResponse.from(visitService.findAll(pageable).map(visitMapper::toVisit));
    }

    @GetMapping(params = "doctorId")
    public List<VisitDto> findByDoctorId(@RequestParam Long doctorId) {
        return visitMapper.toVisit(visitService.findAllByDoctorId(doctorId));
    }

    @GetMapping("/patient/{patientId}")
    public List<VisitDto> getPatientVisits(@PathVariable Long patientId) {
        return visitMapper.toVisit(visitService.getPatientVisit(patientId));
    }

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    public VisitDto create(@Valid @RequestBody VisitCreateCommand command) {
        return visitMapper.toVisit(visitService.create(command));
    }

    @PatchMapping("/{id}/reservation/{patientId}")
    public BookingSummaryDto book(@PathVariable Long id, @PathVariable Long patientId) {
        return visitBookingFacade.book(id, patientId);
    }
}

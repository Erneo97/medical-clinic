package com.github.erneo97.medical_clinic.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PatientApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPatient_createdNewPatient_returnPatientWithEmail( ) throws Exception {
        mockMvc.perform(post("/patients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "email":"ola.kowal@example.com",
                          "password":"JavaJ3stSuper!",
                          "idCardNo":"ABG344555",
                          "firstName":"Ola",
                          "lastName":"Kowal",
                          "phoneNumber":"503600706",
                          "birthday":"1993-02-08"
                        }
                        """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/patients/email").param("email", "oLa.Kowal@eXAmple.com")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ola.kowal@example.com"));
    }

    @Test
    void updatePatient_updatedPatient_returnUpdatedPatient( ) throws Exception {
        MvcResult result = mockMvc.perform(post("/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "email":"jan.kowal@example.com",
                          "password":"JavaJ3stSuper!",
                          "idCardNo":"ABC344555",
                          "firstName":"Jan",
                          "lastName":"Nowak",
                          "phoneNumber":"533600706",
                          "birthday":"1993-02-08"
                        }
                        """))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = JsonPath.parse(result.getResponse().getContentAsString())
                .read("$.id", Long.class);

        mockMvc.perform(put("/patients/{id}", id)
                .with(user("paitent").roles("PATIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"jan2.kowal@example.com",
                                  "idCardNo":"ABS244555",
                                  "firstName":"Jan",
                                  "lastName":"Kowalski",
                                  "phoneNumber":"633600706",
                                  "birthday":"1992-02-08"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.email").value("jan2.kowal@example.com"))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.phoneNumber").value("633600706"))
                .andExpect(jsonPath("$.birthday").value("1992-02-08"));
    }
}
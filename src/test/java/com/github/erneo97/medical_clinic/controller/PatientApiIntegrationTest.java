package com.github.erneo97.medical_clinic.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PatientApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPatient_createdNewPatient_returnNewPatientDto( ) throws Exception {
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

        mockMvc.perform(get("/patients").param("email", "oLa.Kowal@eXAmple.com")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ola.kowal@example.com"));
    }

}
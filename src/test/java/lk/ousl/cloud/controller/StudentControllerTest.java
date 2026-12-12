package lk.ousl.cloud.controller;

import lk.ousl.cloud.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:controllertestdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void shouldCreateReadUpdateAndDeleteStudent() throws Exception {
        String createPayload = """
                {
                  "registrationNumber": "223456789",
                  "fullName": "Mayura Alahakoon",
                  "email": "mayura@ousl.lk",
                  "degreeProgram": "BSE (Hons)"
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationNumber").value("223456789"))
                .andExpect(jsonPath("$.fullName").value("Mayura Alahakoon"));

        Long id = repository.findByRegistrationNumber("223456789").orElseThrow().getId();

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.degreeProgram").value("BSE (Hons)"));

        String updatePayload = """
                {
                  "registrationNumber": "223456789",
                  "fullName": "Mayura B. Alahakoon",
                  "email": "mayura.b@ousl.lk",
                  "degreeProgram": "Bachelor of Software Engineering (Hons)"
                }
                """;

        mockMvc.perform(put("/api/v1/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Mayura B. Alahakoon"));

        mockMvc.perform(delete("/api/v1/students/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestWhenFieldsAreBlank() throws Exception {
        String invalidPayload = """
                {
                  "registrationNumber": "",
                  "fullName": "Test Student",
                  "email": "not-an-email",
                  "degreeProgram": "BSE"
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldReturnConflictOnDuplicateRegistrationNumber() throws Exception {
        String payload = """
                {
                  "registrationNumber": "999888777",
                  "fullName": "Nimal Perera",
                  "email": "nimal@ousl.lk",
                  "degreeProgram": "BSE (Hons)"
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }
}

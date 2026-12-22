package com.rpgle.backend.controller;

import com.rpgle.backend.exception.GlobalExceptionHandler;
import com.rpgle.backend.service.RpgExecutionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class ExecutionControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ExecutionController controller =
                new ExecutionController(new RpgExecutionService());

        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldExecuteValidRpgProgram() throws Exception {
        String source = "**FREE\n"
                + "DCL-S NAME CHAR(20) INZ('PRATHAM');\n"
                + "DSPLY 'HELLO ' + %TRIM(NAME);\n";

        mockMvc.perform(post("/api/v1/execute")
                        .contentType("application/json")
                        .content("{\"source\":\""
                                + source.replace("\n", "\\n") + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.output[0]").value("HELLO PRATHAM"));
    }

    @Test
    void shouldReturn422ForInvalidSyntax() throws Exception {
        String source = "**FREE\nDCL-S A INT(10);\nDSPLY A + ;\n";

        mockMvc.perform(post("/api/v1/execute")
                        .contentType("application/json")
                        .content("{\"source\":\""
                                + source.replace("\n", "\\n") + "\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.diagnostics[0].category")
                        .value("SYNTAX"));
    }

    @Test
    void shouldRejectFixedFormatSource() throws Exception {
        String source = "DCL-S NAME CHAR(20);\nDSPLY NAME;\n";

        mockMvc.perform(post("/api/v1/execute")
                        .contentType("application/json")
                        .content("{\"source\":\""
                                + source.replace("\n", "\\n") + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.diagnostics[0].category")
                        .value("VALIDATION"));
    }

    @Test
    void shouldRejectEmptySource() throws Exception {
        mockMvc.perform(post("/api/v1/execute")
                        .contentType("application/json")
                        .content("{\"source\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.diagnostics[0].message")
                        .value("RPGLE source cannot be empty."));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/execute")
                        .contentType("application/json")
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.diagnostics[0].message")
                        .value("Invalid JSON request body."));
    }
    @Test
    void shouldRejectSourceExceedingMaximumSize() throws Exception {
        String source = "A".repeat(100_001);

        mockMvc.perform(post("/api/v1/execute")
                        .contentType("application/json")
                        .content("{\"source\":\"" + source + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.diagnostics[0].message")
                        .value("RPGLE source exceeds the maximum allowed size of 100 KB."));
    }
}
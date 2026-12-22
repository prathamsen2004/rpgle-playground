package com.rpgle.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ExecuteRequest(

        @NotBlank(message = "RPGLE source cannot be empty.")
        String source

) {
}
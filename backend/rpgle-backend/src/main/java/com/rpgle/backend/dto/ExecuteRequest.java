package com.rpgle.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExecuteRequest(

        @NotBlank(message = "RPGLE source cannot be empty.")
        @Size(
                max = 100_000,
                message = "RPGLE source exceeds the maximum allowed size of 100 KB."
        )
        String source

) {
}
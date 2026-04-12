package com.example.djangodemojava.client.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NhPatientPayload(
        @JsonProperty("Name") NamePayload name,
        @JsonProperty("DateOfBirth") LocalDate dateOfBirth
) {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record NamePayload(
            @JsonProperty("FirstName") String firstName,
            @JsonProperty("LastName") String lastName,
            @JsonProperty("MiddleName") String middleName
    ) {
    }
}

package com.example.djangodemojava.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public record NhPatientSearchItem(
        @JsonProperty("Id") String id,
        @JsonProperty("DateOfBirthday") LocalDate dateOfBirthday,
        @JsonProperty("Name") Name name
) {
    public record Name(
            @JsonProperty("FullName") String fullName,
            @JsonProperty("First") String first,
            @JsonProperty("Middle") String middle,
            @JsonProperty("Last") String last
    ) {
    }
}

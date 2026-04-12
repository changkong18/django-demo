package com.example.djangodemojava.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record NhPatientSearchResponse(@JsonProperty("Items") List<NhPatientSearchItem> items) {
}

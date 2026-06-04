package com.example.djangodemojava.client;

import com.example.djangodemojava.client.dto.NhPatientPayload;
import com.example.djangodemojava.client.dto.NhPatientSearchItem;
import com.example.djangodemojava.client.dto.NhPatientSearchResponse;
import com.example.djangodemojava.client.dto.NhTokenResponse;
import com.example.djangodemojava.config.NhApiProperties;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@EnableConfigurationProperties(NhApiProperties.class)
public class NhApiClient {

    private static final Logger log = LoggerFactory.getLogger(NhApiClient.class);

    public static final String API_TOKEN_CACHE_KEY = "niko_health_api_token";

    private final NhApiProperties properties;
    private final RestClient restClient;

    public NhApiClient(NhApiProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
    }

    // FIXME
    // 获取调用NH系统API需要的token
    public NhTokenResponse getToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("scope", "external");

        try {
            NhTokenResponse data = restClient.post()
                    .uri("/api/identity/connect/token")
                    .headers(headers -> headers.setBasicAuth(properties.clientKey(), properties.clientSecret()))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(NhTokenResponse.class);
            if (data == null || data.accessToken() == null) {
                return null;
            }
            return data;
        } catch (Exception ex) {
            log.error("Get Token error. Reason {}", ex.getMessage());
            return null;
        }
    }

    // 在NH系统上创建一个病人
    /*
    参数patient_data形如:
    {
        "Name": {
        "FirstName": "string",
        "LastName": "string",
        "MiddleName": "string"
        },
        "DateOfBirth": "2026-04-01",
    }
    其它字段可以省略.

    创建成功时，返回：
    { "Id": "string" }
    这里的Id是病人在NH系统上的唯一ID, 其它API涉及到patient id时, 皆来源于此。

    如果NH系统上已经存在First Name, Last Name, DateOfBirth (DOB) 完全一致的病人, 返回错误信息:
    [
        {
            "Code": "Validation",
            "Message": "Patient with the same Name and Birthday already exists",
        }
    ]
    注意: 此时, 返回的是List.
    */
    public Object createPatient(NhPatientPayload patientData) {
        try {
            NhTokenResponse token = getToken();
            if (token == null) {
                return null;
            }
            return restClient.post()
                    .uri("/api/external/v1/patients")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(patientData)
                    .retrieve()
                    .body(Object.class);
        } catch (Exception ex) {
            log.error("Create Patient error. Reason {}", ex.getMessage());
        }
        return null;
    }

    // 更新NH系统上已经存在的病人
    /*
    参数patient_data形如:
        {
            "Name": {
            "FirstName": "string",
            "LastName": "string",
            "MiddleName": "string"
            },
            "DateOfBirth": "2026-04-01",
        }
    */
    public Object updatePatient(String patientId, NhPatientPayload patientData) {
        try {
            NhTokenResponse token = getToken();
            if (token == null) {
                return null;
            }
            restClient.put()
                    .uri("/api/external/v1/patients/{id}", patientId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(patientData)
                    .retrieve()
                    .toBodilessEntity();
            return Collections.emptyMap();
        } catch (RestClientResponseException ex) {
            log.error("Update Patient error. Reason {}", ex.getMessage());
            return null;
        } catch (Exception ex) {
            log.error("Update Patient error. Reason {}", ex.getMessage());
            return null;
        }
    }

    // 根据Name和DateOfBirthday查询NH上的病人
    /*
    查询结果为空[]，或者
    [
        {
          "Id": "string",
          "Name": {
            "FullName": "string",
            "First": "string",
            "Middle": "string",
            "Last": "string"
          },
          "DateOfBirthday": "2026-04-01",
        }
    ]
    这里的Id就是update_patient需要的patient_id参数.
    */
    public List<NhPatientSearchItem> searchPatient(String firstName, String lastName, LocalDate dob) {
        try {
            NhTokenResponse token = getToken();
            if (token == null) {
                return null;
            }
            NhPatientSearchResponse data = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/external/v1/patients")
                            .queryParam("fullName", firstName + " " + lastName)
                            .queryParam("dateOfBirth.from", dob)
                            .queryParam("dateOfBirth.to", dob)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.accessToken())
                    .retrieve()
                    .body(NhPatientSearchResponse.class);
            if (data == null || data.items() == null) {
                return Collections.emptyList();
            }
            return data.items();
        } catch (RestClientResponseException ex) {
            return Collections.emptyList();
        } catch (Exception ex) {
            log.error("Search Patient error. Reason {}", ex.getMessage());
            return Collections.emptyList();
        }
    }
}

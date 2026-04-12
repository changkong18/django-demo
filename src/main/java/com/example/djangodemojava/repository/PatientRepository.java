package com.example.djangodemojava.repository;

import com.example.djangodemojava.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}

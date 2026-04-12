package com.example.djangodemojava.repository;

import com.example.djangodemojava.domain.PortalUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortalUserRepository extends JpaRepository<PortalUser, Long> {
}

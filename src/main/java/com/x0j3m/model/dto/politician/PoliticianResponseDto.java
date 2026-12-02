package com.x0j3m.model.dto.politician;

import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record PoliticianResponseDto(
        String id,
        String version,
        String name,
        String surname,
        LocalDate birthDate,
        String constituency,
        String politicalParty,
        String user,
        LocalDateTime modificationDate,
        LocalDateTime creationDate
) {}

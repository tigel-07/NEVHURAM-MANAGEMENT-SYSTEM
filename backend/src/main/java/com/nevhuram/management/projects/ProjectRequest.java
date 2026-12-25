package com.nevhuram.management.projects;

import java.time.LocalDate;
import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
    @NotBlank @Size(max = 64) String projectReference,
    @NotBlank @Size(max = 160) String name,
    @NotNull UUID clientId,
    @NotBlank @Size(max = 500) String siteLocation,
    @NotBlank @Size(max = 5000) String workDescription,
    @NotNull UUID responsibleStaffId,
    LocalDate startDate,
    LocalDate targetCompletionDate,
    @NotNull ProjectStatus status
) { }

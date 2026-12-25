package com.nevhuram.management.clients;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
    @NotBlank @Size(max = 160) String name,
    @NotBlank @Size(max = 64) String phone,
    @Email @Size(max = 254) String email,
    @Size(max = 500) String address,
    @Size(max = 5000) String notes
) { }

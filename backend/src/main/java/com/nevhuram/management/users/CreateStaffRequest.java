package com.nevhuram.management.users;
import jakarta.validation.constraints.*;
public record CreateStaffRequest(
    @NotBlank @Pattern(regexp = "[A-Za-z0-9._-]{3,64}") String username,
    @NotBlank @Size(max = 120) String displayName,
    @NotBlank @Size(min = 12, max = 72) String password
) {
    @Override public String toString() { return "CreateStaffRequest[redacted]"; }
}

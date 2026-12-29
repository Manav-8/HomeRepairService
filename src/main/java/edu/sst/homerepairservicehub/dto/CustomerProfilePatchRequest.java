package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CustomerProfilePatchRequest(
        @Size(max = 120) String name,
        @Email @Size(max = 254) String email,
        @Size(max = 2000) String description,
        Set<@jakarta.validation.constraints.NotBlank @Size(max = 80) String> areaTags) { }

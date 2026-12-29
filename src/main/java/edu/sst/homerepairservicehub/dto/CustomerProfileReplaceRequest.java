package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import edu.sst.homerepairservicehub.validation.TrimmedLength;

import java.util.Set;

public record CustomerProfileReplaceRequest(
        @NotBlank @TrimmedLength(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @TrimmedLength(min = 5, max = 1000) String description,
        @NotNull @Size(max = 10) Set<@NotBlank @TrimmedLength(min = 1, max = 40) String> areaTags) { }

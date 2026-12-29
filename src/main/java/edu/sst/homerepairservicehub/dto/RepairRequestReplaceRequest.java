package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RepairRequestReplaceRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 3000) String description,
        @NotNull Set<@NotBlank @Size(max = 80) String> repairCategoryTags,
        @NotNull @Positive Long ownerId) { }

package edu.sst.homerepairservicehub.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RepairRequestPatchRequest(
        @Size(max = 160) String title,
        @Size(max = 3000) String description,
        Set<@jakarta.validation.constraints.NotBlank @Size(max = 80) String> repairCategoryTags,
        @Positive Long ownerId) { }

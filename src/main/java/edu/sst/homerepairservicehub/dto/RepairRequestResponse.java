package edu.sst.homerepairservicehub.dto;

import java.util.Set;

public record RepairRequestResponse(Long id, String title, String description, Set<String> repairCategoryTags,
                                    Long ownerId, String ownerName) { }

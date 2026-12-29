package edu.sst.homerepairservicehub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import edu.sst.homerepairservicehub.validation.TrimmedLength;

import java.util.Set;

public class RepairRequestPatchRequest {
    @TrimmedLength(min = 2, max = 100)
    private String title;
    @TrimmedLength(min = 5, max = 1000)
    private String description;
    @Size(max = 10)
    private Set<@jakarta.validation.constraints.NotBlank @TrimmedLength(min = 1, max = 40) String> repairCategoryTags;
    @Positive
    private Long ownerId;
    private boolean titleProvided;
    private boolean descriptionProvided;
    private boolean tagsProvided;
    private boolean ownerIdProvided;

    @JsonSetter("title") public void setTitle(String title) { this.titleProvided = true; this.title = title; }
    @JsonSetter("description") public void setDescription(String description) { this.descriptionProvided = true; this.description = description; }
    @JsonSetter("repairCategoryTags") public void setRepairCategoryTags(Set<String> tags) { this.tagsProvided = true; this.repairCategoryTags = tags; }
    @JsonSetter("ownerId") public void setOwnerId(Long ownerId) { this.ownerIdProvided = true; this.ownerId = ownerId; }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Set<String> getRepairCategoryTags() { return repairCategoryTags; }
    public Long getOwnerId() { return ownerId; }
    public boolean hasTitle() { return titleProvided; }
    public boolean hasDescription() { return descriptionProvided; }
    public boolean hasRepairCategoryTags() { return tagsProvided; }
    public boolean hasOwnerId() { return ownerIdProvided; }
}

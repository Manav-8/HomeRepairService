package edu.sst.homerepairservicehub.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import edu.sst.homerepairservicehub.validation.TrimmedLength;

import java.util.Set;

public class CustomerProfilePatchRequest {
    @TrimmedLength(min = 2, max = 100)
    private String name;
    @Email @Size(min = 1, max = 254)
    private String email;
    @TrimmedLength(min = 5, max = 1000)
    private String description;
    @Size(max = 10)
    private Set<@jakarta.validation.constraints.NotBlank @TrimmedLength(min = 1, max = 40) String> areaTags;
    private boolean nameProvided;
    private boolean emailProvided;
    private boolean descriptionProvided;
    private boolean areaTagsProvided;

    @JsonSetter("name") public void setName(String name) { this.nameProvided = true; this.name = name; }
    @JsonSetter("email") public void setEmail(String email) { this.emailProvided = true; this.email = email; }
    @JsonSetter("description") public void setDescription(String description) { this.descriptionProvided = true; this.description = description; }
    @JsonSetter("areaTags") public void setAreaTags(Set<String> areaTags) { this.areaTagsProvided = true; this.areaTags = areaTags; }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDescription() { return description; }
    public Set<String> getAreaTags() { return areaTags; }
    public boolean hasName() { return nameProvided; }
    public boolean hasEmail() { return emailProvided; }
    public boolean hasDescription() { return descriptionProvided; }
    public boolean hasAreaTags() { return areaTagsProvided; }
}

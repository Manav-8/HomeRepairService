package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.exception.ConflictException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.ResourceNotFoundException;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class CustomerProfileService {
    private final CustomerProfileRepository repository;

    public CustomerProfileService(CustomerProfileRepository repository) { this.repository = repository; }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        CustomerProfile profile = new CustomerProfile(request.name().trim(), email,
                request.description().trim(), TagRules.clean(request.areaTags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) { return toResponse(requireProfile(id)); }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = requireProfile(id);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        profile.setName(request.name().trim());
        profile.setEmail(email);
        profile.setDescription(request.description().trim());
        profile.setAreaTags(TagRules.clean(request.areaTags()));
        return toResponse(repository.save(profile));
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = requireProfile(id);
        if (request.name() != null) profile.setName(requireText(request.name(), "name"));
        if (request.email() != null) {
            String email = normalizeEmail(request.email());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.description() != null) profile.setDescription(requireText(request.description(), "description"));
        if (request.areaTags() != null) profile.setAreaTags(TagRules.clean(request.areaTags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(TagRules.searchValue(tag)).stream().map(this::toResponse).toList();
    }

    public CustomerProfile requireProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile " + id + " was not found."));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) throw new ConflictException("Contact email is already in use.");
        });
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getAreaTags()));
    }

    private String normalizeEmail(String email) {
        String normalized = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (normalized.isBlank()) throw new InvalidRequestException("Email must not be blank.");
        return normalized;
    }

    private String requireText(String value, String field) {
        if (value.isBlank()) throw new InvalidRequestException(field + " must not be blank.");
        return value.trim();
    }
}

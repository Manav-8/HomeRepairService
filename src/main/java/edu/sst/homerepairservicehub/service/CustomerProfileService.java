package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePageResponse;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.exception.CustomerProfileNotFoundException;
import edu.sst.homerepairservicehub.exception.DuplicateCustomerProfileEmailException;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
        CustomerProfile profile = new CustomerProfile(
                requiredText(request.name(), "name", 2, 100), email,
                requiredText(request.description(), "description", 5, 1000), TagRules.clean(request.areaTags(), "areaTags"));
        return save(profile);
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse findById(Long id) { return toResponse(requireProfile(id)); }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        CustomerProfile profile = requireProfile(id);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        profile.setName(requiredText(request.name(), "name", 2, 100));
        profile.setEmail(email);
        profile.setDescription(requiredText(request.description(), "description", 5, 1000));
        profile.setAreaTags(TagRules.clean(request.areaTags(), "areaTags"));
        return save(profile);
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        CustomerProfile profile = requireProfile(id);
        if (request.hasName()) profile.setName(requiredText(request.getName(), "name", 2, 100));
        if (request.hasEmail()) {
            String email = normalizeEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.hasDescription()) {
            profile.setDescription(requiredText(request.getDescription(), "description", 5, 1000));
        }
        if (request.hasAreaTags()) profile.setAreaTags(TagRules.clean(request.getAreaTags(), "areaTags"));
        return save(profile);
    }

    @Transactional(readOnly = true)
    public CustomerProfilePageResponse searchByTag(String tag, int page, int size) {
        return toPage(repository.findDistinctByTag(TagRules.searchValue(tag), pageable(page, size)));
    }

    public CustomerProfile requireProfile(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerProfileNotFoundException(id));
    }

    private CustomerProfileResponse save(CustomerProfile profile) {
        try {
            return toResponse(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateCustomerProfileEmailException(profile.getEmail());
        }
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) throw new DuplicateCustomerProfileEmailException(email);
        });
    }

    private CustomerProfilePageResponse toPage(Page<CustomerProfile> page) {
        List<CustomerProfileResponse> content = page.getContent().stream().map(this::toResponse).toList();
        return new CustomerProfilePageResponse(content, page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(profile.getId(), profile.getName(), profile.getEmail(),
                profile.getDescription(), Set.copyOf(profile.getAreaTags()));
    }

    private String normalizeEmail(String email) {
        if (email == null) throw new InvalidRequestException("email", "email is required and cannot be null.");
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > 254 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new InvalidRequestException("email", "email must be a valid email address of at most 254 characters.");
        }
        return normalized;
    }

    private String requiredText(String value, String field, int min, int max) {
        if (value == null) throw new InvalidRequestException(field, field + " is required and cannot be null.");
        String cleaned = value.trim();
        if (cleaned.length() < min || cleaned.length() > max) {
            throw new InvalidRequestException(field,
                    field + " must contain " + min + " to " + max + " characters after trimming.");
        }
        return cleaned;
    }

    private Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}

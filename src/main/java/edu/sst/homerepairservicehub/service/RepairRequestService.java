package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.ResourceNotFoundException;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class RepairRequestService {
    private final RepairRequestRepository repository;
    private final CustomerProfileService customerProfileService;

    public RepairRequestService(RepairRequestRepository repository, CustomerProfileService customerProfileService) {
        this.repository = repository;
        this.customerProfileService = customerProfileService;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        CustomerProfile owner = customerProfileService.requireProfile(request.ownerId());
        RepairRequest repairRequest = new RepairRequest(request.title().trim(), request.description().trim(),
                TagRules.clean(request.repairCategoryTags()), owner);
        return toResponse(repository.save(repairRequest));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) { return toResponse(requireRequest(id)); }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest repairRequest = requireRequest(id);
        CustomerProfile owner = customerProfileService.requireProfile(request.ownerId());
        repairRequest.setTitle(request.title().trim());
        repairRequest.setDescription(request.description().trim());
        repairRequest.setRepairCategoryTags(TagRules.clean(request.repairCategoryTags()));
        repairRequest.setOwner(owner);
        return toResponse(repository.save(repairRequest));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest repairRequest = requireRequest(id);
        if (request.title() != null) repairRequest.setTitle(requireText(request.title(), "title"));
        if (request.description() != null) repairRequest.setDescription(requireText(request.description(), "description"));
        if (request.repairCategoryTags() != null) {
            repairRequest.setRepairCategoryTags(TagRules.clean(request.repairCategoryTags()));
        }
        if (request.ownerId() != null) repairRequest.setOwner(customerProfileService.requireProfile(request.ownerId()));
        return toResponse(repository.save(repairRequest));
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(TagRules.searchValue(tag)).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        customerProfileService.requireProfile(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private RepairRequest requireRequest(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Repair request " + id + " was not found."));
    }

    private RepairRequestResponse toResponse(RepairRequest request) {
        return new RepairRequestResponse(request.getId(), request.getTitle(), request.getDescription(),
                Set.copyOf(request.getRepairCategoryTags()), request.getOwner().getId(), request.getOwner().getName());
    }

    private String requireText(String value, String field) {
        if (value.isBlank()) throw new InvalidRequestException(field + " must not be blank.");
        return value.trim();
    }
}

package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPageResponse;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.exception.InvalidRequestException;
import edu.sst.homerepairservicehub.exception.RepairRequestNotFoundException;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
        RepairRequest repairRequest = new RepairRequest(
                requiredText(request.title(), "title", 2, 100),
                requiredText(request.description(), "description", 5, 1000),
                TagRules.clean(request.repairCategoryTags(), "repairCategoryTags"), owner);
        return toResponse(repository.saveAndFlush(repairRequest));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findAll(int page, int size) {
        return toPage(repository.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public RepairRequestResponse findById(Long id) { return toResponse(requireRequest(id)); }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        RepairRequest repairRequest = requireRequest(id);
        CustomerProfile owner = customerProfileService.requireProfile(request.ownerId());
        repairRequest.setTitle(requiredText(request.title(), "title", 2, 100));
        repairRequest.setDescription(requiredText(request.description(), "description", 5, 1000));
        repairRequest.setRepairCategoryTags(TagRules.clean(request.repairCategoryTags(), "repairCategoryTags"));
        repairRequest.setOwner(owner);
        return toResponse(repository.saveAndFlush(repairRequest));
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        RepairRequest repairRequest = requireRequest(id);
        if (request.hasTitle()) repairRequest.setTitle(requiredText(request.getTitle(), "title", 2, 100));
        if (request.hasDescription()) {
            repairRequest.setDescription(requiredText(request.getDescription(), "description", 5, 1000));
        }
        if (request.hasRepairCategoryTags()) {
            repairRequest.setRepairCategoryTags(TagRules.clean(request.getRepairCategoryTags(), "repairCategoryTags"));
        }
        if (request.hasOwnerId()) {
            Long ownerId = request.getOwnerId();
            if (ownerId == null || ownerId <= 0) {
                throw new InvalidRequestException("ownerId", "ownerId must be a positive integer.");
            }
            repairRequest.setOwner(customerProfileService.requireProfile(ownerId));
        }
        return toResponse(repository.saveAndFlush(repairRequest));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse searchByTag(String tag, int page, int size) {
        return toPage(repository.findDistinctByTag(TagRules.searchValue(tag), pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public RepairRequestPageResponse findByOwnerId(Long ownerId, int page, int size) {
        customerProfileService.requireProfile(ownerId);
        return toPage(repository.findByOwner_Id(ownerId, pageable(page, size)));
    }

    private RepairRequest requireRequest(Long id) {
        return repository.findById(id).orElseThrow(() -> new RepairRequestNotFoundException(id));
    }

    private RepairRequestPageResponse toPage(Page<RepairRequest> page) {
        List<RepairRequestResponse> content = page.getContent().stream().map(this::toResponse).toList();
        return new RepairRequestPageResponse(content, page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    private RepairRequestResponse toResponse(RepairRequest request) {
        return new RepairRequestResponse(request.getId(), request.getTitle(), request.getDescription(),
                Set.copyOf(request.getRepairCategoryTags()), request.getOwner().getId(), request.getOwner().getName());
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

package com.civicsphere.api.controller;

import com.civicsphere.api.dto.AssignmentRequest;
import com.civicsphere.api.dto.FeedbackRequest;
import com.civicsphere.api.dto.ServiceRequestCreateRequest;
import com.civicsphere.api.dto.StatusUpdateRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.MunicipalServiceRequest;
import com.civicsphere.domain.RequestAttachment;
import com.civicsphere.domain.RequestStatus;
import com.civicsphere.repository.RequestAttachmentRepository;
import com.civicsphere.security.UserPrincipal;
import com.civicsphere.service.AuditService;
import com.civicsphere.service.ServiceRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/service-requests")
@RequiredArgsConstructor
public class ServiceRequestController {
    private final ServiceRequestService service;
    private final RequestAttachmentRepository attachmentRepository;
    private final AuditService auditService;
    @Value("${civicsphere.uploads.dir:./uploads}") private String uploadDir;

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "application/pdf");

    @GetMapping
    public Page<MunicipalServiceRequest> search(@RequestParam(required = false) RequestStatus status,
                                                @RequestParam(required = false) Long categoryId,
                                                @RequestParam(required = false) Long departmentId,
                                                @RequestParam(required = false) Instant from,
                                                @RequestParam(required = false) Instant to,
                                                Pageable pageable) {
        return service.search(status, categoryId, departmentId, from, to, pageable);
    }

    @GetMapping("/mine")
    public Page<MunicipalServiceRequest> mine(Pageable pageable, Authentication auth) {
        return service.findByCitizen(citizenId(auth), pageable);
    }

    @GetMapping("/{id}")
    public MunicipalServiceRequest one(@PathVariable Long id, Authentication auth) {
        return service.findById(id, auth);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MunicipalServiceRequest create(@Valid @RequestBody ServiceRequestCreateRequest request, Authentication auth) {
        return service.create(request, auth, null, null, null);
    }

    @PostMapping(value = "/with-photo", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public MunicipalServiceRequest createWithPhoto(
            @Valid @RequestPart("request") ServiceRequestCreateRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            Authentication auth) throws IOException {
        MunicipalServiceRequest saved = service.create(request, auth, null, null, null);
        if (photo != null && !photo.isEmpty()) {
            storeAttachment(saved.getId(), photo, auth);
        }
        return saved;
    }

    @PostMapping("/{id}/attachments")
    @ResponseStatus(HttpStatus.CREATED)
    public RequestAttachment upload(@PathVariable Long id, @RequestParam("file") MultipartFile file, Authentication auth) throws IOException {
        service.findById(id, auth);
        return storeAttachment(id, file, auth);
    }

    @GetMapping("/{id}/attachments")
    public List<RequestAttachment> attachments(@PathVariable Long id, Authentication auth) {
        service.findById(id, auth);
        return attachmentRepository.findByRequestId(id);
    }

    @PostMapping("/{id}/register")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN','MUNICIPAL_OFFICER','DEPARTMENT_MANAGER')")
    public MunicipalServiceRequest register(@PathVariable Long id, Authentication auth) {
        return service.register(id, auth);
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN','MUNICIPAL_OFFICER','DEPARTMENT_MANAGER')")
    public MunicipalServiceRequest assign(@PathVariable Long id, @Valid @RequestBody AssignmentRequest request, Authentication auth) {
        return service.assign(id, request, auth);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CITY_ADMIN','MUNICIPAL_OFFICER','DEPARTMENT_MANAGER','FIELD_ENGINEER','MAINTENANCE_WORKER')")
    public MunicipalServiceRequest status(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request, Authentication auth) {
        return service.updateStatus(id, request, auth);
    }

    @PostMapping("/{id}/feedback")
    public void feedback(@PathVariable Long id, @Valid @RequestBody FeedbackRequest request, Authentication auth) {
        service.addFeedback(id, request, auth);
    }

    private RequestAttachment storeAttachment(Long requestId, MultipartFile file, Authentication auth) throws IOException {
        if (file.getSize() > 10L * 1024 * 1024) {
            throw ApiException.badRequest("File exceeds 10 MB limit");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw ApiException.badRequest("Unsupported file type");
        }
        String original = file.getOriginalFilename() == null ? "attachment" : file.getOriginalFilename();
        String safeName = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String stored = UUID.randomUUID() + "_" + safeName;
        Path dir = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Path target = dir.resolve(stored).normalize();
        if (!target.startsWith(dir)) {
            throw ApiException.badRequest("Invalid storage path");
        }
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        RequestAttachment attachment = new RequestAttachment();
        attachment.setRequest(service.getAny(requestId));
        attachment.setFileName(safeName);
        attachment.setContentType(contentType);
        attachment.setFileSize(file.getSize());
        attachment.setStoragePath(target.toString());
        attachment.setUploadedBy(auth.getName());
        RequestAttachment saved = attachmentRepository.save(attachment);
        auditService.log(auth.getName(), "UPLOAD_ATTACHMENT", "REQUEST_ATTACHMENT", saved.getId().toString());
        return saved;
    }

    private Long citizenId(Authentication auth) {
        if (auth.getPrincipal() instanceof UserPrincipal principal && principal.getCitizenId() != null) {
            return principal.getCitizenId();
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "Citizen profile required");
    }
}

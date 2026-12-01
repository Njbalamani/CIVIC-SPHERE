package com.civicsphere.service;

import com.civicsphere.api.dto.AssignmentRequest;
import com.civicsphere.api.dto.FeedbackRequest;
import com.civicsphere.api.dto.ServiceRequestCreateRequest;
import com.civicsphere.api.dto.StatusUpdateRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.*;
import com.civicsphere.event.RequestStatusEvent;
import com.civicsphere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceRequestService {
    private final MunicipalServiceRequestRepository requestRepository;
    private final CitizenRepository citizenRepository;
    private final RequestCategoryRepository categoryRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final RequestAssignmentRepository assignmentRepository;
    private final RequestFeedbackRepository feedbackRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher events;

    private static final Set<RequestStatus> OPEN_STATUSES = Set.of(
            RequestStatus.SUBMITTED, RequestStatus.REGISTERED, RequestStatus.ASSIGNED,
            RequestStatus.UNDER_INVESTIGATION, RequestStatus.IN_PROGRESS);

    public Page<MunicipalServiceRequest> search(RequestStatus status, Long categoryId, Long departmentId,
                                                Instant from, Instant to, Pageable pageable) {
        return requestRepository.search(status, categoryId, departmentId, from, to, pageable);
    }

    public Page<MunicipalServiceRequest> findByCitizen(Long citizenId, Pageable pageable) {
        return requestRepository.findByCitizenId(citizenId, pageable);
    }

    public MunicipalServiceRequest findById(Long id, Authentication auth) {
        MunicipalServiceRequest request = requestRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Service request not found"));
        enforceVisibility(request, auth);
        return request;
    }

    @Transactional
    public MunicipalServiceRequest create(ServiceRequestCreateRequest dto, Authentication auth, byte[] attachment, String attachmentName, String contentType) {
        Citizen citizen = citizenRepository.findById(authCitizenId(auth))
                .orElseThrow(() -> ApiException.notFound("Citizen profile not found"));
        RequestCategory category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> ApiException.notFound("Request category not found"));
        MunicipalServiceRequest request = new MunicipalServiceRequest();
        request.setRequestNumber(generateRequestNumber());
        request.setCitizen(citizen);
        request.setCategory(category);
        request.setDepartment(category.getDepartment());
        request.setTitle(dto.title());
        request.setDescription(dto.description());
        request.setStatus(RequestStatus.SUBMITTED);
        request.setPriority(parsePriority(dto.priority()));
        request.setLatitude(dto.latitude());
        request.setLongitude(dto.longitude());
        MunicipalServiceRequest saved = requestRepository.save(request);
        auditService.log(auth.getName(), "SUBMIT_REQUEST", "SERVICE_REQUEST", saved.getId().toString());
        notificationService.createForCitizen(citizen.getId(), "Request submitted", "Request " + saved.getRequestNumber() + " was submitted.", "IN_APP");
        events.publishEvent(new RequestStatusEvent(saved.getId(), saved.getRequestNumber(), saved.getStatus().name(), citizen.getId()));
        return saved;
    }

    @Transactional
    public MunicipalServiceRequest register(Long id, Authentication auth) {
        MunicipalServiceRequest request = getAny(id);
        requireTransition(request.getStatus(), RequestStatus.REGISTERED);
        request.setStatus(RequestStatus.REGISTERED);
        MunicipalServiceRequest saved = requestRepository.save(request);
        auditService.log(auth.getName(), "REGISTER_REQUEST", "SERVICE_REQUEST", id.toString());
        events.publishEvent(new RequestStatusEvent(id, saved.getRequestNumber(), saved.getStatus().name(), saved.getCitizen().getId()));
        return saved;
    }

    @Transactional
    public MunicipalServiceRequest assign(Long id, AssignmentRequest dto, Authentication auth) {
        MunicipalServiceRequest request = getAny(id);
        User user = userRepository.findById(dto.userId()).orElseThrow(() -> ApiException.notFound("User not found"));
        if (!user.isActive()) {
            throw ApiException.badRequest("Cannot assign request to inactive user");
        }
        RequestAssignment assignment = new RequestAssignment();
        assignment.setRequest(request);
        assignment.setUser(user);
        assignment.setAssignedBy(auth.getName());
        assignment.setNotes(dto.notes());
        assignmentRepository.save(assignment);
        request.setAssignedUser(user);
        request.setDepartment(user.getDepartment() == null ? request.getDepartment() : user.getDepartment());
        if (request.getStatus() == RequestStatus.SUBMITTED || request.getStatus() == RequestStatus.REGISTERED) {
            request.setStatus(RequestStatus.ASSIGNED);
        }
        MunicipalServiceRequest saved = requestRepository.save(request);
        auditService.log(auth.getName(), "ASSIGN_REQUEST", "SERVICE_REQUEST", id.toString());
        notificationService.createForUser(user.getId(), "Request assigned", "Request " + saved.getRequestNumber() + " was assigned to you.", "IN_APP");
        events.publishEvent(new RequestStatusEvent(id, saved.getRequestNumber(), saved.getStatus().name(), saved.getCitizen().getId()));
        return saved;
    }

    @Transactional
    public MunicipalServiceRequest updateStatus(Long id, StatusUpdateRequest dto, Authentication auth) {
        MunicipalServiceRequest request = getAny(id);
        RequestStatus target = parseStatus(dto.status());
        requireTransition(request.getStatus(), target);
        if (target == RequestStatus.REJECTED && (dto.notes() == null || dto.notes().isBlank())) {
            throw ApiException.badRequest("Rejection reason is required");
        }
        if (target == RequestStatus.RESOLVED && (dto.details() == null || dto.details().isBlank())) {
            throw ApiException.badRequest("Resolution details are required");
        }
        request.setStatus(target);
        if (dto.notes() != null && !dto.notes().isBlank()) {
            request.setInvestigationNotes(dto.notes());
        }
        if (target == RequestStatus.RESOLVED) {
            request.setResolutionDetails(dto.details());
            request.setResolvedAt(Instant.now());
        }
        if (target == RequestStatus.REJECTED) {
            request.setRejectedReason(dto.notes());
        }
        if (target == RequestStatus.CLOSED) {
            request.setClosedAt(Instant.now());
        }
        MunicipalServiceRequest saved = requestRepository.save(request);
        auditService.log(auth.getName(), "UPDATE_REQUEST_STATUS", "SERVICE_REQUEST", id + ":" + target);
        notificationService.createForCitizen(request.getCitizen().getId(), "Request status updated",
                "Request " + request.getRequestNumber() + " is now " + target.name(), "IN_APP");
        events.publishEvent(new RequestStatusEvent(id, saved.getRequestNumber(), saved.getStatus().name(), saved.getCitizen().getId()));
        return saved;
    }

    @Transactional
    public void addFeedback(Long id, FeedbackRequest dto, Authentication auth) {
        MunicipalServiceRequest request = findById(id, auth);
        if (!(request.getStatus() == RequestStatus.RESOLVED || request.getStatus() == RequestStatus.CLOSED)) {
            throw ApiException.badRequest("Feedback is only available for resolved or closed requests");
        }
        if (feedbackRepository.findByRequestId(id).isPresent()) {
            throw ApiException.conflict("Feedback already submitted");
        }
        RequestFeedback feedback = new RequestFeedback();
        feedback.setRequest(request);
        feedback.setCitizen(request.getCitizen());
        feedback.setRating(dto.rating());
        feedback.setComment(dto.comment());
        feedbackRepository.save(feedback);
        auditService.log(auth.getName(), "ADD_FEEDBACK", "SERVICE_REQUEST", id.toString());
    }

    public MunicipalServiceRequest getAny(Long id) {
        return requestRepository.findById(id).orElseThrow(() -> ApiException.notFound("Service request not found"));
    }

    private Long authCitizenId(Authentication auth) {
        if (auth.getPrincipal() instanceof com.civicsphere.security.UserPrincipal principal && principal.getCitizenId() != null) {
            return principal.getCitizenId();
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "Citizen profile required");
    }

    private void enforceVisibility(MunicipalServiceRequest request, Authentication auth) {
        if (auth == null || auth.getPrincipal() instanceof String) return;
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CITIZEN"))) {
            Long citizenId = authCitizenId(auth);
            if (!request.getCitizen().getId().equals(citizenId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Citizens may access only their own records");
            }
        }
    }

    private void requireTransition(RequestStatus current, RequestStatus target) {
        boolean valid = switch (current) {
            case SUBMITTED -> target == RequestStatus.REGISTERED || target == RequestStatus.REJECTED;
            case REGISTERED -> target == RequestStatus.ASSIGNED || target == RequestStatus.REJECTED;
            case ASSIGNED -> target == RequestStatus.UNDER_INVESTIGATION || target == RequestStatus.IN_PROGRESS || target == RequestStatus.REJECTED;
            case UNDER_INVESTIGATION -> target == RequestStatus.IN_PROGRESS || target == RequestStatus.REJECTED;
            case IN_PROGRESS -> target == RequestStatus.RESOLVED || target == RequestStatus.REJECTED;
            case RESOLVED -> target == RequestStatus.CLOSED;
            case REJECTED, CLOSED -> false;
        };
        if (!valid) {
            throw ApiException.badRequest("Invalid status transition from " + current + " to " + target);
        }
    }

    private RequestStatus parseStatus(String status) {
        try {
            return RequestStatus.valueOf(status.toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw ApiException.badRequest("Unknown request status");
        }
    }

    private Priority parsePriority(String priority) {
        if (priority == null || priority.isBlank()) return Priority.NORMAL;
        try {
            return Priority.valueOf(priority.toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw ApiException.badRequest("Unknown priority");
        }
    }

    private String generateRequestNumber() {
        return "SR-" + java.time.Year.now() + "-" + String.format(Locale.ROOT, "%05d", requestRepository.count() + 1);
    }
}

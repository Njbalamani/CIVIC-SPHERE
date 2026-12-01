package com.civicsphere.service;

import com.civicsphere.api.dto.ServiceRequestCreateRequest;
import com.civicsphere.api.dto.StatusUpdateRequest;
import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.*;
import com.civicsphere.event.RequestStatusEvent;
import com.civicsphere.repository.*;
import com.civicsphere.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceRequestServiceTest {
    @Mock MunicipalServiceRequestRepository requestRepository;
    @Mock CitizenRepository citizenRepository;
    @Mock RequestCategoryRepository categoryRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock UserRepository userRepository;
    @Mock RequestAssignmentRepository assignmentRepository;
    @Mock RequestFeedbackRepository feedbackRepository;
    @Mock AuditService auditService;
    @Mock NotificationService notificationService;
    @Mock ApplicationEventPublisher events;
    ServiceRequestService service;

    @BeforeEach
    void setUp() {
        service = new ServiceRequestService(requestRepository, citizenRepository, categoryRepository, departmentRepository,
                userRepository, assignmentRepository, feedbackRepository, auditService, notificationService, events);
    }

    private Authentication citizenAuth(Long id) {
        UserPrincipal principal = new UserPrincipal(1L, "citizen", "hash", "CITIZEN", id, null, true);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    void submitsRequestWithGeneratedNumberAndSubmittedStatus() {
        Citizen citizen = new Citizen(); citizen.setId(1L);
        RequestCategory category = new RequestCategory(); category.setId(1L);
        when(citizenRepository.findById(1L)).thenReturn(Optional.of(citizen));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(requestRepository.count()).thenReturn(0L);
        when(requestRepository.save(any())).thenAnswer(inv -> { MunicipalServiceRequest r = inv.getArgument(0); r.setId(1L); return r; });

        MunicipalServiceRequest result = service.create(new ServiceRequestCreateRequest(1L, "Pothole", "Deep pothole", 37.7, -122.4, "HIGH"),
                citizenAuth(1L), null, null, null);

        assertThat(result.getRequestNumber()).startsWith("SR-");
        assertThat(result.getStatus()).isEqualTo(RequestStatus.SUBMITTED);
        assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
        verify(events).publishEvent(any(RequestStatusEvent.class));
    }

    @Test
    void rejectsInvalidStatusTransition() {
        MunicipalServiceRequest request = new MunicipalServiceRequest();
        request.setId(2L);
        request.setStatus(RequestStatus.SUBMITTED);
        Citizen citizen = new Citizen(); citizen.setId(1L); request.setCitizen(citizen);
        when(requestRepository.findById(2L)).thenReturn(Optional.of(request));
        Authentication officer = new UsernamePasswordAuthenticationToken("officer", null);

        assertThatThrownBy(() -> service.updateStatus(2L, new StatusUpdateRequest("RESOLVED", "", "done"), officer))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    void citizenCannotReadAnotherCitizensRequest() {
        Citizen owner = new Citizen(); owner.setId(2L);
        MunicipalServiceRequest request = new MunicipalServiceRequest(); request.setCitizen(owner);
        when(requestRepository.findById(3L)).thenReturn(Optional.of(request));
        assertThatThrownBy(() -> service.findById(3L, citizenAuth(1L)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("own records");
    }
}

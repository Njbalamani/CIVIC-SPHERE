package com.civicsphere.service;

import com.civicsphere.api.dto.StatusUpdateRequest;
import com.civicsphere.domain.*;
import com.civicsphere.event.RequestStatusEvent;
import com.civicsphere.repository.*;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MaintenanceWorkflowTest {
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

    @Test
    void allowsFullMaintenanceWorkflowTransitions() {
        MunicipalServiceRequest request = new MunicipalServiceRequest();
        request.setId(10L);
        request.setStatus(RequestStatus.SUBMITTED);
        Citizen citizen = new Citizen(); citizen.setId(1L); request.setCitizen(citizen);
        when(requestRepository.findById(10L)).thenReturn(Optional.of(request));
        when(requestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Authentication officer = new UsernamePasswordAuthenticationToken("officer", null);

        service.updateStatus(10L, new StatusUpdateRequest("REGISTERED", "", ""), officer);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.REGISTERED);
        service.updateStatus(10L, new StatusUpdateRequest("ASSIGNED", "", ""), officer);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.ASSIGNED);
        service.updateStatus(10L, new StatusUpdateRequest("UNDER_INVESTIGATION", "", ""), officer);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.UNDER_INVESTIGATION);
        service.updateStatus(10L, new StatusUpdateRequest("IN_PROGRESS", "", ""), officer);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.IN_PROGRESS);
        service.updateStatus(10L, new StatusUpdateRequest("RESOLVED", "Fixed", "Pothole filled"), officer);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.RESOLVED);
        service.updateStatus(10L, new StatusUpdateRequest("CLOSED", "", ""), officer);
        assertThat(request.getStatus()).isEqualTo(RequestStatus.CLOSED);

        verify(events, atLeast(6)).publishEvent(any(RequestStatusEvent.class));
        verify(auditService, atLeast(6)).log(eq("officer"), eq("UPDATE_REQUEST_STATUS"), eq("SERVICE_REQUEST"), anyString());
    }
}

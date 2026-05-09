package edu.cit.montejo.collabmatch.features.projects.application;

import edu.cit.montejo.collabmatch.features.projects.domain.JoinRequest;
import edu.cit.montejo.collabmatch.features.projects.domain.Project;
import edu.cit.montejo.collabmatch.features.projects.dto.CreateJoinRequest;
import edu.cit.montejo.collabmatch.features.projects.dto.CreateProjectRequest;
import edu.cit.montejo.collabmatch.features.projects.dto.JoinRequestResponse;
import edu.cit.montejo.collabmatch.features.projects.dto.ProjectResponse;
import edu.cit.montejo.collabmatch.features.projects.repository.JoinRequestRepository;
import edu.cit.montejo.collabmatch.features.projects.repository.ProjectRepository;
import edu.cit.montejo.collabmatch.features.users.domain.User;
import edu.cit.montejo.collabmatch.shared.exception.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private JoinRequestRepository joinRequestRepository;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, joinRequestRepository);
    }

    @Test
    void createProjectTrimsInputAndMarksOwner() {
        User owner = user(1L, "owner@example.com", "Owner", "User");
        CreateProjectRequest request = new CreateProjectRequest();
        request.setTitle("  Campus Planner  ");
        request.setDescription("  Shared student planning board  ");
        request.setCategory("  Productivity  ");
        request.setRolesNeeded("  React, Java  ");
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> {
            Project project = invocation.getArgument(0);
            ReflectionTestUtils.setField(project, "id", 10L);
            ReflectionTestUtils.setField(project, "createdAt", Instant.now());
            return project;
        });

        ProjectResponse response = projectService.createProject(owner, request);

        assertThat(response.getTitle()).isEqualTo("Campus Planner");
        assertThat(response.getCategory()).isEqualTo("Productivity");
        assertThat(response.isOwner()).isTrue();

        ArgumentCaptor<Project> projectCaptor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(projectCaptor.capture());
        assertThat(projectCaptor.getValue().getRolesNeeded()).isEqualTo("React, Java");
    }

    @Test
    void requestToJoinCreatesPendingJoinRequest() {
        User owner = user(1L, "owner@example.com", "Owner", "User");
        User requester = user(2L, "joiner@example.com", "Joiner", "User");
        Project project = project(owner, 20L);
        CreateJoinRequest request = new CreateJoinRequest();
        request.setMessage("  I can help with testing.  ");
        when(projectRepository.findById(20L)).thenReturn(Optional.of(project));
        when(joinRequestRepository.existsByProjectIdAndRequesterId(20L, 2L)).thenReturn(false);
        when(joinRequestRepository.save(any(JoinRequest.class))).thenAnswer(invocation -> {
            JoinRequest joinRequest = invocation.getArgument(0);
            ReflectionTestUtils.setField(joinRequest, "id", 30L);
            ReflectionTestUtils.setField(joinRequest, "createdAt", Instant.now());
            return joinRequest;
        });

        JoinRequestResponse response = projectService.requestToJoin(requester, 20L, request);

        assertThat(response.getStatus()).isEqualTo("PENDING");
        assertThat(response.getMessage()).isEqualTo("I can help with testing.");
        assertThat(response.getProjectId()).isEqualTo(20L);
        assertThat(response.getRequesterId()).isEqualTo(2L);
    }

    @Test
    void requestToJoinRejectsDuplicateRequest() {
        User owner = user(1L, "owner@example.com", "Owner", "User");
        User requester = user(2L, "joiner@example.com", "Joiner", "User");
        Project project = project(owner, 20L);
        when(projectRepository.findById(20L)).thenReturn(Optional.of(project));
        when(joinRequestRepository.existsByProjectIdAndRequesterId(20L, 2L)).thenReturn(true);

        assertThatThrownBy(() -> projectService.requestToJoin(requester, 20L, new CreateJoinRequest()))
                .isInstanceOf(ConflictException.class)
                .hasMessage("You already applied to this project");
    }

    private static User user(Long id, String email, String firstName, String lastName) {
        User user = new User(
                firstName.toLowerCase() + "." + lastName.toLowerCase(),
                email,
                firstName,
                lastName,
                "USER",
                "hash",
                Instant.now()
        );
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private static Project project(User owner, Long id) {
        Project project = new Project(owner, "Title", "Description", "Category", "Java", "OPEN");
        ReflectionTestUtils.setField(project, "id", id);
        ReflectionTestUtils.setField(project, "createdAt", Instant.now());
        return project;
    }
}

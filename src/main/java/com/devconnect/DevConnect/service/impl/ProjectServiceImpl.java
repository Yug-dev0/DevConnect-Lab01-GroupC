package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAllWithOwner().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findByIdWithOwner(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectId", projectId));
        return ProjectResponseDTO.from(project);
    }

    @Override
    public List<ProjectResponseDTO> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        return projectRepository.findDistinctBySkill(skill.trim()).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByProjectOwner_Id(developerId).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findOwner(request.getOwnerId());
        String title = request.getProjectTitle().trim();

        if (projectRepository.findByProjectTitleIgnoreCaseAndProjectOwner_Id(title, owner.getId()).isPresent()) {
            throw new DuplicateResourceException("Project", "projectTitle", title);
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(request.getProjectDescription().trim());
        project.setProjectOwner(owner);
        List<String> normalizedSkills = normalizeSkills(request.getSkills());
        project.setSkills(normalizedSkills);
        project.setTechStack(resolveSkillEntities(normalizedSkills));
        project.setGitHubUrl(trimToNull(request.getGitHubUrl()));
        project.setMemberIds(normalizeMemberIds(request.getMemberIds()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, ReplaceProjectRequestDTO request) {
        Project project = projectRepository.findByIdWithOwner(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectId", projectId));
        Developer owner = findOwner(request.getOwnerId());
        String title = request.getProjectTitle().trim();

        ensureTitleAvailableForOwner(title, owner.getId(), projectId);

        project.setProjectTitle(title);
        project.setProjectDescription(request.getProjectDescription().trim());
        project.setProjectOwner(owner);
        List<String> normalizedSkills = normalizeSkills(request.getSkills());
        project.setSkills(normalizedSkills);
        project.setTechStack(resolveSkillEntities(normalizedSkills));
        project.setGitHubUrl(trimToNull(request.getGitHubUrl()));
        project.setMemberIds(normalizeMemberIds(request.getMemberIds()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = projectRepository.findByIdWithOwner(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "projectId", projectId));

        String nextTitle = project.getProjectTitle();
        Developer nextOwner = project.getProjectOwner();

        if (request.isProjectTitleProvided()) {
            nextTitle = requireNonBlank(request.getProjectTitle(), "projectTitle", 2, 150);
        }
        if (request.isProjectDescriptionProvided()) {
            project.setProjectDescription(requireNonBlank(request.getProjectDescription(), "projectDescription", 1, 2000));
        }
        if (request.isOwnerIdProvided()) {
            if (request.getOwnerId() == null || request.getOwnerId() <= 0) {
                throw new BadRequestException("ownerId must be a positive integer");
            }
            nextOwner = findOwner(request.getOwnerId());
        }

        if (request.isProjectTitleProvided() || request.isOwnerIdProvided()) {
            ensureTitleAvailableForOwner(nextTitle, nextOwner.getId(), projectId);
            project.setProjectTitle(nextTitle);
            project.setProjectOwner(nextOwner);
        }

        if (request.isSkillsProvided()) {
            if (request.getSkills() == null) {
                throw new BadRequestException("skills must not be null; pass [] to clear skills");
            }
            List<String> normalizedSkills = normalizeSkills(request.getSkills());
            project.setSkills(normalizedSkills);
            project.setTechStack(resolveSkillEntities(normalizedSkills));
        }
        if (request.isGitHubUrlProvided()) {
            String url = trimToNull(request.getGitHubUrl());
            if (url != null && url.length() > 255) {
                throw new BadRequestException("gitHubUrl must not exceed 255 characters");
            }
            project.setGitHubUrl(url);
        }
        if (request.isMemberIdsProvided()) {
            if (request.getMemberIds() == null) {
                throw new BadRequestException("memberIds must not be null; pass [] to clear memberIds");
            }
            project.setMemberIds(normalizeMemberIds(request.getMemberIds()));
        }

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    private Developer findOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }

    private void ensureTitleAvailableForOwner(String title, Long ownerId, Long currentProjectId) {
        projectRepository.findByProjectTitleIgnoreCaseAndProjectOwner_Id(title, ownerId)
                .filter(existing -> !existing.getProjectId().equals(currentProjectId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Project", "projectTitle", title);
                });
    }

    private List<String> normalizeSkills(List<String> rawSkills) {
        if (rawSkills == null || rawSkills.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String s : rawSkills) {
            if (s == null || s.isBlank()) {
                throw new BadRequestException("Skill entries must not be blank");
            }
            String trimmed = s.trim();
            unique.putIfAbsent(trimmed.toLowerCase(), trimmed);
        }
        return new ArrayList<>(unique.values());
    }

    private List<Skill> resolveSkillEntities(List<String> skillNames) {
        List<Skill> entities = new ArrayList<>();
        for (String name : skillNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> {
                        Skill created = new Skill();
                        created.setName(name);
                        return skillRepository.save(created);
                    });
            entities.add(skill);
        }
        return entities;
    }

    private List<Long> normalizeMemberIds(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> unique = new LinkedHashSet<>();
        for (Long id : memberIds) {
            if (id == null || id <= 0) {
                throw new BadRequestException("memberIds must contain positive developer IDs");
            }
            unique.add(id);
        }
        return new ArrayList<>(unique);
    }

    private String requireNonBlank(String value, String fieldName, int minLen, int maxLen) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " is required and must not be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLen || trimmed.length() > maxLen) {
            throw new BadRequestException(fieldName + " must be between " + minLen + " and " + maxLen + " characters");
        }
        return trimmed;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

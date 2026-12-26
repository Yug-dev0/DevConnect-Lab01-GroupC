package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private List<String> skills;
    private Long ownerId;
    private String ownerName;
    private String gitHubUrl;
    private List<Long> memberIds;
    private LocalDateTime projectCreatedAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setProjectTitle(project.getProjectTitle());
        dto.setProjectDescription(project.getProjectDescription());
        dto.setSkills(project.getSkills() != null ? List.copyOf(project.getSkills()) : List.of());
        if (project.getProjectOwner() != null) {
            dto.setOwnerId(project.getProjectOwner().getId());
            dto.setOwnerName(project.getProjectOwner().getName());
        }
        dto.setGitHubUrl(project.getGitHubUrl());
        dto.setMemberIds(project.getMemberIds() != null ? List.copyOf(project.getMemberIds()) : List.of());
        dto.setProjectCreatedAt(project.getProjectCreatedAt());
        return dto;
    }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getGitHubUrl() { return gitHubUrl; }
    public void setGitHubUrl(String gitHubUrl) { this.gitHubUrl = gitHubUrl; }

    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds; }

    public LocalDateTime getProjectCreatedAt() { return projectCreatedAt; }
    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) { this.projectCreatedAt = projectCreatedAt; }
}

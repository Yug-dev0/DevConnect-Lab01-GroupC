package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial update DTO for Project.
 * Omitted fields remain unchanged.
 * Explicit null on required fields (projectTitle, projectDescription, ownerId) is rejected with 400 Bad Request;
 * explicit null on gitHubUrl clears it; skills/memberIds can be updated or cleared with [].
 */
public class PatchProjectRequestDTO {

    private String projectTitle;
    private String projectDescription;
    private Long ownerId;
    private List<String> skills;
    private String gitHubUrl;
    private List<Long> memberIds;

    @JsonIgnore
    private boolean projectTitleProvided;
    @JsonIgnore
    private boolean projectDescriptionProvided;
    @JsonIgnore
    private boolean ownerIdProvided;
    @JsonIgnore
    private boolean skillsProvided;
    @JsonIgnore
    private boolean gitHubUrlProvided;
    @JsonIgnore
    private boolean memberIdsProvided;

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; this.projectTitleProvided = true; }
    public boolean isProjectTitleProvided() { return projectTitleProvided; }

    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; this.projectDescriptionProvided = true; }
    public boolean isProjectDescriptionProvided() { return projectDescriptionProvided; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; this.ownerIdProvided = true; }
    public boolean isOwnerIdProvided() { return ownerIdProvided; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; this.skillsProvided = true; }
    public boolean isSkillsProvided() { return skillsProvided; }

    public String getGitHubUrl() { return gitHubUrl; }
    public void setGitHubUrl(String gitHubUrl) { this.gitHubUrl = gitHubUrl; this.gitHubUrlProvided = true; }
    public boolean isGitHubUrlProvided() { return gitHubUrlProvided; }

    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds; this.memberIdsProvided = true; }
    public boolean isMemberIdsProvided() { return memberIdsProvided; }
}

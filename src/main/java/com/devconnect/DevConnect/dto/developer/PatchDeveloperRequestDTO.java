package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial update DTO for Developer.
 * Omitted fields leave existing values unchanged.
 * Explicit null on required fields (name, email, phoneNumber, bio) is rejected with 400 Bad Request;
 * explicit null on optional fields (city, githubUrl, linkedInUrl, yearsOfExperience) clears them.
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private String githubUrl;
    private String linkedInUrl;
    private List<String> skills;
    private Double yearsOfExperience;

    @JsonIgnore
    private boolean nameProvided;
    @JsonIgnore
    private boolean emailProvided;
    @JsonIgnore
    private boolean phoneNumberProvided;
    @JsonIgnore
    private boolean bioProvided;
    @JsonIgnore
    private boolean cityProvided;
    @JsonIgnore
    private boolean githubUrlProvided;
    @JsonIgnore
    private boolean linkedInUrlProvided;
    @JsonIgnore
    private boolean skillsProvided;
    @JsonIgnore
    private boolean yearsOfExperienceProvided;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; this.nameProvided = true; }
    public boolean isNameProvided() { return nameProvided; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; this.emailProvided = true; }
    public boolean isEmailProvided() { return emailProvided; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; this.phoneNumberProvided = true; }
    public boolean isPhoneNumberProvided() { return phoneNumberProvided; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; this.bioProvided = true; }
    public boolean isBioProvided() { return bioProvided; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; this.cityProvided = true; }
    public boolean isCityProvided() { return cityProvided; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; this.githubUrlProvided = true; }
    public boolean isGithubUrlProvided() { return githubUrlProvided; }

    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; this.linkedInUrlProvided = true; }
    public boolean isLinkedInUrlProvided() { return linkedInUrlProvided; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; this.skillsProvided = true; }
    public boolean isSkillsProvided() { return skillsProvided; }

    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; this.yearsOfExperienceProvided = true; }
    public boolean isYearsOfExperienceProvided() { return yearsOfExperienceProvided; }
}

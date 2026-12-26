package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getProjectById(projectId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectBySkill(skill));
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectByDeveloperId(@PathVariable Long developerId) {
        return ResponseEntity.ok(projectService.getProjectByDeveloperId(developerId));
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(
            @Valid @RequestBody CreateProjectRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ReplaceProjectRequestDTO request
    ) {
        return ResponseEntity.ok(projectService.replaceProject(projectId, request));
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long projectId,
            @RequestBody PatchProjectRequestDTO request
    ) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }
}

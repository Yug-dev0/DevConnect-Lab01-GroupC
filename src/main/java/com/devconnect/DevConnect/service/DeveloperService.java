package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.Optional;

public interface DeveloperService {

    PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(int page, int size, String sort, String order);

    Optional<DeveloperResponseDTO> getDeveloperById(Long id);

    PageResponseDTO<DeveloperResponseDTO> getDeveloperBySkill(String skill, int page, int size, String sort, String order);

    DeveloperResponseDTO createDeveloper(CreateDeveloperRequest createDeveloperRequest);

    DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request);

    DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request);
}

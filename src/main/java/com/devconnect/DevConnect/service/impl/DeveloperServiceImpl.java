package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "email", "yearsOfExperience", "createdAt");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+[1-9]\\d{0,2}-\\d{5,16}$");

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page, int size, String sort, String order
    ) {
        Pageable pageable = buildPageable(page, size, sort, order);
        Page<Developer> developerPage = developerRepository.findAll(pageable);
        return toPageResponse(developerPage);
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long id) {
        return developerRepository.findByIdWithSkills(id).map(DeveloperResponseDTO::from);
    }

    @Override
    public PageResponseDTO<DeveloperResponseDTO> getDeveloperBySkill(
            String skill, int page, int size, String sort, String order
    ) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("Skill query parameter must not be blank");
        }
        Pageable pageable = buildPageable(page, size, sort, order);
        Page<Developer> developerPage = developerRepository.getDeveloperBySkill(skill.trim(), pageable);
        return toPageResponse(developerPage);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedPhone = request.getPhoneNumber().trim();

        if (developerRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new DuplicateResourceException("Developer", "email", normalizedEmail);
        }
        if (developerRepository.findByPhoneNumber(normalizedPhone).isPresent()) {
            throw new DuplicateResourceException("Developer", "phoneNumber", normalizedPhone);
        }

        Developer developer = new Developer();
        developer.setName(request.getName().trim());
        developer.setEmail(normalizedEmail);
        developer.setPhoneNumber(normalizedPhone);
        developer.setBio(request.getBio().trim());
        developer.setCity(trimToNull(request.getCity()));
        developer.setGithubInURL(trimToNull(request.getGithubUrl()));
        developer.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        developer.setYearsOfExperience(request.getYearsOfExperience().doubleValue());
        developer.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = developerRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        String normalizedPhone = request.getPhoneNumber().trim();

        ensureEmailAvailable(normalizedEmail, id);
        ensurePhoneAvailable(normalizedPhone, id);

        developer.setName(request.getName().trim());
        developer.setEmail(normalizedEmail);
        developer.setPhoneNumber(normalizedPhone);
        developer.setBio(request.getBio().trim());
        developer.setCity(trimToNull(request.getCity()));
        developer.setGithubInURL(trimToNull(request.getGithubUrl()));
        developer.setLinkedInURL(trimToNull(request.getLinkedInUrl()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer developer = developerRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));

        if (request.isNameProvided()) {
            String name = requireNonBlank(request.getName(), "name", 2, 100);
            developer.setName(name);
        }
        if (request.isEmailProvided()) {
            String email = requireNonBlank(request.getEmail(), "email", 3, 100).toLowerCase();
            if (!EMAIL_PATTERN.matcher(email).matches()) {
                throw new BadRequestException("Email must be a valid email address");
            }
            ensureEmailAvailable(email, id);
            developer.setEmail(email);
        }
        if (request.isPhoneNumberProvided()) {
            String phone = requireNonBlank(request.getPhoneNumber(), "phoneNumber", 6, 30);
            if (!PHONE_PATTERN.matcher(phone).matches()) {
                throw new BadRequestException("Phone number must follow +<Country Code>-<PhoneNumber> format");
            }
            ensurePhoneAvailable(phone, id);
            developer.setPhoneNumber(phone);
        }
        if (request.isBioProvided()) {
            String bio = requireNonBlank(request.getBio(), "bio", 1, 2000);
            developer.setBio(bio);
        }
        if (request.isCityProvided()) {
            developer.setCity(trimToNull(request.getCity()));
        }
        if (request.isGithubUrlProvided()) {
            String gh = trimToNull(request.getGithubUrl());
            if (gh != null && gh.length() > 255) {
                throw new BadRequestException("Github URL must not exceed 255 characters");
            }
            developer.setGithubInURL(gh);
        }
        if (request.isLinkedInUrlProvided()) {
            String li = trimToNull(request.getLinkedInUrl());
            if (li != null && li.length() > 255) {
                throw new BadRequestException("LinkedIn URL must not exceed 255 characters");
            }
            developer.setLinkedInURL(li);
        }
        if (request.isYearsOfExperienceProvided()) {
            Double yoe = request.getYearsOfExperience();
            if (yoe == null || yoe < 0 || yoe > 60) {
                throw new BadRequestException("yearsOfExperience must be between 0 and 60");
            }
            developer.setYearsOfExperience(yoe);
        }
        if (request.isSkillsProvided()) {
            if (request.getSkills() == null) {
                throw new BadRequestException("skills must not be null; pass [] to clear skills");
            }
            developer.setSkills(resolveSkills(request.getSkills()));
        }

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    private Pageable buildPageable(int page, int size, String sort, String order) {
        int safeSize = size > MAX_PAGE_SIZE ? MAX_PAGE_SIZE : (size < 1 ? DEFAULT_PAGE_SIZE : size);
        int safePage = Math.max(page, 0);
        String sortField = (sort != null && ALLOWED_SORT_FIELDS.contains(sort)) ? sort : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(order) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(safePage, safeSize, Sort.by(direction, sortField));
    }

    private PageResponseDTO<DeveloperResponseDTO> toPageResponse(Page<Developer> developerPage) {
        List<Long> ids = developerPage.getContent().stream().map(Developer::getId).toList();
        List<DeveloperResponseDTO> content;
        if (ids.isEmpty()) {
            content = List.of();
        } else {
            Map<Long, Developer> byId = developerRepository.getDeveloperWithSkill(ids).stream()
                    .collect(Collectors.toMap(Developer::getId, Function.identity()));
            content = ids.stream()
                    .map(byId::get)
                    .filter(Objects::nonNull)
                    .map(DeveloperResponseDTO::from)
                    .toList();
        }

        PageResponseDTO<DeveloperResponseDTO> response = new PageResponseDTO<>();
        response.setContent(content);
        response.setTotalElements(developerPage.getTotalElements());
        response.setTotalPages(developerPage.getTotalPages());
        response.setPage(developerPage.getNumber());
        response.setSize(developerPage.getSize());
        response.setFirst(developerPage.isFirst());
        response.setLast(developerPage.isLast());
        return response;
    }

    private void ensureEmailAvailable(String normalizedEmail, Long currentId) {
        developerRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Developer", "email", normalizedEmail);
                });
    }

    private void ensurePhoneAvailable(String normalizedPhone, Long currentId) {
        developerRepository.findByPhoneNumber(normalizedPhone)
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Developer", "phoneNumber", normalizedPhone);
                });
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, Skill> resolved = new LinkedHashMap<>();
        for (String raw : skillNames) {
            if (raw == null || raw.isBlank()) {
                throw new BadRequestException("Skill names must not be blank");
            }
            String trimmed = raw.trim();
            String key = trimmed.toLowerCase();
            resolved.computeIfAbsent(key, k ->
                    skillRepository.findByNameIgnoreCase(trimmed)
                            .orElseGet(() -> {
                                Skill created = new Skill();
                                created.setName(trimmed);
                                return skillRepository.save(created);
                            })
            );
        }
        return new ArrayList<>(resolved.values());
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

package com.example.learnhub.controller;

import com.example.learnhub.service.ProfileService;
import com.example.learnhub.service.ProfileService.ProfileDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/{userId}/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileDto createProfile(
            @PathVariable Long userId,
            @Valid @RequestBody ProfileRequest request
    ) {
        return profileService.createProfile(
                userId,
                request.bio(),
                request.phone(),
                request.avatarUrl()
        );
    }

    @GetMapping
    public ProfileDto getProfile(
            @PathVariable Long userId
    ) {
        return profileService.getProfileByUserId(userId);
    }

    @PutMapping
    public ProfileDto updateProfile(
            @PathVariable Long userId,
            @Valid @RequestBody ProfileRequest request
    ) {
        return profileService.updateProfile(
                userId,
                request.bio(),
                request.phone(),
                request.avatarUrl()
        );
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(
            @PathVariable Long userId
    ) {
        profileService.deleteProfile(userId);
    }

    public record ProfileRequest(
            @Size(max = 1000)
            String bio,

            @Size(max = 30)
            String phone,

            @Size(max = 1000)
            String avatarUrl
    ) {
    }
}


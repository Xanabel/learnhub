package com.example.learnhub.service;

import com.example.learnhub.entity.Profile;
import com.example.learnhub.entity.User;
import com.example.learnhub.repository.ProfileRepository;
import com.example.learnhub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileService(
            ProfileRepository profileRepository,
            UserRepository userRepository
    ) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ProfileDto createProfile(
            Long userId,
            String bio,
            String phone,
            String avatarUrl
    ) {
        User user = findUser(userId);

        if (profileRepository.existsByUserId(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "У пользователя уже есть профиль"
            );
        }

        Profile profile = new Profile(
                user,
                bio,
                phone,
                avatarUrl
        );

        return toDto(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public ProfileDto getProfileByUserId(Long userId) {
        findUser(userId);
        return toDto(findProfile(userId));
    }

    @Transactional
    public ProfileDto updateProfile(
            Long userId,
            String bio,
            String phone,
            String avatarUrl
    ) {
        Profile profile = findProfile(userId);

        profile.setBio(bio);
        profile.setPhone(phone);
        profile.setAvatarUrl(avatarUrl);

        return toDto(profileRepository.save(profile));
    }

    @Transactional
    public void deleteProfile(Long userId) {
        Profile profile = findProfile(userId);
        profileRepository.delete(profile);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Пользователь не найден: " + id
                ));
    }

    private Profile findProfile(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Профиль пользователя не найден: " + userId
                ));
    }

    private ProfileDto toDto(Profile profile) {
        return new ProfileDto(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getName(),
                profile.getBio(),
                profile.getPhone(),
                profile.getAvatarUrl()
        );
    }

    public record ProfileDto(
            Long id,
            Long userId,
            String userName,
            String bio,
            String phone,
            String avatarUrl
    ) {
    }
}

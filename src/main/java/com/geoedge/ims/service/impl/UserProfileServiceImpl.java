package com.geoedge.ims.service.impl;

import com.geoedge.ims.domain.UserProfile;
import com.geoedge.ims.repository.UserProfileRepository;
import com.geoedge.ims.repository.search.UserProfileSearchRepository;
import com.geoedge.ims.service.KeycloakUserService;
import com.geoedge.ims.service.UserProfileService;
import com.geoedge.ims.service.dto.UserProfileDTO;
import com.geoedge.ims.service.mapper.UserProfileMapper;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service Implementation for managing {@link com.geoedge.ims.domain.UserProfile}.
 */
@Service
@Transactional
public class UserProfileServiceImpl implements UserProfileService {

    private static final Logger LOG = LoggerFactory.getLogger(UserProfileServiceImpl.class);

    private final UserProfileRepository userProfileRepository;

    private final UserProfileMapper userProfileMapper;

    private final UserProfileSearchRepository userProfileSearchRepository;

    private final KeycloakUserService keycloakUserService;

    public UserProfileServiceImpl(
        UserProfileRepository userProfileRepository,
        UserProfileMapper userProfileMapper,
        UserProfileSearchRepository userProfileSearchRepository,
        KeycloakUserService keycloakUserService
    ) {
        this.userProfileRepository = userProfileRepository;
        this.userProfileMapper = userProfileMapper;
        this.userProfileSearchRepository = userProfileSearchRepository;
        this.keycloakUserService = keycloakUserService;
    }

    @Override
    public UserProfileDTO save(UserProfileDTO userProfileDTO) {
        LOG.debug("Request to save UserProfile : {}", userProfileDTO);
        ensureKeycloakUserCreated(userProfileDTO);
        UserProfile userProfile = userProfileMapper.toEntity(userProfileDTO);
        userProfile = userProfileRepository.save(userProfile);
        userProfileSearchRepository.index(userProfile);
        return userProfileMapper.toDto(userProfile);
    }

    @Override
    public UserProfileDTO update(UserProfileDTO userProfileDTO) {
        LOG.debug("Request to update UserProfile : {}", userProfileDTO);
        UserProfile userProfile = userProfileMapper.toEntity(userProfileDTO);
        userProfile = userProfileRepository.save(userProfile);
        userProfileSearchRepository.index(userProfile);
        return userProfileMapper.toDto(userProfile);
    }

    @Override
    public Optional<UserProfileDTO> partialUpdate(UserProfileDTO userProfileDTO) {
        LOG.debug("Request to partially update UserProfile : {}", userProfileDTO);

        return userProfileRepository
            .findById(userProfileDTO.getId())
            .map(existingUserProfile -> {
                userProfileMapper.partialUpdate(existingUserProfile, userProfileDTO);

                return existingUserProfile;
            })
            .map(userProfileRepository::save)
            .map(savedUserProfile -> {
                userProfileSearchRepository.index(savedUserProfile);
                return savedUserProfile;
            })
            .map(userProfileMapper::toDto);
    }

    public Page<UserProfileDTO> findAllWithEagerRelationships(Pageable pageable) {
        return userProfileRepository.findAllWithEagerRelationships(pageable).map(userProfileMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserProfileDTO> findOne(Long id) {
        LOG.debug("Request to get UserProfile : {}", id);
        return userProfileRepository.findOneWithEagerRelationships(id).map(userProfileMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete UserProfile : {}", id);
        userProfileRepository.deleteById(id);
        userProfileSearchRepository.deleteFromIndexById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of UserProfiles for query {}", query);
        return userProfileSearchRepository.search(query, pageable).map(userProfileMapper::toDto);
    }

    private void ensureKeycloakUserCreated(UserProfileDTO userProfileDTO) {
        if (userProfileDTO.getId() != null || StringUtils.hasText(userProfileDTO.getKeycloakId())) {
            return;
        }

        String password = extractStringProperty(userProfileDTO, "getPassword");
        if (!StringUtils.hasText(password)) {
            throw new IllegalArgumentException("Password is required to create a Keycloak user when keycloakId is not provided");
        }

        String role = extractStringProperty(userProfileDTO, "getRole");
        String keycloakId = keycloakUserService.createUser(
            userProfileDTO.getEmail(),
            userProfileDTO.getEmail(),
            userProfileDTO.getFirstName(),
            userProfileDTO.getLastName(),
            password,
            StringUtils.hasText(role) ? role : KeycloakUserService.ROLE_USER
        );
        userProfileDTO.setKeycloakId(keycloakId);
    }

    private String extractStringProperty(UserProfileDTO userProfileDTO, String accessorName) {
        try {
            Method accessor = userProfileDTO.getClass().getMethod(accessorName);
            Object value = accessor.invoke(userProfileDTO);
            return value instanceof String text ? text : null;
        } catch (NoSuchMethodException e) {
            return null;
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Failed to read property via " + accessorName, e);
        }
    }
}

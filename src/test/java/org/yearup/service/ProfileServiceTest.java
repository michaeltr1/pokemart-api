package org.yearup.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest
{
    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private ProfileService profileService;

    private Profile georgeProfile;

    @BeforeEach
    void setUp()
    {
        georgeProfile = new Profile();
        georgeProfile.setUserId(3);
        georgeProfile.setFirstName("George");
        georgeProfile.setLastName("Jetson");
        georgeProfile.setPhone("800-555-9876");
        georgeProfile.setEmail("george.jetson@email.com");
        georgeProfile.setAddress("123 Birch Parkway");
        georgeProfile.setCity("Dallas");
    }

    @Test
    void getByUserId_shouldReturnProfileWhenExists()
    {
        // Arrange
        when(profileRepository.findById(3)).thenReturn(Optional.of(georgeProfile));

        // Act
        Profile actual = profileService.getByUserId(3);

        // Assert
        assertNotNull(actual);
        assertEquals(3, actual.getUserId());
        assertEquals("George", actual.getFirstName());
        assertEquals("123 Birch Parkway", actual.getAddress());
        verify(profileRepository, times(1)).findById(3);
    }

    @Test
    void getByUserId_shouldThrow404WhenMissing()
    {
        // Arrange
        when(profileRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> profileService.getByUserId(999));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void update_shouldEnforceAuthenticatedUserIdAndSave()
    {
        // Arrange: JSON body comes in with userId = 0 (omitted) and a new address
        Profile incomingBody = new Profile();
        incomingBody.setUserId(0);
        incomingBody.setFirstName("George");
        incomingBody.setLastName("Jetson");
        incomingBody.setPhone("800-555-9876");
        incomingBody.setEmail("george.jetson@email.com");
        incomingBody.setAddress("999 Orbit Lane");
        incomingBody.setCity("Dallas");

        when(profileRepository.existsById(3)).thenReturn(true);
        when(profileRepository.save(incomingBody)).thenReturn(incomingBody);

        // Act
        Profile updated = profileService.update(3, incomingBody);

        // Assert
        assertNotNull(updated);
        assertEquals(3, updated.getUserId());
        assertEquals("999 Orbit Lane", updated.getAddress());
        verify(profileRepository, times(1)).save(incomingBody);
    }

    @Test
    void update_shouldThrow404WhenProfileDoesNotExist()
    {
        // Arrange
        Profile incomingBody = new Profile();
        when(profileRepository.existsById(999)).thenReturn(false);

        // Act & Assert
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> profileService.update(999, incomingBody));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(profileRepository, never()).save(any());
    }
}

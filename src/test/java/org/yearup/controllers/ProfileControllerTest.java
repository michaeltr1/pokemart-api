package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Enables Mockito so @Mock and @InjectMocks run fast without booting the full database
@ExtendWith(MockitoExtension.class)
class ProfileControllerTest
{
    // Fake ProfileService so we only test the controller's routing and Principal logic
    @Mock
    private ProfileService profileService;

    // Fake UserService to look up our logged-in user by username
    @Mock
    private UserService userService;

    // Fake Principal representing the logged-in user's JWT badge
    @Mock
    private Principal principal;

    // Creates ProfileController and automatically injects the mocked services into it
    @InjectMocks
    private ProfileController profileController;

    private User george;
    private Profile georgeProfile;

    // Runs fresh before every @Test method to set up clean test objects
    @BeforeEach
    void setUp()
    {
        // Set up user_id = 3 ("george") to match the users table
        george = new User();
        george.setId(3);
        george.setUsername("george");

        // Set up George Jetson's profile to match the profiles table
        georgeProfile = new Profile();
        georgeProfile.setUserId(3);
        georgeProfile.setFirstName("George");
        georgeProfile.setLastName("Jetson");
        georgeProfile.setPhone("800-555-9876");
        georgeProfile.setEmail("george.jetson@email.com");
        georgeProfile.setAddress("123 Birch Parkway");
        georgeProfile.setCity("Dallas");

        // Simulate "george" being the currently logged-in user on every request
        when(principal.getName()).thenReturn("george");
        when(userService.getByUserName("george")).thenReturn(george);
    }

    @Test
    void getProfile_shouldReturnLoggedInUsersProfile()
    {
        // Arrange: when controller asks for userId 3's profile, return georgeProfile
        when(profileService.getByUserId(3)).thenReturn(georgeProfile);

        // Act: call GET /profile
        Profile actual = profileController.getProfile(principal);

        // Assert: verify we got George's profile back and called the service once
        assertNotNull(actual);
        assertEquals(3, actual.getUserId());
        assertEquals("George", actual.getFirstName());
        assertEquals("123 Birch Parkway", actual.getAddress());
        verify(profileService, times(1)).getByUserId(3);
    }

    @Test
    void updateProfile_shouldUpdateLoggedInUsersProfile()
    {
        // Arrange: incoming JSON body from PUT /profile with an updated address
        Profile updatedInput = new Profile();
        updatedInput.setFirstName("George");
        updatedInput.setLastName("Jetson");
        updatedInput.setPhone("800-555-9876");
        updatedInput.setEmail("george.jetson@email.com");
        updatedInput.setAddress("999 Orbit Lane");
        updatedInput.setCity("Dallas");

        // Expected profile object after ProfileService enforces userId = 3 and saves
        Profile savedProfile = new Profile();
        savedProfile.setUserId(3);
        savedProfile.setFirstName("George");
        savedProfile.setLastName("Jetson");
        savedProfile.setPhone("800-555-9876");
        savedProfile.setEmail("george.jetson@email.com");
        savedProfile.setAddress("999 Orbit Lane");
        savedProfile.setCity("Dallas");

        when(profileService.update(3, updatedInput)).thenReturn(savedProfile);

        // Act: call PUT /profile with the request body and logged-in Principal
        Profile actual = profileController.updateProfile(updatedInput, principal);

        // Assert: verify the updated address came back for user_id = 3
        assertNotNull(actual);
        assertEquals(3, actual.getUserId());
        assertEquals("999 Orbit Lane", actual.getAddress());
        verify(profileService, times(1)).update(3, updatedInput);
    }
}

package org.yearup.controllers;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.yearup.service.ProfileService;

@RestController
@RequestMapping("/profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {
private final ProfileService profileService;
private final UserService userService;
 public ProfileController(ProfileService profileService, UserService userService) {
 this.profileService = profileService;
  this.userService = userService;
 }
 @GetMapping
 //GET for who's logged in
    public Profile getProfile(Principal principal) {
     String username = principal.getName();
     //looking up user records with there #id info
     User user = userService.getByUserName(username);
     int userId = user.getId();
     return profileService.getByUserId(userId);
 }
 @PutMapping
    //Put for updating user
    public Profile updateProfile(@RequestBody Profile profile, Principal principal) {
     String username = principal.getName();
     User user = userService.getByUserName(username);
     int userId = user.getId();
     return profileService.update(userId, profile);
 }
}

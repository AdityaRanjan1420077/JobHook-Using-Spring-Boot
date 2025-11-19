package com.jobhook.Job_Portal.api;

import com.jobhook.Job_Portal.dto.ProfileDTO;
import com.jobhook.Job_Portal.dto.ResponseDTO;
import com.jobhook.Job_Portal.exception.JobPortalException;
import com.jobhook.Job_Portal.service.ProfileService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/profiles")
@RequiredArgsConstructor
@Validated
public class ProfileAPI {

    private final ProfileService profileService;

    @GetMapping("/get/{id}")
    public ResponseEntity<ProfileDTO> getProfile(
            @PathVariable Long id
    ) throws JobPortalException {
//        userService.verifyOtp(email, otp);
        return new ResponseEntity<>(profileService.getProfile(id), HttpStatus.OK);
    }


    @PutMapping("/update")
    public ResponseEntity<ProfileDTO> updateProfile(@RequestBody ProfileDTO profileDTO
    ) throws JobPortalException {
//        userService.verifyOtp(email, otp);
        return new ResponseEntity<>(profileService.updateProfile(profileDTO), HttpStatus.OK);
    }
}

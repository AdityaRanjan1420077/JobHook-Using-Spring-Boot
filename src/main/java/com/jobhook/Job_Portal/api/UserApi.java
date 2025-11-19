package com.jobhook.Job_Portal.api;

import com.jobhook.Job_Portal.dto.LoginDTO;
import com.jobhook.Job_Portal.dto.ResponseDTO;
import com.jobhook.Job_Portal.dto.UserDTO;
import com.jobhook.Job_Portal.exception.JobPortalException;
import com.jobhook.Job_Portal.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
public class UserApi {

    private final UserService userService;

//    Register User

    @PostMapping("/register")
    public ResponseEntity<UserDTO> registerUser(@Valid @RequestBody UserDTO userDTO) throws JobPortalException {
        userDTO = userService.registerUser(userDTO);
        return new ResponseEntity<>(userDTO, HttpStatus.CREATED);
    }


//   Login user
    @PostMapping("/login")
    public ResponseEntity<UserDTO> loginUser(@Valid @RequestBody LoginDTO loginDTO) throws JobPortalException {
//        userDTO = userService.registerUser(userDTO);
        return new ResponseEntity<>(userService.loginUser(loginDTO), HttpStatus.OK);
    }

    //Change password
    @PostMapping("/changePass")
    public ResponseEntity<ResponseDTO> changePassword(@Valid @RequestBody LoginDTO loginDTO) throws JobPortalException {
//        userDTO = userService.registerUser(userDTO);
        return new ResponseEntity<>(userService.changePassword(loginDTO), HttpStatus.OK);
    }


    //OTP Controller
    @PostMapping("/sendOtp/{email}")
    public ResponseEntity<ResponseDTO> sendOtp(@PathVariable @Email(message = "{user.email.invalid}") String email) throws Exception {
        userService.sendOtp(email); // Sends OTP to the provided email
        return new ResponseEntity<>(new ResponseDTO("OTP Sent Successfully"), HttpStatus.OK);
    }

//Verify the OTP
    @GetMapping("/verifyOtp/{email}/{otp}")
    public ResponseEntity<ResponseDTO> verifyOtp(
            @PathVariable
            @Email(message = "{user.email.invalid}") String email,
            @PathVariable
            @Pattern(regexp = "^[0-9]{6}$", message = "{otp.invalid}") String otp
    ) throws JobPortalException {
        userService.verifyOtp(email, otp);
        return new ResponseEntity<>(new ResponseDTO("OTP has been verified Successfully"), HttpStatus.OK);
    }




}
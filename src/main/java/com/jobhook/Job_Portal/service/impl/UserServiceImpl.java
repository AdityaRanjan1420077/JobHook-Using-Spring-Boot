package com.jobhook.Job_Portal.service.impl;

import com.jobhook.Job_Portal.dto.LoginDTO;
import com.jobhook.Job_Portal.dto.ResponseDTO;
import com.jobhook.Job_Portal.dto.UserDTO;
import com.jobhook.Job_Portal.entity.OTP;
import com.jobhook.Job_Portal.entity.User;
import com.jobhook.Job_Portal.exception.JobPortalException;
import com.jobhook.Job_Portal.repository.OTPRepository;
import com.jobhook.Job_Portal.repository.UserRepository;
import com.jobhook.Job_Portal.service.ProfileService;
import com.jobhook.Job_Portal.service.UserService;
import com.jobhook.Job_Portal.utility.Utilities;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service(value = "userService")
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender javaMailSender;
    private final OTPRepository otpRepository;
    private final ProfileService profileService;

    //Register User Implementation
    @Override
    public UserDTO registerUser(UserDTO userDTO) throws JobPortalException {
        Optional<User> optional = userRepository.findByEmail(userDTO.getEmail());
        if (optional.isPresent()) throw new JobPortalException("USER_FOUND");
        userDTO.setProfileId(profileService.createProfile(userDTO.getEmail()));

        userDTO.setId(Utilities.getNextSequence("users"));
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        User user = userDTO.toEntity();
        user = userRepository.save(user);
        return user.toDTO();
    }


    //Login User
    @Override
    public UserDTO loginUser(LoginDTO loginDTO) throws JobPortalException {
        User user = userRepository.findByEmail(loginDTO.getEmail()).orElseThrow(() -> new JobPortalException("USER_NOT_FOUND"));
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword()))
            throw new JobPortalException("INVALID_CREDENTIALS");
        return user.toDTO();
    }

//    Send the OTP
    @Override
    public Boolean sendOtp(String email) throws Exception {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new JobPortalException("USER_NOT_FOUND"));

        MimeMessage mm = javaMailSender.createMimeMessage();
        MimeMessageHelper message = new MimeMessageHelper(mm, true);

        message.setTo(email);

        String genOTP = Utilities.generateOTP();
        OTP otp = new OTP(email, genOTP, LocalDateTime.now());
        otpRepository.save(otp);

        message.setSubject("Your OTP Verification Code - JobHook - " + genOTP);

        // Anchor icon SVG for header
        String header =
                "<div style='background:#232323; padding:24px 0; text-align:center; border-radius:10px 10px 0 0;'>"
                        + "<span style='vertical-align:middle; color:#FFB900; margin-right:7px;'>"
                        + "<svg xmlns='http://www.w3.org/2000/svg' width='24' height='24' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round' class='icon icon-tabler icon-tabler-anchor'>"
                        + "<path stroke='none' d='M0 0h24v24H0z' fill='none'/>"
                        + "<path d='M12 9v12m-8 -8a8 8 0 0 0 16 0m1 0h-2m-14 0h-2' />"
                        + "<path d='M12 6m-3 0a3 3 0 1 0 6 0a3 3 0 1 0 -6 0' />"
                        + "</svg>"
                        + "</span>"
                        + "<span style=\"font-size:2em;font-family:'Poppins',Arial,sans-serif;font-weight:600;color:#FFB900;vertical-align:middle;\">JobHook</span>"
                        + "</div>";

        // Email body with personalized greeting and OTP
        String body =
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 24px; background: #f9fafb; border-radius: 0 0 8px 8px;'>"
                        + "<p style='font-size: 16px; color: #374151;'>Dear " + user.getName() + ",</p>"
                        + "<p style='font-size: 16px; color: #374151;'>Welcome to <strong>JobHook</strong>! Please use the following <strong>One-Time Password (OTP)</strong> to verify your email address:</p>"
                        + "<div style='font-size: 28px; font-weight: bold; letter-spacing: 10px; border: 2px dashed #1e40af; border-radius: 12px; padding: 15px 0; margin: 20px 0; text-align: center; background: #eff6ff;'>"
                        + genOTP
                        + "</div>"
                        + "<p style='font-size: 14px; color: #6b7280; margin-bottom: 16px;'>This OTP is valid for the next <strong>5 minutes</strong>.</p>"
                        + "<p style='font-size: 14px; color: #6b7280;'>If you did not request this, please ignore this email.</p>"
                        + "<p style='margin-top: 40px; font-size: 16px; color: #374151;'>Thank you,<br><span style='color:#1e40af; font-weight: bold;'>The JobHook Team</span></p>"
                        + "</div>";

        message.setText(header + body, true);

        javaMailSender.send(mm);

        return true;
    }

//    Verify the OTP
    @Override
    public Boolean verifyOtp(String email, String otp) throws JobPortalException {
        OTP otpEntity = otpRepository.findById(email).orElseThrow(()->new JobPortalException("OTP_NOT_FOUND"));
        if(!otpEntity.getOtpCode().equals(otp)) throw new JobPortalException("OTP_INCORRECT");
        return true;
    }

//    Change the Password
    @Override
    public ResponseDTO changePassword(LoginDTO loginDTO) throws JobPortalException {
        User user = userRepository.findByEmail(loginDTO.getEmail())
                .orElseThrow(() -> new JobPortalException("USER_NOT_FOUND"));
        user.setPassword(passwordEncoder.encode(loginDTO.getPassword()));
        userRepository.save(user);

        return new ResponseDTO("Password changed successfully");
    }

    @Scheduled(fixedRate = 60000)
    public void removerExpiredOTPs() {
        LocalDateTime expiry = LocalDateTime.now().minusMinutes(5);
        List<OTP> expiredOTP = otpRepository.findByCreationTimeBefore(expiry);
        if(!expiredOTP.isEmpty()) {
            otpRepository.deleteAll(expiredOTP);
            System.out.println("Removed " + expiredOTP.size() + " expired OTP");
        }


    }
}


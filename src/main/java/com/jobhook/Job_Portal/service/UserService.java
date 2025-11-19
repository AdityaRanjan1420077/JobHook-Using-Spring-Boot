package com.jobhook.Job_Portal.service;

import com.jobhook.Job_Portal.dto.LoginDTO;
import com.jobhook.Job_Portal.dto.ResponseDTO;
import com.jobhook.Job_Portal.dto.UserDTO;
import com.jobhook.Job_Portal.exception.JobPortalException;
import jakarta.mail.MessagingException;

public interface UserService {
    public UserDTO registerUser(UserDTO userDTO) throws JobPortalException;

    public UserDTO loginUser(LoginDTO loginDTO) throws JobPortalException;

    public Boolean sendOtp(String email) throws Exception;

    public Boolean verifyOtp(String email, String otp) throws JobPortalException;

    public ResponseDTO changePassword(LoginDTO loginDTO)throws JobPortalException;
}

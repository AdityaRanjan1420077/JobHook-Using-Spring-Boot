package com.jobhook.Job_Portal.service;

import com.jobhook.Job_Portal.dto.ProfileDTO;
import com.jobhook.Job_Portal.exception.JobPortalException;

public interface ProfileService {

    public Long createProfile(String email) throws JobPortalException;
    public ProfileDTO getProfile(Long id) throws JobPortalException;
    public ProfileDTO updateProfile(ProfileDTO profileDTO) throws JobPortalException;
}

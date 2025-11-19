package com.jobhook.Job_Portal.service;

import com.jobhook.Job_Portal.dto.ApplicantDTO;
import com.jobhook.Job_Portal.dto.Application;
import com.jobhook.Job_Portal.dto.JobDTO;
import com.jobhook.Job_Portal.dto.JobStatus;
import com.jobhook.Job_Portal.exception.JobPortalException;

import java.util.List;

public interface JobService {
    public JobDTO postJob(JobDTO jobDTO) throws JobPortalException;

    public List<JobDTO> getAllJobs();


    public JobDTO getJob(Long id) throws JobPortalException;

    public void applyJob(Long id, ApplicantDTO applicantDTO) throws JobPortalException;

    public List<JobDTO> getJobsPostedBy(Long id) throws JobPortalException;

    public void changeAppStatus(Application application) throws JobPortalException;
}

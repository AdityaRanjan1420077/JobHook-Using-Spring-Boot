package com.jobhook.Job_Portal.service.impl;

import com.jobhook.Job_Portal.dto.ApplicantDTO;
import com.jobhook.Job_Portal.dto.Application;
import com.jobhook.Job_Portal.dto.ApplicationStatus;
import com.jobhook.Job_Portal.dto.JobDTO;
import com.jobhook.Job_Portal.entity.Applicant;
import com.jobhook.Job_Portal.entity.Job;
import com.jobhook.Job_Portal.exception.JobPortalException;
import com.jobhook.Job_Portal.repository.JobRepository;
import com.jobhook.Job_Portal.service.JobService;
import com.jobhook.Job_Portal.utility.Utilities;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service(value = "jobService")
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;

    @Override
    public JobDTO postJob(JobDTO jobDTO) throws JobPortalException {
        jobDTO.setId(Utilities.getNextSequence("jobs"));
        jobDTO.setPostTime(LocalDateTime.now());
        return jobRepository.save(jobDTO.toEntity()).toDTO();
    }

    @Override
    public List<JobDTO> getAllJobs() {
        return jobRepository.findAll().stream().map((x) -> x.toDTO()).toList();
    }

    @Override
    public JobDTO getJob(Long id) throws JobPortalException {
        return jobRepository.findById(id).orElseThrow(() -> new JobPortalException("JOB_NOT_FOUND"))
                .toDTO();
    }

    @Override
    public void applyJob(Long id, ApplicantDTO applicantDTO) throws JobPortalException {
        Job job = jobRepository.findById(id).orElseThrow(() -> new JobPortalException("JOB_NOT_FOUND"));
        List<Applicant> applicants = job.getApplicants();
        if (applicants == null) applicants = new ArrayList<>();
        if (applicants.stream()
                .filter(x -> x.getApplicantId() != null)
                .anyMatch(x -> x.getApplicantId().equals(applicantDTO.getApplicantId()))) {
            throw new JobPortalException("JOB_APPLIED_ALREADY");
        }

        applicantDTO.setApplicationStatus(ApplicationStatus.APPLIED);
        applicants.add(applicantDTO.toEntity());
        job.setApplicants(applicants);
        jobRepository.save(job);


//        if(applicants.stream().filter((x)->x.getApplicantId()== applicantDTO.getApplicantId()))
    }

    @Override
    public List<JobDTO> getJobsPostedBy(Long id) throws JobPortalException {
        return jobRepository.findByPostedBy(id).stream().map((x) -> x.toDTO()).toList();
    }

    @Override
    public void changeAppStatus(Application application) throws JobPortalException {
        Job job = jobRepository.findById(application.getId()).orElseThrow(() -> new JobPortalException("JOB_NOT_FOUND"));
        List<Applicant> applicants = job.getApplicants().stream().map((x)->{
            if(application.getApplicantId()==x.getApplicantId()){
                x.setApplicationStatus(application.getApplicationStatus());
                if(application.getApplicationStatus().equals(ApplicationStatus.INTERVIEWING)) x.setInterviewTime(application.getInterviewTime());
            }
            return x;
        }).toList();
        job.setApplicants(applicants);
        jobRepository.save(job);

    }
}

package com.jobportal.jobportal.service;

import com.jobportal.jobportal.entity.Application;
import com.jobportal.jobportal.entity.ApplicationStatus;
import com.jobportal.jobportal.entity.Job;
import com.jobportal.jobportal.entity.Role;
import com.jobportal.jobportal.entity.User;
import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.JobRepository;
import com.jobportal.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    public Application applyJob(String candidateEmail, Long jobId) {
        User fullCandidate = userRepository.findByEmail(candidateEmail);

        if (fullCandidate == null) {
            throw new RuntimeException("Candidate not found");
        }

        if (fullCandidate.getRole() != Role.CANDIDATE) {
            throw new RuntimeException("Only users with role CANDIDATE can apply for jobs");
        }

        Job fullJob = jobRepository.findById(jobId).orElse(null);

        if (fullJob == null) {
            throw new RuntimeException("Job not found");
        }

        Application application = new Application();
        application.setCandidate(fullCandidate);
        application.setJob(fullJob);
        application.setStatus(ApplicationStatus.APPLIED);
        return applicationRepository.save(application);
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public Application updateStatus(String recruiterEmail, Long applicationId, ApplicationStatus newStatus) {
        User recruiter = userRepository.findByEmail(recruiterEmail);

        if (recruiter == null) {
            throw new RuntimeException("Recruiter not found");
        }

        if (recruiter.getRole() != Role.RECRUITER) {
            throw new RuntimeException("Only users with role RECRUITER can update application status");
        }

        Application application = applicationRepository.findById(applicationId).orElse(null);
        if (application == null) {
            throw new RuntimeException("Application not found");
        }
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    public List<Application> getApplicationsByJob(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    public List<Application> getApplicationsByCandidate(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }
}
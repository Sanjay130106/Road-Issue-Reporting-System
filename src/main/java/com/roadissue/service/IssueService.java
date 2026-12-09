package com.roadissue.service;

import com.roadissue.dto.IssueRequest;
import com.roadissue.exception.NotFoundException;
import com.roadissue.model.Issue;
import com.roadissue.model.User;
import com.roadissue.repository.IssueRepository;
import com.roadissue.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Road issue submission, query and status rules. */
@Service
public class IssueService {

    public static final List<String> ALLOWED_STATUSES = List.of("Pending", "In Progress", "Resolved");

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public IssueService(
            IssueRepository issueRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<Issue> findForUser(String authenticatedUsername) {
        return issueRepository.findByReporter_UsernameOrderByCreatedAtDesc(authenticatedUsername);
    }

    @Transactional
    public Issue submit(String authenticatedUsername, IssueRequest request, MultipartFile photo) {
        String title = cleanRequired(request.getTitle(), "Title", 150);
        String description = cleanRequired(request.getDescription(), "Description");
        String address = cleanRequired(request.getAddress(), "Address", 255);
        String area = cleanRequired(request.getArea(), "Area", 100);

        User reporter = userRepository.findByUsername(authenticatedUsername)
                .orElseThrow(() -> new NotFoundException("Your account could not be found."));
        String storedPhoto = fileStorageService.store(photo);

        try {
            Issue issue = new Issue(title, description, address, area);
            issue.setReporter(reporter);
            issue.setPhoto(storedPhoto);
            issue.setStatus("Pending");
            return issueRepository.saveAndFlush(issue);
        } catch (RuntimeException exception) {
            fileStorageService.delete(storedPhoto);
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public List<Issue> findForAdmin(String status, String area) {
        String selectedStatus = status == null ? "" : status.trim();
        String selectedArea = area == null ? "" : area.trim();
        if (!selectedStatus.isEmpty() && !ALLOWED_STATUSES.contains(selectedStatus)) {
            throw new IllegalArgumentException("Choose a valid issue status filter.");
        }
        if (selectedStatus.isEmpty() && selectedArea.isEmpty()) {
            return issueRepository.findAllByOrderByCreatedAtDesc();
        }
        if (selectedStatus.isEmpty()) {
            return issueRepository.findByAreaContainingIgnoreCaseOrderByCreatedAtDesc(selectedArea);
        }
        if (selectedArea.isEmpty()) {
            return issueRepository.findByStatusOrderByCreatedAtDesc(selectedStatus);
        }
        return issueRepository.findByStatusAndAreaContainingIgnoreCaseOrderByCreatedAtDesc(
                selectedStatus, selectedArea);
    }

    @Transactional
    public Issue updateStatus(Integer issueId, String requestedStatus) {
        if (!ALLOWED_STATUSES.contains(requestedStatus)) {
            throw new IllegalArgumentException("Choose Pending, In Progress or Resolved.");
        }
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new NotFoundException("Issue not found."));
        issue.setStatus(requestedStatus);
        return issueRepository.saveAndFlush(issue);
    }

    @Transactional(readOnly = true)
    public FileStorageService.StoredImage loadPhoto(String filename, String username, boolean administrator) {
        if (filename == null || filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            throw new NotFoundException("Photo not found.");
        }
        Issue issue = issueRepository.findByPhoto("uploads/" + filename)
                .orElseThrow(() -> new NotFoundException("Photo not found."));
        if (!administrator && !issue.getReporter().getUsername().equals(username)) {
            throw new AccessDeniedException("You cannot view this photo.");
        }
        return fileStorageService.load(filename);
    }

    private String cleanRequired(String value, String field, int maximumLength) {
        String cleaned = cleanRequired(value, field);
        if (cleaned.length() > maximumLength) {
            throw new IllegalArgumentException(field + " must be no longer than " + maximumLength + " characters.");
        }
        return cleaned;
    }

    private String cleanRequired(String value, String field) {
        String cleaned = value == null ? "" : value.trim();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return cleaned;
    }
}

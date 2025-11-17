package com.example.issuetracker.service;

import com.example.issuetracker.dto.IssueAssignRequest;
import com.example.issuetracker.dto.IssueCreateRequest;
import com.example.issuetracker.dto.IssueStatusUpdateRequest;
import com.example.issuetracker.dto.IssueUpdateRequest;
import com.example.issuetracker.entity.Issue;
import com.example.issuetracker.entity.IssuePriority;
import com.example.issuetracker.entity.IssueStatus;
import com.example.issuetracker.entity.Project;
import com.example.issuetracker.entity.User;
import com.example.issuetracker.exception.BadRequestException;
import com.example.issuetracker.exception.NotFoundException;
import com.example.issuetracker.repository.IssueRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class IssueService {

    private final IssueRepository issueRepository;
    private final ProjectService projectService;
    private final UserService userService;

    public IssueService(IssueRepository issueRepository,
                        ProjectService projectService,
                        UserService userService) {
        this.issueRepository = issueRepository;
        this.projectService = projectService;
        this.userService = userService;
    }

    public Issue create(IssueCreateRequest request) {
        Project project = projectService.findById(request.getProjectId());
        User reporter = userService.findById(request.getReporterId());

        Issue issue = new Issue();
        issue.setTitle(request.getTitle());
        issue.setDescription(request.getDescription());
        issue.setProject(project);
        issue.setReporter(reporter);
        issue.setStatus(IssueStatus.OPEN);

        if (request.getAssigneeId() != null) {
            User assignee = userService.findById(request.getAssigneeId());
            issue.setAssignee(assignee);
        }

        if (StringUtils.hasText(request.getPriority())) {
            issue.setPriority(parsePriority(request.getPriority()));
        } else {
            issue.setPriority(IssuePriority.MEDIUM);
        }

        issue.setProgress(request.getProgress());

        return issueRepository.save(issue);
    }

    public Issue update(Long id, IssueUpdateRequest request) {
        Issue issue = findById(id);
        issue.setTitle(request.getTitle());
        issue.setDescription(request.getDescription());
        if (StringUtils.hasText(request.getPriority())) {
            issue.setPriority(parsePriority(request.getPriority()));
        }
        issue.setProgress(request.getProgress());
        return issueRepository.save(issue);
    }

    public Issue findById(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Issue not found with id " + id));
    }

    public List<Issue> findAll(String status, Long projectId, Long assigneeId, String text) {
        if (StringUtils.hasText(status)) {
            IssueStatus issueStatus = parseStatus(status);
            return issueRepository.findByStatus(issueStatus);
        }
        if (projectId != null) {
            return issueRepository.findByProjectId(projectId);
        }
        if (assigneeId != null) {
            return issueRepository.findByAssigneeId(assigneeId);
        }
        if (StringUtils.hasText(text)) {
            return issueRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(text, text);
        }
        return issueRepository.findAll();
    }

    public Issue assign(Long id, IssueAssignRequest request) {
        Issue issue = findById(id);
        User assignee = userService.findById(request.getAssigneeId());
        issue.setAssignee(assignee);
        return issueRepository.save(issue);
    }

    public Issue updateStatus(Long id, IssueStatusUpdateRequest request) {
        Issue issue = findById(id);
        IssueStatus newStatus = parseStatus(request.getStatus());
        issue.setStatus(newStatus);
        return issueRepository.save(issue);
    }

    public void delete(Long id) {
        Issue issue = findById(id);
        issueRepository.delete(issue);
    }

    private IssueStatus parseStatus(String status) {
        try {
            return IssueStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unknown status: " + status);
        }
    }

    private IssuePriority parsePriority(String priority) {
        try {
            return IssuePriority.valueOf(priority.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unknown priority: " + priority);
        }
    }
}



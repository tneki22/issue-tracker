package com.example.issuetracker.controller;

import com.example.issuetracker.dto.IssueAssignRequest;
import com.example.issuetracker.dto.IssueCreateRequest;
import com.example.issuetracker.dto.IssueStatusUpdateRequest;
import com.example.issuetracker.dto.IssueUpdateRequest;
import com.example.issuetracker.entity.Issue;
import com.example.issuetracker.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Issue create(@Valid @RequestBody IssueCreateRequest request) {
        return issueService.create(request);
    }

    @GetMapping("/{id}")
    public Issue findById(@PathVariable Long id) {
        return issueService.findById(id);
    }

    @GetMapping
    public List<Issue> findAll(@RequestParam(required = false) String status,
                               @RequestParam(required = false) Long projectId,
                               @RequestParam(required = false) Long assigneeId,
                               @RequestParam(required = false) String text) {
        return issueService.findAll(status, projectId, assigneeId, text);
    }

    @PutMapping("/{id}")
    public Issue update(@PathVariable Long id, @Valid @RequestBody IssueUpdateRequest request) {
        return issueService.update(id, request);
    }

    @PutMapping("/{id}/assign")
    public Issue assign(@PathVariable Long id, @Valid @RequestBody IssueAssignRequest request) {
        return issueService.assign(id, request);
    }

    @PutMapping("/{id}/status")
    public Issue changeStatus(@PathVariable Long id, @Valid @RequestBody IssueStatusUpdateRequest request) {
        return issueService.updateStatus(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        issueService.delete(id);
    }
}



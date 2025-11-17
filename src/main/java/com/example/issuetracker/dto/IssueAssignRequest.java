package com.example.issuetracker.dto;

import jakarta.validation.constraints.NotNull;

public class IssueAssignRequest {

    @NotNull
    private Long assigneeId;

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }
}



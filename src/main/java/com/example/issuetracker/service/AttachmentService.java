package com.example.issuetracker.service;

import com.example.issuetracker.dto.AttachmentCreateRequest;
import com.example.issuetracker.entity.Attachment;
import com.example.issuetracker.entity.Issue;
import com.example.issuetracker.repository.AttachmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final IssueService issueService;

    public AttachmentService(AttachmentRepository attachmentRepository,
                             IssueService issueService) {
        this.attachmentRepository = attachmentRepository;
        this.issueService = issueService;
    }

    public Attachment addAttachment(Long issueId, AttachmentCreateRequest request) {
        Issue issue = issueService.findById(issueId);

        Attachment attachment = new Attachment();
        attachment.setIssue(issue);
        attachment.setFileName(request.getFileName());
        attachment.setContentType(request.getContentType());
        attachment.setUrl(request.getUrl());
        return attachmentRepository.save(attachment);
    }

    public List<Attachment> getAttachments(Long issueId) {
        return attachmentRepository.findByIssueId(issueId);
    }
}



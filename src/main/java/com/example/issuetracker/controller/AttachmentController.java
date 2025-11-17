package com.example.issuetracker.controller;

import com.example.issuetracker.dto.AttachmentCreateRequest;
import com.example.issuetracker.entity.Attachment;
import com.example.issuetracker.service.AttachmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues/{issueId}/attachments")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Attachment addAttachment(@PathVariable Long issueId,
                                    @Valid @RequestBody AttachmentCreateRequest request) {
        return attachmentService.addAttachment(issueId, request);
    }

    @GetMapping
    public List<Attachment> getAttachments(@PathVariable Long issueId) {
        return attachmentService.getAttachments(issueId);
    }
}



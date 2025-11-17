package com.example.issuetracker.controller;

import com.example.issuetracker.dto.CommentCreateRequest;
import com.example.issuetracker.entity.Comment;
import com.example.issuetracker.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues/{issueId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Comment addComment(@PathVariable Long issueId,
                              @Valid @RequestBody CommentCreateRequest request) {
        return commentService.addComment(issueId, request);
    }

    @GetMapping
    public List<Comment> getComments(@PathVariable Long issueId) {
        return commentService.getComments(issueId);
    }
}



package com.example.issuetracker.service;

import com.example.issuetracker.dto.CommentCreateRequest;
import com.example.issuetracker.entity.Comment;
import com.example.issuetracker.entity.Issue;
import com.example.issuetracker.entity.User;
import com.example.issuetracker.repository.CommentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final IssueService issueService;
    private final UserService userService;

    public CommentService(CommentRepository commentRepository,
                          IssueService issueService,
                          UserService userService) {
        this.commentRepository = commentRepository;
        this.issueService = issueService;
        this.userService = userService;
    }

    public Comment addComment(Long issueId, CommentCreateRequest request) {
        Issue issue = issueService.findById(issueId);
        User author = userService.findById(request.getAuthorId());

        Comment comment = new Comment();
        comment.setIssue(issue);
        comment.setAuthor(author);
        comment.setText(request.getText());
        return commentRepository.save(comment);
    }

    public List<Comment> getComments(Long issueId) {
        return commentRepository.findByIssueId(issueId);
    }
}



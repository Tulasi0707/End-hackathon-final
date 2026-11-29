package com.eduassess.feedback_service.controller;

import com.eduassess.feedback_service.dto.FeedbackResponse;
import com.eduassess.feedback_service.service.FeedbackService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback/student")
public class StudentFeedbackController {

    private final FeedbackService feedbackService;

    public StudentFeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping("/my-feedback")
    public ResponseEntity<List<FeedbackResponse>> getMyFeedback(
            Authentication authentication,
            HttpServletRequest request) {
        String studentUsername = authentication.getName();
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.getMyPublishedFeedback(studentUsername, authHeader));
    }

    @GetMapping("/{feedbackId}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(
            @PathVariable Long feedbackId,
            Authentication authentication,
            HttpServletRequest request) {
        String studentUsername = authentication.getName();
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.getStudentFeedbackById(feedbackId, studentUsername, authHeader));
    }

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<FeedbackResponse> getFeedbackBySubmissionId(
            @PathVariable Long submissionId,
            Authentication authentication,
            HttpServletRequest request) {
        String studentUsername = authentication.getName();
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.getStudentFeedbackBySubmissionId(submissionId, studentUsername, authHeader));
    }
}

package com.eduassess.feedback_service.controller;

import com.eduassess.feedback_service.dto.FeedbackRequest;
import com.eduassess.feedback_service.dto.FeedbackResponse;
import com.eduassess.feedback_service.dto.TeacherExamSummaryResponse;
import com.eduassess.feedback_service.dto.TeacherSubmissionReviewResponse;
import com.eduassess.feedback_service.dto.TeacherSubmissionSummaryResponse;
import com.eduassess.feedback_service.service.FeedbackService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback/teacher")
public class TeacherFeedbackController {

    private final FeedbackService feedbackService;

    public TeacherFeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping("/exams")
    public ResponseEntity<List<TeacherExamSummaryResponse>> getExams(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.getTeacherExams(authHeader));
    }

    @GetMapping("/exams/{examId}/submissions")
    public ResponseEntity<List<TeacherSubmissionSummaryResponse>> getExamSubmissions(
            @PathVariable Long examId,
            HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.getTeacherExamSubmissions(examId, authHeader));
    }

    @GetMapping("/submissions/{submissionId}")
    public ResponseEntity<TeacherSubmissionReviewResponse> getSubmissionReview(
            @PathVariable Long submissionId,
            HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.getTeacherSubmissionReview(submissionId, authHeader));
    }

    @PostMapping("/submissions/{submissionId}")
    public ResponseEntity<FeedbackResponse> createFeedback(
            @PathVariable Long submissionId,
            @Valid @RequestBody FeedbackRequest body,
            Authentication authentication,
            HttpServletRequest request) {
        String reviewerUsername = authentication.getName();
        String authHeader = request.getHeader("Authorization");
        FeedbackResponse created = feedbackService.createFeedback(submissionId, body, reviewerUsername, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{feedbackId}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable Long feedbackId,
            @Valid @RequestBody FeedbackRequest body,
            Authentication authentication,
            HttpServletRequest request) {
        String reviewerUsername = authentication.getName();
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.updateFeedback(feedbackId, body, reviewerUsername, authHeader));
    }

    @PostMapping("/{feedbackId}/publish")
    public ResponseEntity<FeedbackResponse> publishFeedback(
            @PathVariable Long feedbackId,
            Authentication authentication,
            HttpServletRequest request) {
        String reviewerUsername = authentication.getName();
        String authHeader = request.getHeader("Authorization");
        return ResponseEntity.ok(feedbackService.publishFeedback(feedbackId, reviewerUsername, authHeader));
    }
}

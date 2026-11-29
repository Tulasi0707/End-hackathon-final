package com.eduassess.feedback_service.dto;

import java.time.LocalDateTime;

public class TeacherSubmissionSummaryResponse {

    private Long id;
    private Long submissionId;
    private Long attemptId;
    private Long examId;
    private String examTitle;
    private Integer examTotalMarks;
    private Integer examDuration;
    private Long studentId;
    private String studentUsername;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private String status;
    private LocalDateTime evaluatedAt;

    private Long feedbackId;
    private String feedbackStatus;
    private String reviewerId;
    private LocalDateTime feedbackUpdatedAt;
    private LocalDateTime feedbackPublishedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }

    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public Integer getExamTotalMarks() { return examTotalMarks; }
    public void setExamTotalMarks(Integer examTotalMarks) { this.examTotalMarks = examTotalMarks; }

    public Integer getExamDuration() { return examDuration; }
    public void setExamDuration(Integer examDuration) { this.examDuration = examDuration; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentUsername() { return studentUsername; }
    public void setStudentUsername(String studentUsername) { this.studentUsername = studentUsername; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Integer getTotalMarks() { return totalMarks; }
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }

    public Long getFeedbackId() { return feedbackId; }
    public void setFeedbackId(Long feedbackId) { this.feedbackId = feedbackId; }

    public String getFeedbackStatus() { return feedbackStatus; }
    public void setFeedbackStatus(String feedbackStatus) { this.feedbackStatus = feedbackStatus; }

    public String getReviewerId() { return reviewerId; }
    public void setReviewerId(String reviewerId) { this.reviewerId = reviewerId; }

    public LocalDateTime getFeedbackUpdatedAt() { return feedbackUpdatedAt; }
    public void setFeedbackUpdatedAt(LocalDateTime feedbackUpdatedAt) { this.feedbackUpdatedAt = feedbackUpdatedAt; }

    public LocalDateTime getFeedbackPublishedAt() { return feedbackPublishedAt; }
    public void setFeedbackPublishedAt(LocalDateTime feedbackPublishedAt) { this.feedbackPublishedAt = feedbackPublishedAt; }
}

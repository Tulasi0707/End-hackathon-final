package com.eduassess.feedback_service.dto;

import com.eduassess.feedback_service.entity.Feedback;
import com.eduassess.feedback_service.entity.FeedbackStatus;

import java.time.LocalDateTime;
import java.util.List;

public class FeedbackResponse {

    private Long id;
    private Long submissionId;
    private Long examId;
    private Long studentId;
    private String studentUsername;
    private String reviewerId;
    private String overallPerformance;
    private String overallComment;
    private String generalRemarks;
    private String strengths;
    private String areasForImprovement;
    private String recommendedTopics;
    private FeedbackStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;

    private String examTitle;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private String evaluationStatus;
    private LocalDateTime evaluatedAt;

    private List<QuestionFeedbackResponse> questionFeedbacks;

    public FeedbackResponse() {
    }

    public static FeedbackResponse fromEntity(Feedback entity) {
        FeedbackResponse dto = new FeedbackResponse();
        dto.id = entity.getId();
        dto.submissionId = entity.getSubmissionId();
        dto.examId = entity.getExamId();
        dto.studentId = entity.getStudentId();
        dto.studentUsername = entity.getStudentUsername();
        dto.reviewerId = entity.getReviewerId();
        dto.overallPerformance = entity.getOverallPerformance();
        dto.overallComment = entity.getOverallComment();
        dto.generalRemarks = entity.getOverallComment();
        dto.strengths = entity.getStrengths();
        dto.areasForImprovement = entity.getAreasForImprovement();
        dto.recommendedTopics = entity.getRecommendedTopics();
        dto.status = entity.getStatus();
        dto.createdAt = entity.getCreatedAt();
        dto.updatedAt = entity.getUpdatedAt();
        dto.publishedAt = entity.getPublishedAt();
        dto.questionFeedbacks = entity.getQuestionFeedbacks() == null
                ? List.of()
                : entity.getQuestionFeedbacks().stream()
                        .map(QuestionFeedbackResponse::fromEntity)
                        .toList();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentUsername() { return studentUsername; }
    public void setStudentUsername(String studentUsername) { this.studentUsername = studentUsername; }

    public String getReviewerId() { return reviewerId; }
    public void setReviewerId(String reviewerId) { this.reviewerId = reviewerId; }

    public String getOverallPerformance() { return overallPerformance; }
    public void setOverallPerformance(String overallPerformance) { this.overallPerformance = overallPerformance; }

    public String getOverallComment() { return overallComment; }
    public void setOverallComment(String overallComment) { this.overallComment = overallComment; }

    public String getGeneralRemarks() { return generalRemarks; }
    public void setGeneralRemarks(String generalRemarks) { this.generalRemarks = generalRemarks; }

    public String getStrengths() { return strengths; }
    public void setStrengths(String strengths) { this.strengths = strengths; }

    public String getAreasForImprovement() { return areasForImprovement; }
    public void setAreasForImprovement(String areasForImprovement) { this.areasForImprovement = areasForImprovement; }

    public String getRecommendedTopics() { return recommendedTopics; }
    public void setRecommendedTopics(String recommendedTopics) { this.recommendedTopics = recommendedTopics; }

    public FeedbackStatus getStatus() { return status; }
    public void setStatus(FeedbackStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Integer getTotalMarks() { return totalMarks; }
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }

    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }

    public String getEvaluationStatus() { return evaluationStatus; }
    public void setEvaluationStatus(String evaluationStatus) { this.evaluationStatus = evaluationStatus; }

    public LocalDateTime getEvaluatedAt() { return evaluatedAt; }
    public void setEvaluatedAt(LocalDateTime evaluatedAt) { this.evaluatedAt = evaluatedAt; }

    public List<QuestionFeedbackResponse> getQuestionFeedbacks() { return questionFeedbacks; }
    public void setQuestionFeedbacks(List<QuestionFeedbackResponse> questionFeedbacks) { this.questionFeedbacks = questionFeedbacks; }
}

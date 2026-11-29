package com.eduassess.feedback_service.dto;

import java.time.LocalDateTime;

public class TeacherExamSummaryResponse {

    private Long id;
    private Long examId;
    private String title;
    private String description;
    private Integer durationMinutes;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalMarks;
    private Boolean published;
    private LocalDateTime createdAt;

    private int evaluatedCount;
    private int pendingFeedbackCount;
    private int draftFeedbackCount;
    private int publishedFeedbackCount;
    private LocalDateTime lastEvaluatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public Integer getTotalMarks() { return totalMarks; }
    public void setTotalMarks(Integer totalMarks) { this.totalMarks = totalMarks; }

    public Boolean getPublished() { return published; }
    public void setPublished(Boolean published) { this.published = published; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getEvaluatedCount() { return evaluatedCount; }
    public void setEvaluatedCount(int evaluatedCount) { this.evaluatedCount = evaluatedCount; }

    public int getPendingFeedbackCount() { return pendingFeedbackCount; }
    public void setPendingFeedbackCount(int pendingFeedbackCount) { this.pendingFeedbackCount = pendingFeedbackCount; }

    public int getDraftFeedbackCount() { return draftFeedbackCount; }
    public void setDraftFeedbackCount(int draftFeedbackCount) { this.draftFeedbackCount = draftFeedbackCount; }

    public int getPublishedFeedbackCount() { return publishedFeedbackCount; }
    public void setPublishedFeedbackCount(int publishedFeedbackCount) { this.publishedFeedbackCount = publishedFeedbackCount; }

    public LocalDateTime getLastEvaluatedAt() { return lastEvaluatedAt; }
    public void setLastEvaluatedAt(LocalDateTime lastEvaluatedAt) { this.lastEvaluatedAt = lastEvaluatedAt; }
}

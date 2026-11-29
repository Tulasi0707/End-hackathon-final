package com.eduassess.feedback_service.dto.external;

import java.time.LocalDateTime;
import java.util.List;

public class AttemptDetailDTO {
    private Long attemptId;
    private Long examId;
    private String studentUsername;
    private LocalDateTime startTime;
    private LocalDateTime submittedAt;
    private String status;
    private List<SubmissionAnswerDTO> answers;

    public Long getAttemptId() { return attemptId; }
    public void setAttemptId(Long attemptId) { this.attemptId = attemptId; }

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }

    public String getStudentUsername() { return studentUsername; }
    public void setStudentUsername(String studentUsername) { this.studentUsername = studentUsername; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<SubmissionAnswerDTO> getAnswers() { return answers; }
    public void setAnswers(List<SubmissionAnswerDTO> answers) { this.answers = answers; }
}

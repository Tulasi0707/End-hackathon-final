package com.eduassess.feedback_service.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "question_feedbacks",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_qf_feedback_question", columnNames = {"feedback_id", "question_id"})
    }
)
public class QuestionFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "feedback_id", nullable = false)
    private Feedback feedback;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "teacher_comment", columnDefinition = "TEXT")
    private String teacherComment;

    @Column(name = "mistake_summary", columnDefinition = "TEXT")
    private String mistakeSummary;

    @Column(name = "mistake_explanation", columnDefinition = "TEXT")
    private String mistakeExplanation;

    @Column(name = "improvement_suggestion", columnDefinition = "TEXT")
    private String improvementSuggestion;

    @Column(name = "learning_reference", columnDefinition = "TEXT")
    private String learningReference;

    public QuestionFeedback() {
    }

    public Long getId() {
        return id;
    }

    public Feedback getFeedback() {
        return feedback;
    }

    public void setFeedback(Feedback feedback) {
        this.feedback = feedback;
    }

    public Long getFeedbackId() {
        return feedback != null ? feedback.getId() : null;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public String getMistakeSummary() {
        return mistakeSummary;
    }

    public void setMistakeSummary(String mistakeSummary) {
        this.mistakeSummary = mistakeSummary;
    }

    public String getMistakeExplanation() {
        return mistakeExplanation;
    }

    public void setMistakeExplanation(String mistakeExplanation) {
        this.mistakeExplanation = mistakeExplanation;
    }

    public String getImprovementSuggestion() {
        return improvementSuggestion;
    }

    public void setImprovementSuggestion(String improvementSuggestion) {
        this.improvementSuggestion = improvementSuggestion;
    }

    public String getLearningReference() {
        return learningReference;
    }

    public void setLearningReference(String learningReference) {
        this.learningReference = learningReference;
    }
}

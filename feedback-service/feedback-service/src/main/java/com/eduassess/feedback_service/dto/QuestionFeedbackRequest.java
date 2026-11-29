package com.eduassess.feedback_service.dto;

import jakarta.validation.constraints.NotNull;

public class QuestionFeedbackRequest {

    @NotNull(message = "questionId is required for each question feedback item")
    private Long questionId;

    private String teacherComment;
    private String comment;

    private String mistakeSummary;

    private String mistakeExplanation;
    private String explanation;

    private String improvementSuggestion;
    private String improvement;

    private String learningReference;
    private String reference;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getTeacherComment() { return teacherComment; }
    public void setTeacherComment(String teacherComment) { this.teacherComment = teacherComment; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getMistakeSummary() { return mistakeSummary; }
    public void setMistakeSummary(String mistakeSummary) { this.mistakeSummary = mistakeSummary; }

    public String getMistakeExplanation() { return mistakeExplanation; }
    public void setMistakeExplanation(String mistakeExplanation) { this.mistakeExplanation = mistakeExplanation; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getImprovementSuggestion() { return improvementSuggestion; }
    public void setImprovementSuggestion(String improvementSuggestion) { this.improvementSuggestion = improvementSuggestion; }

    public String getImprovement() { return improvement; }
    public void setImprovement(String improvement) { this.improvement = improvement; }

    public String getLearningReference() { return learningReference; }
    public void setLearningReference(String learningReference) { this.learningReference = learningReference; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String resolveTeacherComment() {
        return firstNonBlank(teacherComment, comment);
    }

    public String resolveMistakeExplanation() {
        return firstNonBlank(mistakeExplanation, explanation);
    }

    public String resolveImprovementSuggestion() {
        return firstNonBlank(improvementSuggestion, improvement);
    }

    public String resolveLearningReference() {
        return firstNonBlank(learningReference, reference);
    }

    public boolean hasAnyContent() {
        return isNotBlank(resolveTeacherComment())
                || isNotBlank(mistakeSummary)
                || isNotBlank(resolveMistakeExplanation())
                || isNotBlank(resolveImprovementSuggestion())
                || isNotBlank(resolveLearningReference());
    }

    private static String firstNonBlank(String primary, String fallback) {
        if (isNotBlank(primary)) {
            return primary.trim();
        }
        return isNotBlank(fallback) ? fallback.trim() : null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

package com.eduassess.feedback_service.dto;

import com.eduassess.feedback_service.entity.QuestionFeedback;

public class QuestionFeedbackResponse {

    private Long id;
    private Long feedbackId;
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

    public QuestionFeedbackResponse() {
    }

    public static QuestionFeedbackResponse fromEntity(QuestionFeedback entity) {
        QuestionFeedbackResponse dto = new QuestionFeedbackResponse();
        dto.id = entity.getId();
        dto.feedbackId = entity.getFeedbackId();
        dto.questionId = entity.getQuestionId();
        dto.teacherComment = entity.getTeacherComment();
        dto.comment = entity.getTeacherComment();
        dto.mistakeSummary = entity.getMistakeSummary();
        dto.mistakeExplanation = entity.getMistakeExplanation();
        dto.explanation = entity.getMistakeExplanation();
        dto.improvementSuggestion = entity.getImprovementSuggestion();
        dto.improvement = entity.getImprovementSuggestion();
        dto.learningReference = entity.getLearningReference();
        dto.reference = entity.getLearningReference();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getFeedbackId() { return feedbackId; }
    public void setFeedbackId(Long feedbackId) { this.feedbackId = feedbackId; }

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
}

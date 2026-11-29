package com.eduassess.feedback_service.dto;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

public class FeedbackRequest {

    private String overallPerformance;
    private String overallComment;
    private String generalRemarks;
    private String strengths;
    private String areasForImprovement;
    private String recommendedTopics;

    @Valid
    private List<QuestionFeedbackRequest> questionFeedbacks = new ArrayList<>();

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

    public List<QuestionFeedbackRequest> getQuestionFeedbacks() { return questionFeedbacks; }
    public void setQuestionFeedbacks(List<QuestionFeedbackRequest> questionFeedbacks) {
        this.questionFeedbacks = questionFeedbacks != null ? questionFeedbacks : new ArrayList<>();
    }

    public String resolveOverallComment() {
        if (isNotBlank(overallComment)) {
            return overallComment.trim();
        }
        return isNotBlank(generalRemarks) ? generalRemarks.trim() : null;
    }

    public boolean hasAnyContent() {
        boolean hasOverall = isNotBlank(overallPerformance)
                || isNotBlank(resolveOverallComment())
                || isNotBlank(strengths)
                || isNotBlank(areasForImprovement)
                || isNotBlank(recommendedTopics);

        boolean hasQuestion = questionFeedbacks != null
                && questionFeedbacks.stream().anyMatch(QuestionFeedbackRequest::hasAnyContent);

        return hasOverall || hasQuestion;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

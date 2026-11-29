package com.eduassess.feedback_service.dto;

import com.eduassess.feedback_service.dto.external.AttemptDetailDTO;
import com.eduassess.feedback_service.dto.external.EvaluationResultDTO;
import com.eduassess.feedback_service.dto.external.ExamDTO;

import java.util.List;

public class TeacherSubmissionReviewResponse {

    private Long submissionId;
    private ExamDTO exam;
    private AttemptDetailDTO attempt;
    private EvaluationResultDTO evaluation;
    private List<ReviewQuestionDTO> questions;
    private FeedbackResponse feedback;

    public static class ReviewQuestionDTO {
        private Long id;
        private Long examId;
        private String questionText;
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
        private Integer marks;
        private String correctAnswer;
        private String selectedAnswer;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public Long getExamId() { return examId; }
        public void setExamId(Long examId) { this.examId = examId; }

        public String getQuestionText() { return questionText; }
        public void setQuestionText(String questionText) { this.questionText = questionText; }

        public String getOptionA() { return optionA; }
        public void setOptionA(String optionA) { this.optionA = optionA; }

        public String getOptionB() { return optionB; }
        public void setOptionB(String optionB) { this.optionB = optionB; }

        public String getOptionC() { return optionC; }
        public void setOptionC(String optionC) { this.optionC = optionC; }

        public String getOptionD() { return optionD; }
        public void setOptionD(String optionD) { this.optionD = optionD; }

        public Integer getMarks() { return marks; }
        public void setMarks(Integer marks) { this.marks = marks; }

        public String getCorrectAnswer() { return correctAnswer; }
        public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

        public String getSelectedAnswer() { return selectedAnswer; }
        public void setSelectedAnswer(String selectedAnswer) { this.selectedAnswer = selectedAnswer; }
    }

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }

    public ExamDTO getExam() { return exam; }
    public void setExam(ExamDTO exam) { this.exam = exam; }

    public AttemptDetailDTO getAttempt() { return attempt; }
    public void setAttempt(AttemptDetailDTO attempt) { this.attempt = attempt; }

    public EvaluationResultDTO getEvaluation() { return evaluation; }
    public void setEvaluation(EvaluationResultDTO evaluation) { this.evaluation = evaluation; }

    public List<ReviewQuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<ReviewQuestionDTO> questions) { this.questions = questions; }

    public FeedbackResponse getFeedback() { return feedback; }
    public void setFeedback(FeedbackResponse feedback) { this.feedback = feedback; }
}

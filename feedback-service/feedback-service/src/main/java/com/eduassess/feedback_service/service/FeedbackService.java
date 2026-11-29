package com.eduassess.feedback_service.service;

import com.eduassess.feedback_service.dto.FeedbackRequest;
import com.eduassess.feedback_service.dto.FeedbackResponse;
import com.eduassess.feedback_service.dto.QuestionFeedbackRequest;
import com.eduassess.feedback_service.dto.TeacherExamSummaryResponse;
import com.eduassess.feedback_service.dto.TeacherSubmissionReviewResponse;
import com.eduassess.feedback_service.dto.TeacherSubmissionSummaryResponse;
import com.eduassess.feedback_service.dto.external.AttemptDetailDTO;
import com.eduassess.feedback_service.dto.external.EvaluationResultDTO;
import com.eduassess.feedback_service.dto.external.ExamDTO;
import com.eduassess.feedback_service.dto.external.InternalQuestionAnswerDTO;
import com.eduassess.feedback_service.dto.external.QuestionDTO;
import com.eduassess.feedback_service.dto.external.SubmissionAnswerDTO;
import com.eduassess.feedback_service.entity.Feedback;
import com.eduassess.feedback_service.entity.FeedbackStatus;
import com.eduassess.feedback_service.entity.QuestionFeedback;
import com.eduassess.feedback_service.exception.BadRequestException;
import com.eduassess.feedback_service.exception.ConflictException;
import com.eduassess.feedback_service.exception.ForbiddenException;
import com.eduassess.feedback_service.exception.ResourceNotFoundException;
import com.eduassess.feedback_service.repository.FeedbackRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final ExternalIntegrationService externalIntegrationService;
    private final EntityManager entityManager;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            ExternalIntegrationService externalIntegrationService,
            EntityManager entityManager) {
        this.feedbackRepository = feedbackRepository;
        this.externalIntegrationService = externalIntegrationService;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<TeacherExamSummaryResponse> getTeacherExams(String authHeader) {
        List<ExamDTO> exams = externalIntegrationService.getAllExams(authHeader);
        List<TeacherExamSummaryResponse> summaries = new ArrayList<>();

        for (ExamDTO exam : exams) {
            List<EvaluationResultDTO> results = externalIntegrationService
                    .getEvaluationResultsByExamId(exam.getId(), authHeader);
            List<Feedback> feedbacks = feedbackRepository.findByExamId(exam.getId());

            int draftCount = (int) feedbacks.stream()
                    .filter(f -> f.getStatus() == FeedbackStatus.DRAFT)
                    .count();
            int publishedCount = (int) feedbacks.stream()
                    .filter(f -> f.getStatus() == FeedbackStatus.PUBLISHED)
                    .count();
            int evaluatedCount = results.size();
            int pendingCount = Math.max(0, evaluatedCount - draftCount - publishedCount);

            LocalDateTime lastEvaluatedAt = results.stream()
                    .map(EvaluationResultDTO::getEvaluatedAt)
                    .filter(dt -> dt != null)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            TeacherExamSummaryResponse item = new TeacherExamSummaryResponse();
            item.setId(exam.getId());
            item.setExamId(exam.getId());
            item.setTitle(exam.getTitle());
            item.setDescription(exam.getDescription());
            item.setDurationMinutes(exam.getDurationMinutes());
            item.setStartTime(exam.getStartTime());
            item.setEndTime(exam.getEndTime());
            item.setTotalMarks(exam.getTotalMarks());
            item.setPublished(exam.getPublished());
            item.setCreatedAt(exam.getCreatedAt());
            item.setEvaluatedCount(evaluatedCount);
            item.setDraftFeedbackCount(draftCount);
            item.setPublishedFeedbackCount(publishedCount);
            item.setPendingFeedbackCount(pendingCount);
            item.setLastEvaluatedAt(lastEvaluatedAt);
            summaries.add(item);
        }

        return summaries;
    }

    @Transactional(readOnly = true)
    public List<TeacherSubmissionSummaryResponse> getTeacherExamSubmissions(Long examId, String authHeader) {
        ExamDTO exam = externalIntegrationService.getExamById(examId, authHeader);
        List<EvaluationResultDTO> results = externalIntegrationService.getEvaluationResultsByExamId(examId, authHeader);
        List<Feedback> feedbacks = feedbackRepository.findByExamId(examId);

        Map<Long, Feedback> feedbackBySubmission = feedbacks.stream()
                .collect(Collectors.toMap(Feedback::getSubmissionId, f -> f, (a, b) -> a));

        List<TeacherSubmissionSummaryResponse> response = new ArrayList<>();
        for (EvaluationResultDTO result : results) {
            Long submissionId = result.getAttemptId();
            Feedback existingFeedback = submissionId != null ? feedbackBySubmission.get(submissionId) : null;

            TeacherSubmissionSummaryResponse item = new TeacherSubmissionSummaryResponse();
            item.setId(result.getId());
            item.setSubmissionId(submissionId);
            item.setAttemptId(submissionId);
            item.setExamId(exam.getId());
            item.setExamTitle(exam.getTitle());
            item.setExamTotalMarks(exam.getTotalMarks());
            item.setExamDuration(exam.getDurationMinutes());
            item.setStudentId(result.getStudentId());
            item.setStudentUsername(result.getStudentUsername());
            item.setScore(result.getScore());
            item.setTotalMarks(result.getTotalMarks());
            item.setPercentage(result.getPercentage());
            item.setStatus(result.getStatus());
            item.setEvaluatedAt(result.getEvaluatedAt());

            if (existingFeedback != null) {
                item.setFeedbackId(existingFeedback.getId());
                item.setFeedbackStatus(existingFeedback.getStatus().name());
                item.setReviewerId(existingFeedback.getReviewerId());
                item.setFeedbackUpdatedAt(existingFeedback.getUpdatedAt());
                item.setFeedbackPublishedAt(existingFeedback.getPublishedAt());
            } else {
                item.setFeedbackStatus("PENDING");
            }
            response.add(item);
        }

        response.sort(Comparator.comparing(
                TeacherSubmissionSummaryResponse::getEvaluatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return response;
    }

    @Transactional(readOnly = true)
    public TeacherSubmissionReviewResponse getTeacherSubmissionReview(Long submissionId, String authHeader) {
        AttemptDetailDTO attempt = externalIntegrationService.getAttemptById(submissionId, authHeader);
        EvaluationResultDTO evaluation = externalIntegrationService
                .getEvaluationResultByAttemptIdSafe(submissionId, authHeader)
                .orElse(null);

        Long examId = attempt.getExamId() != null
                ? attempt.getExamId()
                : (evaluation != null ? evaluation.getExamId() : null);

        if (examId == null) {
            throw new ResourceNotFoundException("Exam reference not found for submission: " + submissionId);
        }

        ExamDTO exam = externalIntegrationService.getExamById(examId, authHeader);
        List<QuestionDTO> questions = externalIntegrationService.getQuestionsByExamId(examId, authHeader);
        List<InternalQuestionAnswerDTO> internalAnswers = externalIntegrationService.getInternalQuestionAnswers(examId);

        Map<Long, String> correctAnswerMap = new HashMap<>();
        for (InternalQuestionAnswerDTO ans : internalAnswers) {
            if (ans.getQuestionId() != null) {
                correctAnswerMap.put(ans.getQuestionId(), ans.getCorrectAnswer());
            }
        }

        Map<Long, String> selectedAnswerMap = new HashMap<>();
        if (attempt.getAnswers() != null) {
            for (SubmissionAnswerDTO ans : attempt.getAnswers()) {
                if (ans.getQuestionId() != null) {
                    selectedAnswerMap.put(ans.getQuestionId(), ans.getSelectedAnswer());
                }
            }
        }

        List<TeacherSubmissionReviewResponse.ReviewQuestionDTO> reviewQuestions = questions.stream()
                .map(q -> {
                    TeacherSubmissionReviewResponse.ReviewQuestionDTO rq = new TeacherSubmissionReviewResponse.ReviewQuestionDTO();
                    rq.setId(q.getId());
                    rq.setExamId(q.getExamId());
                    rq.setQuestionText(q.getQuestionText());
                    rq.setOptionA(q.getOptionA());
                    rq.setOptionB(q.getOptionB());
                    rq.setOptionC(q.getOptionC());
                    rq.setOptionD(q.getOptionD());
                    rq.setMarks(q.getMarks());
                    rq.setCorrectAnswer(correctAnswerMap.get(q.getId()));
                    rq.setSelectedAnswer(selectedAnswerMap.get(q.getId()));
                    return rq;
                })
                .toList();

        FeedbackResponse feedbackResponse = feedbackRepository.findBySubmissionId(submissionId)
                .map(fb -> enrichFeedbackResponse(fb, exam, evaluation))
                .orElse(null);

        TeacherSubmissionReviewResponse review = new TeacherSubmissionReviewResponse();
        review.setSubmissionId(submissionId);
        review.setExam(exam);
        review.setAttempt(attempt);
        review.setEvaluation(evaluation);
        review.setQuestions(reviewQuestions);
        review.setFeedback(feedbackResponse);
        return review;
    }

    @Transactional
    public FeedbackResponse createFeedback(
            Long submissionId,
            FeedbackRequest request,
            String reviewerUsername,
            String authHeader) {

        if (feedbackRepository.existsBySubmissionId(submissionId)) {
            throw new ConflictException("Feedback already exists for submission id: " + submissionId);
        }

        if (request == null || !request.hasAnyContent()) {
            throw new BadRequestException("At least one overall or question-level feedback note is required");
        }

        AttemptDetailDTO attempt = externalIntegrationService.getAttemptById(submissionId, authHeader);
        if (!"SUBMITTED".equalsIgnoreCase(attempt.getStatus())) {
            throw new ConflictException("Feedback can only be created for submitted attempts (current status: " + attempt.getStatus() + ")");
        }

        if (attempt.getExamId() == null || attempt.getStudentUsername() == null || attempt.getStudentUsername().isBlank()) {
            throw new BadRequestException("Submission record is missing examId or student identity");
        }

        EvaluationResultDTO evaluation = externalIntegrationService
                .getEvaluationResultByAttemptIdSafe(submissionId, authHeader)
                .orElse(null);
        ExamDTO exam = externalIntegrationService.getExamByIdSafe(attempt.getExamId(), authHeader).orElse(null);

        validateQuestionFeedbackItems(attempt.getExamId(), request.getQuestionFeedbacks(), authHeader);

        Feedback feedback = new Feedback();
        feedback.setSubmissionId(submissionId);
        feedback.setExamId(attempt.getExamId());
        feedback.setStudentUsername(attempt.getStudentUsername());
        feedback.setStudentId(evaluation != null && evaluation.getStudentId() != null
                ? evaluation.getStudentId()
                : submissionId);
        feedback.setReviewerId(reviewerUsername);
        feedback.setStatus(FeedbackStatus.DRAFT);

        applyOverallFields(feedback, request);
        applyQuestionFeedbacks(feedback, request.getQuestionFeedbacks());

        Feedback saved = feedbackRepository.save(feedback);
        return enrichFeedbackResponse(saved, exam, evaluation);
    }

    @Transactional
    public FeedbackResponse updateFeedback(
            Long feedbackId,
            FeedbackRequest request,
            String reviewerUsername,
            String authHeader) {

        Feedback feedback = feedbackRepository.findWithQuestionsById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));

        if (feedback.getStatus() == FeedbackStatus.PUBLISHED) {
            throw new ConflictException("Published feedback cannot be modified");
        }

        if (request == null || !request.hasAnyContent()) {
            throw new BadRequestException("At least one overall or question-level feedback note is required");
        }

        validateQuestionFeedbackItems(feedback.getExamId(), request.getQuestionFeedbacks(), authHeader);

        feedback.setReviewerId(reviewerUsername);
        applyOverallFields(feedback, request);
        applyQuestionFeedbacks(feedback, request.getQuestionFeedbacks());

        Feedback saved = feedbackRepository.save(feedback);

        ExamDTO exam = externalIntegrationService.getExamByIdSafe(saved.getExamId(), authHeader).orElse(null);
        EvaluationResultDTO evaluation = externalIntegrationService
                .getEvaluationResultByAttemptIdSafe(saved.getSubmissionId(), authHeader)
                .orElse(null);

        return enrichFeedbackResponse(saved, exam, evaluation);
    }

    @Transactional
    public FeedbackResponse publishFeedback(Long feedbackId, String reviewerUsername, String authHeader) {
        Feedback feedback = feedbackRepository.findWithQuestionsById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));

        if (feedback.getStatus() == FeedbackStatus.PUBLISHED) {
            throw new ConflictException("Feedback is already published");
        }

        if (!hasFeedbackEntityContent(feedback)) {
            throw new BadRequestException("Cannot publish empty feedback; add overall or question-level comments first");
        }

        feedback.setReviewerId(reviewerUsername);
        feedback.setStatus(FeedbackStatus.PUBLISHED);
        feedback.setPublishedAt(LocalDateTime.now());

        Feedback saved = feedbackRepository.save(feedback);

        ExamDTO exam = externalIntegrationService.getExamByIdSafe(saved.getExamId(), authHeader).orElse(null);
        EvaluationResultDTO evaluation = externalIntegrationService
                .getEvaluationResultByAttemptIdSafe(saved.getSubmissionId(), authHeader)
                .orElse(null);

        return enrichFeedbackResponse(saved, exam, evaluation);
    }

    @Transactional(readOnly = true)
    public List<FeedbackResponse> getMyPublishedFeedback(String studentUsername, String authHeader) {
        List<Feedback> publishedList = feedbackRepository
                .findByStudentUsernameIgnoreCaseAndStatusOrderByPublishedAtDesc(
                        studentUsername,
                        FeedbackStatus.PUBLISHED
                );

        return publishedList.stream()
                .map(fb -> {
                    ExamDTO exam = externalIntegrationService.getExamByIdSafe(fb.getExamId(), authHeader).orElse(null);
                    EvaluationResultDTO evaluation = externalIntegrationService
                            .getEvaluationResultByAttemptIdSafe(fb.getSubmissionId(), authHeader)
                            .orElse(null);
                    return enrichFeedbackResponse(fb, exam, evaluation);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getStudentFeedbackById(Long feedbackId, String studentUsername, String authHeader) {
        Feedback feedback = feedbackRepository.findWithQuestionsById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found with id: " + feedbackId));

        return validateAndEnrichStudentFeedback(feedback, studentUsername, authHeader);
    }

    @Transactional(readOnly = true)
    public FeedbackResponse getStudentFeedbackBySubmissionId(Long submissionId, String studentUsername, String authHeader) {
        Feedback feedback = feedbackRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for submission id: " + submissionId));

        return validateAndEnrichStudentFeedback(feedback, studentUsername, authHeader);
    }

    private FeedbackResponse validateAndEnrichStudentFeedback(
            Feedback feedback,
            String studentUsername,
            String authHeader) {

        if (!feedback.getStudentUsername().equalsIgnoreCase(studentUsername)) {
            throw new ForbiddenException("Access denied: Feedback does not belong to user " + studentUsername);
        }

        if (feedback.getStatus() != FeedbackStatus.PUBLISHED) {
            throw new ForbiddenException("Feedback has not been published yet");
        }

        ExamDTO exam = externalIntegrationService.getExamByIdSafe(feedback.getExamId(), authHeader).orElse(null);
        EvaluationResultDTO evaluation = externalIntegrationService
                .getEvaluationResultByAttemptIdSafe(feedback.getSubmissionId(), authHeader)
                .orElse(null);

        return enrichFeedbackResponse(feedback, exam, evaluation);
    }

    private void validateQuestionFeedbackItems(
            Long examId,
            List<QuestionFeedbackRequest> items,
            String authHeader) {

        if (items == null || items.isEmpty()) {
            return;
        }

        List<QuestionDTO> examQuestions = externalIntegrationService.getQuestionsByExamId(examId, authHeader);
        Set<Long> validQuestionIds = examQuestions.stream()
                .map(QuestionDTO::getId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        Set<Long> seenQuestionIds = new HashSet<>();
        for (QuestionFeedbackRequest item : items) {
            Long qId = item.getQuestionId();
            if (qId == null) {
                throw new BadRequestException("questionId is required for each question feedback item");
            }
            if (!seenQuestionIds.add(qId)) {
                throw new BadRequestException("Duplicate questionId in feedback payload: " + qId);
            }
            if (!validQuestionIds.contains(qId)) {
                throw new BadRequestException("Invalid questionId " + qId + " for exam " + examId);
            }
        }
    }

    private void applyOverallFields(Feedback feedback, FeedbackRequest request) {
        feedback.setOverallPerformance(trimToNull(request.getOverallPerformance()));
        feedback.setOverallComment(trimToNull(request.resolveOverallComment()));
        feedback.setStrengths(trimToNull(request.getStrengths()));
        feedback.setAreasForImprovement(trimToNull(request.getAreasForImprovement()));
        feedback.setRecommendedTopics(trimToNull(request.getRecommendedTopics()));
    }

    private void applyQuestionFeedbacks(Feedback feedback, List<QuestionFeedbackRequest> items) {
        Map<Long, QuestionFeedback> existingByQuestionId = new HashMap<>();
        for (QuestionFeedback existing : feedback.getQuestionFeedbacks()) {
            existingByQuestionId.put(existing.getQuestionId(), existing);
        }

        Set<Long> retainedQuestionIds = new HashSet<>();
        if (items != null) {
            for (QuestionFeedbackRequest req : items) {
                if (!req.hasAnyContent()) {
                    continue;
                }
                Long qId = req.getQuestionId();
                retainedQuestionIds.add(qId);

                QuestionFeedback qf = existingByQuestionId.get(qId);
                if (qf == null) {
                    qf = new QuestionFeedback();
                    qf.setQuestionId(qId);
                    feedback.addQuestionFeedback(qf);
                }
                qf.setTeacherComment(trimToNull(req.resolveTeacherComment()));
                qf.setMistakeSummary(trimToNull(req.getMistakeSummary()));
                qf.setMistakeExplanation(trimToNull(req.resolveMistakeExplanation()));
                qf.setImprovementSuggestion(trimToNull(req.resolveImprovementSuggestion()));
                qf.setLearningReference(trimToNull(req.resolveLearningReference()));
            }
        }

        boolean removed = feedback.getQuestionFeedbacks()
                .removeIf(qf -> !retainedQuestionIds.contains(qf.getQuestionId()));

        if (removed && feedback.getId() != null) {
            entityManager.flush();
        }
    }

    private boolean hasFeedbackEntityContent(Feedback feedback) {
        boolean hasOverall = isNotBlank(feedback.getOverallPerformance())
                || isNotBlank(feedback.getOverallComment())
                || isNotBlank(feedback.getStrengths())
                || isNotBlank(feedback.getAreasForImprovement())
                || isNotBlank(feedback.getRecommendedTopics());

        boolean hasQuestion = feedback.getQuestionFeedbacks() != null
                && feedback.getQuestionFeedbacks().stream().anyMatch(qf ->
                        isNotBlank(qf.getTeacherComment())
                                || isNotBlank(qf.getMistakeSummary())
                                || isNotBlank(qf.getMistakeExplanation())
                                || isNotBlank(qf.getImprovementSuggestion())
                                || isNotBlank(qf.getLearningReference())
                );

        return hasOverall || hasQuestion;
    }

    private FeedbackResponse enrichFeedbackResponse(
            Feedback feedback,
            ExamDTO exam,
            EvaluationResultDTO evaluation) {

        FeedbackResponse response = FeedbackResponse.fromEntity(feedback);
        if (exam != null) {
            response.setExamTitle(exam.getTitle());
        }
        if (evaluation != null) {
            response.setScore(evaluation.getScore());
            response.setTotalMarks(evaluation.getTotalMarks());
            response.setPercentage(evaluation.getPercentage());
            response.setEvaluationStatus(evaluation.getStatus());
            response.setEvaluatedAt(evaluation.getEvaluatedAt());
        }
        return response;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}

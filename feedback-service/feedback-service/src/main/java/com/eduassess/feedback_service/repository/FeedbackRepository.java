package com.eduassess.feedback_service.repository;

import com.eduassess.feedback_service.entity.Feedback;
import com.eduassess.feedback_service.entity.FeedbackStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    boolean existsBySubmissionId(Long submissionId);

    @EntityGraph(attributePaths = "questionFeedbacks")
    Optional<Feedback> findBySubmissionId(Long submissionId);

    @EntityGraph(attributePaths = "questionFeedbacks")
    Optional<Feedback> findWithQuestionsById(Long id);

    List<Feedback> findByExamId(Long examId);

    @EntityGraph(attributePaths = "questionFeedbacks")
    List<Feedback> findByStudentUsernameIgnoreCaseAndStatusOrderByPublishedAtDesc(
            String studentUsername,
            FeedbackStatus status
    );

    @EntityGraph(attributePaths = "questionFeedbacks")
    Optional<Feedback> findBySubmissionIdAndStatus(Long submissionId, FeedbackStatus status);
}

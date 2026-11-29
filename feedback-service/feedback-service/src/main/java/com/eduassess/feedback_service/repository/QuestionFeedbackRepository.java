package com.eduassess.feedback_service.repository;

import com.eduassess.feedback_service.entity.QuestionFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionFeedbackRepository extends JpaRepository<QuestionFeedback, Long> {

    List<QuestionFeedback> findByFeedbackId(Long feedbackId);
}

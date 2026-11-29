package com.eduassess.feedback_service;

import com.eduassess.feedback_service.dto.FeedbackRequest;
import com.eduassess.feedback_service.dto.QuestionFeedbackRequest;
import com.eduassess.feedback_service.dto.external.AttemptDetailDTO;
import com.eduassess.feedback_service.dto.external.EvaluationResultDTO;
import com.eduassess.feedback_service.dto.external.ExamDTO;
import com.eduassess.feedback_service.dto.external.InternalQuestionAnswerDTO;
import com.eduassess.feedback_service.dto.external.QuestionDTO;
import com.eduassess.feedback_service.exception.ResourceNotFoundException;
import com.eduassess.feedback_service.repository.FeedbackRepository;
import com.eduassess.feedback_service.service.ExternalIntegrationService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FeedbackSecurityAndWorkflowTest {

    @TestConfiguration
    static class StubExternalConfig {
        @Bean
        @Primary
        ExternalIntegrationService externalIntegrationService(RestTemplate restTemplate) {
            ExamDTO exam = new ExamDTO();
            exam.setId(10L);
            exam.setTitle("Distributed Systems Midterm");
            exam.setTotalMarks(10);
            exam.setDurationMinutes(60);
            exam.setPublished(true);

            QuestionDTO q1 = new QuestionDTO();
            q1.setId(101L);
            q1.setExamId(10L);
            q1.setQuestionText("What port does Eureka run on?");
            q1.setMarks(5);

            QuestionDTO q2 = new QuestionDTO();
            q2.setId(102L);
            q2.setExamId(10L);
            q2.setQuestionText("Which HTTP code means Forbidden?");
            q2.setMarks(5);

            AttemptDetailDTO aliceAttempt = new AttemptDetailDTO();
            aliceAttempt.setAttemptId(501L);
            aliceAttempt.setExamId(10L);
            aliceAttempt.setStudentUsername("alice_student");
            aliceAttempt.setStatus("SUBMITTED");
            aliceAttempt.setSubmittedAt(LocalDateTime.now());

            AttemptDetailDTO inProgressAttempt = new AttemptDetailDTO();
            inProgressAttempt.setAttemptId(502L);
            inProgressAttempt.setExamId(10L);
            inProgressAttempt.setStudentUsername("alice_student");
            inProgressAttempt.setStatus("IN_PROGRESS");

            EvaluationResultDTO aliceResult = new EvaluationResultDTO();
            aliceResult.setId(901L);
            aliceResult.setAttemptId(501L);
            aliceResult.setExamId(10L);
            aliceResult.setStudentId(501L);
            aliceResult.setStudentUsername("alice_student");
            aliceResult.setScore(5);
            aliceResult.setTotalMarks(10);
            aliceResult.setPercentage(50.0);
            aliceResult.setStatus("PASS");
            aliceResult.setEvaluatedAt(LocalDateTime.now());

            return new ExternalIntegrationService(restTemplate) {
                @Override
                public List<ExamDTO> getAllExams(String authHeader) {
                    return List.of(exam);
                }

                @Override
                public ExamDTO getExamById(Long examId, String authHeader) {
                    if (Long.valueOf(10L).equals(examId)) {
                        return exam;
                    }
                    throw new ResourceNotFoundException("Exam not found with id: " + examId);
                }

                @Override
                public Optional<ExamDTO> getExamByIdSafe(Long examId, String authHeader) {
                    return Long.valueOf(10L).equals(examId) ? Optional.of(exam) : Optional.empty();
                }

                @Override
                public List<QuestionDTO> getQuestionsByExamId(Long examId, String authHeader) {
                    return Long.valueOf(10L).equals(examId) ? List.of(q1, q2) : List.of();
                }

                @Override
                public List<InternalQuestionAnswerDTO> getInternalQuestionAnswers(Long examId) {
                    return List.of();
                }

                @Override
                public AttemptDetailDTO getAttemptById(Long submissionId, String authHeader) {
                    if (Long.valueOf(501L).equals(submissionId)) {
                        return aliceAttempt;
                    }
                    if (Long.valueOf(502L).equals(submissionId)) {
                        return inProgressAttempt;
                    }
                    throw new ResourceNotFoundException("Submission not found with id: " + submissionId);
                }

                @Override
                public List<EvaluationResultDTO> getEvaluationResultsByExamId(Long examId, String authHeader) {
                    return Long.valueOf(10L).equals(examId) ? List.of(aliceResult) : List.of();
                }

                @Override
                public Optional<EvaluationResultDTO> getEvaluationResultByAttemptIdSafe(Long attemptId, String authHeader) {
                    return Long.valueOf(501L).equals(attemptId) ? Optional.of(aliceResult) : Optional.empty();
                }
            };
        }
    }

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private String adminToken;
    private String studentAliceToken;
    private String studentBobToken;

    @BeforeEach
    void setUp() {
        feedbackRepository.deleteAll();
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        adminToken = generateJwt("admin_reviewer", "ADMIN");
        studentAliceToken = generateJwt("alice_student", "STUDENT");
        studentBobToken = generateJwt("bob_student", "STUDENT");
    }

    @Test
    void testUnauthenticatedAndRoleEnforcement() throws Exception {
        mockMvc.perform(get("/feedback/teacher/exams"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/feedback/student/my-feedback"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/feedback/teacher/exams")
                        .header("Authorization", "Bearer " + studentAliceToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/feedback/student/my-feedback")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void testFullLifecycleValidationAndStudentIsolation() throws Exception {
        FeedbackRequest createReq = buildSampleRequest("Solid progress overall", 101L, "Good answer on Q1");

        // 1. Missing submission -> 404
        mockMvc.perform(post("/feedback/teacher/submissions/9999")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isNotFound());

        // 2. In-progress submission -> 409
        mockMvc.perform(post("/feedback/teacher/submissions/502")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isConflict());

        // 3. Invalid questionId -> 400
        FeedbackRequest invalidQReq = buildSampleRequest("Overall comment", 7777L, "Bad question ID");
        mockMvc.perform(post("/feedback/teacher/submissions/501")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidQReq)))
                .andExpect(status().isBadRequest());

        // 4. Create valid DRAFT feedback -> 201
        MvcResult createResult = mockMvc.perform(post("/feedback/teacher/submissions/501")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.submissionId").value(501))
                .andExpect(jsonPath("$.studentUsername").value("alice_student"))
                .andExpect(jsonPath("$.reviewerId").value("admin_reviewer"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.questionFeedbacks[0].questionId").value(101))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long feedbackId = createdJson.get("id").asLong();

        // 5. Duplicate creation for same submission -> 409
        mockMvc.perform(post("/feedback/teacher/submissions/501")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isConflict());

        // 6. Student cannot see unpublished DRAFT feedback -> empty list & 403 on direct fetch
        mockMvc.perform(get("/feedback/student/my-feedback")
                        .header("Authorization", "Bearer " + studentAliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/feedback/student/" + feedbackId)
                        .header("Authorization", "Bearer " + studentAliceToken))
                .andExpect(status().isForbidden());

        // 7. Admin updates DRAFT feedback -> 200
        FeedbackRequest updateReq = buildSampleRequest("Updated overall comment", 102L, "Clarified HTTP 403 meaning");
        mockMvc.perform(put("/feedback/teacher/" + feedbackId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallComment").value("Updated overall comment"))
                .andExpect(jsonPath("$.questionFeedbacks.length()").value(1))
                .andExpect(jsonPath("$.questionFeedbacks[0].questionId").value(102));

        // 8. Admin publishes feedback -> 200
        mockMvc.perform(post("/feedback/teacher/" + feedbackId + "/publish")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.publishedAt").isNotEmpty());

        // 9. Published feedback cannot be edited -> 409
        mockMvc.perform(put("/feedback/teacher/" + feedbackId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isConflict());

        // 10. Student owner CAN read published feedback
        mockMvc.perform(get("/feedback/student/my-feedback")
                        .header("Authorization", "Bearer " + studentAliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(feedbackId))
                .andExpect(jsonPath("$[0].status").value("PUBLISHED"));

        mockMvc.perform(get("/feedback/student/" + feedbackId)
                        .header("Authorization", "Bearer " + studentAliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(feedbackId))
                .andExpect(jsonPath("$.overallComment").value("Updated overall comment"));

        mockMvc.perform(get("/feedback/student/submission/501")
                        .header("Authorization", "Bearer " + studentAliceToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(feedbackId));

        // 11. Other student CANNOT access Alice's published feedback -> 403 & empty my-feedback
        mockMvc.perform(get("/feedback/student/" + feedbackId)
                        .header("Authorization", "Bearer " + studentBobToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/feedback/student/my-feedback")
                        .header("Authorization", "Bearer " + studentBobToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private FeedbackRequest buildSampleRequest(String overallComment, Long questionId, String questionComment) {
        FeedbackRequest req = new FeedbackRequest();
        req.setOverallPerformance("Good conceptual grasp");
        req.setOverallComment(overallComment);
        req.setStrengths("Strong fundamentals");
        req.setAreasForImprovement("Careful reading of edge cases");
        req.setRecommendedTopics("Service Discovery & HTTP Status Codes");

        QuestionFeedbackRequest qf = new QuestionFeedbackRequest();
        qf.setQuestionId(questionId);
        qf.setTeacherComment(questionComment);
        qf.setMistakeExplanation("Explanation details");
        qf.setImprovementSuggestion("Review module 2");
        req.setQuestionFeedbacks(List.of(qf));
        return req;
    }

    private String generateJwt(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600_000))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}

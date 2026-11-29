package com.eduassess.feedback_service.service;

import com.eduassess.feedback_service.dto.external.AttemptDetailDTO;
import com.eduassess.feedback_service.dto.external.EvaluationResultDTO;
import com.eduassess.feedback_service.dto.external.ExamDTO;
import com.eduassess.feedback_service.dto.external.InternalQuestionAnswerDTO;
import com.eduassess.feedback_service.dto.external.QuestionDTO;
import com.eduassess.feedback_service.exception.ExternalServiceException;
import com.eduassess.feedback_service.exception.ForbiddenException;
import com.eduassess.feedback_service.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ExternalIntegrationService {

    private final RestTemplate restTemplate;

    @Value("${exam.service.url:http://localhost:8082}")
    private String examServiceUrl;

    @Value("${submission.service.url:http://localhost:8083}")
    private String submissionServiceUrl;

    @Value("${evaluation.service.url:http://localhost:8084}")
    private String evaluationServiceUrl;

    @Value("${internal.service.key}")
    private String internalServiceKey;

    public ExternalIntegrationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<ExamDTO> getAllExams(String authHeader) {
        String url = examServiceUrl + "/exams";
        try {
            ResponseEntity<ExamDTO[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(authHeader, false),
                    ExamDTO[].class
            );
            ExamDTO[] body = response.getBody();
            return body != null ? Arrays.asList(body) : List.of();
        } catch (HttpStatusCodeException ex) {
            throw translateHttpError("Exam Service", ex);
        } catch (ResourceAccessException ex) {
            throw new ExternalServiceException("Unable to connect to Exam Service", ex);
        }
    }

    public ExamDTO getExamById(Long examId, String authHeader) {
        String url = examServiceUrl + "/exams/" + examId;
        try {
            ResponseEntity<ExamDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(authHeader, false),
                    ExamDTO.class
            );
            if (response.getBody() == null) {
                throw new ResourceNotFoundException("Exam not found with id: " + examId);
            }
            return response.getBody();
        } catch (HttpStatusCodeException ex) {
            throw translateHttpError("Exam", ex);
        } catch (ResourceAccessException ex) {
            throw new ExternalServiceException("Unable to connect to Exam Service", ex);
        }
    }

    public Optional<ExamDTO> getExamByIdSafe(Long examId, String authHeader) {
        try {
            return Optional.ofNullable(getExamById(examId, authHeader));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    public List<QuestionDTO> getQuestionsByExamId(Long examId, String authHeader) {
        String url = examServiceUrl + "/exams/" + examId + "/questions";
        try {
            ResponseEntity<QuestionDTO[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(authHeader, false),
                    QuestionDTO[].class
            );
            QuestionDTO[] body = response.getBody();
            return body != null ? Arrays.asList(body) : List.of();
        } catch (HttpStatusCodeException ex) {
            throw translateHttpError("Exam Questions", ex);
        } catch (ResourceAccessException ex) {
            throw new ExternalServiceException("Unable to connect to Exam Service", ex);
        }
    }

    public List<InternalQuestionAnswerDTO> getInternalQuestionAnswers(Long examId) {
        String url = examServiceUrl + "/exams/internal/exams/" + examId + "/answers";
        try {
            ResponseEntity<InternalQuestionAnswerDTO[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(null, true),
                    InternalQuestionAnswerDTO[].class
            );
            InternalQuestionAnswerDTO[] body = response.getBody();
            return body != null ? Arrays.asList(body) : List.of();
        } catch (Exception ex) {
            return List.of();
        }
    }

    public AttemptDetailDTO getAttemptById(Long submissionId, String authHeader) {
        String url = submissionServiceUrl + "/submissions/" + submissionId;
        try {
            ResponseEntity<AttemptDetailDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(authHeader, false),
                    AttemptDetailDTO.class
            );
            if (response.getBody() == null) {
                throw new ResourceNotFoundException("Submission not found with id: " + submissionId);
            }
            return response.getBody();
        } catch (HttpStatusCodeException ex) {
            throw translateHttpError("Submission", ex);
        } catch (ResourceAccessException ex) {
            throw new ExternalServiceException("Unable to connect to Submission Service", ex);
        }
    }

    public List<EvaluationResultDTO> getEvaluationResultsByExamId(Long examId, String authHeader) {
        String url = evaluationServiceUrl + "/evaluations/exam/" + examId;
        try {
            ResponseEntity<EvaluationResultDTO[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(authHeader, true),
                    EvaluationResultDTO[].class
            );
            EvaluationResultDTO[] body = response.getBody();
            return body != null ? Arrays.asList(body) : List.of();
        } catch (HttpStatusCodeException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return List.of();
            }
            throw translateHttpError("Evaluation Service", ex);
        } catch (ResourceAccessException ex) {
            throw new ExternalServiceException("Unable to connect to Evaluation Service", ex);
        }
    }

    public Optional<EvaluationResultDTO> getEvaluationResultByAttemptIdSafe(Long attemptId, String authHeader) {
        String url = evaluationServiceUrl + "/evaluations/results/" + attemptId;
        try {
            ResponseEntity<EvaluationResultDTO> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    buildAuthEntity(authHeader, true),
                    EvaluationResultDTO.class
            );
            return Optional.ofNullable(response.getBody());
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private HttpEntity<Void> buildAuthEntity(String authHeader, boolean includeInternalKey) {
        HttpHeaders headers = new HttpHeaders();
        if (authHeader != null && !authHeader.isBlank()) {
            headers.set("Authorization", authHeader);
        }
        if (includeInternalKey && internalServiceKey != null && !internalServiceKey.isBlank()) {
            headers.set("X-Internal-Service-Key", internalServiceKey);
        }
        return new HttpEntity<>(headers);
    }

    private RuntimeException translateHttpError(String resourceLabel, HttpStatusCodeException ex) {
        String body = ex.getResponseBodyAsString();
        boolean bodySaysNotFound = body != null && body.toLowerCase().contains("not found");

        if (ex.getStatusCode() == HttpStatus.NOT_FOUND || bodySaysNotFound) {
            return new ResourceNotFoundException(resourceLabel + " not found");
        }
        if (ex.getStatusCode() == HttpStatus.FORBIDDEN) {
            return new ForbiddenException("Access denied by " + resourceLabel);
        }
        return new ExternalServiceException(
                resourceLabel + " error (" + ex.getStatusCode().value() + ")"
        );
    }
}

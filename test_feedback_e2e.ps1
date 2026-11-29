$ErrorActionPreference = "Stop"

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "EduAssess Global - Feedback Service E2E Verification" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Verify Eureka Registration
Write-Host "`n[1/9] Checking Eureka Registration for FEEDBACK-SERVICE..." -ForegroundColor Yellow
$eurekaApps = Invoke-RestMethod -Uri "http://localhost:8761/eureka/apps/FEEDBACK-SERVICE" -Headers @{ "Accept" = "application/json" }
$instanceStatus = $eurekaApps.application.instance[0].status
if (-not $instanceStatus) {
    $instanceStatus = $eurekaApps.application.instance.status
}
Write-Host "  FEEDBACK-SERVICE registered in Eureka with status: $instanceStatus" -ForegroundColor Green

# 2. Signup & Signin (Admin + Student 1 + Student 2)
Write-Host "`n[2/9] Verifying Auth Flow (Admin, Student 1, Student 2)..." -ForegroundColor Yellow
$rand = Get-Random -Maximum 999999
$adminUser = "fb_admin_$rand"
$student1User = "fb_alice_$rand"
$student2User = "fb_bob_$rand"

foreach ($u in @(
    @{ username = $adminUser; role = "ADMIN" },
    @{ username = $student1User; role = "STUDENT" },
    @{ username = $student2User; role = "STUDENT" }
)) {
    $signupBody = @{
        username = $u.username
        email = "$($u.username)@eduassess.com"
        password = "Password123!"
        role = $u.role
    } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/auth/signup" -Method POST -ContentType "application/json" -Body $signupBody | Out-Null
}

$adminAuth = Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body (@{ username = $adminUser; password = "Password123!" } | ConvertTo-Json)
$s1Auth = Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body (@{ username = $student1User; password = "Password123!" } | ConvertTo-Json)
$s2Auth = Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body (@{ username = $student2User; password = "Password123!" } | ConvertTo-Json)

$adminToken = $adminAuth.token
$s1Token = $s1Auth.token
$s2Token = $s2Auth.token
Write-Host "  Authenticated $adminUser (ADMIN), $student1User (STUDENT), $student2User (STUDENT)" -ForegroundColor Green

# 3. Exam + Questions + Publish + Submission + Evaluation Flow
Write-Host "`n[3/9] Verifying Exam Creation, Submission & Evaluation Flow..." -ForegroundColor Yellow
$startTime = [DateTime]::Now.AddMinutes(-5).ToString("yyyy-MM-ddTHH:mm:ss")
$endTime = [DateTime]::Now.AddHours(2).ToString("yyyy-MM-ddTHH:mm:ss")

$exam = Invoke-RestMethod -Uri "http://localhost:8080/exams" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" `
    -Body (@{
        title = "Feedback Verification Exam $rand"
        description = "End-to-end verification exam"
        durationMinutes = 45
        startTime = $startTime
        endTime = $endTime
    } | ConvertTo-Json)
$examId = $exam.id

$q1 = Invoke-RestMethod -Uri "http://localhost:8080/exams/$examId/questions" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" `
    -Body (@{
        examId = $examId
        questionText = "Which port does FEEDBACK-SERVICE run on?"
        optionA = "8085"
        optionB = "8080"
        optionC = "8761"
        optionD = "3306"
        correctAnswer = "A"
        marks = 4
    } | ConvertTo-Json)

$q2 = Invoke-RestMethod -Uri "http://localhost:8080/exams/$examId/questions" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" `
    -Body (@{
        examId = $examId
        questionText = "Which status prevents student access to draft feedback?"
        optionA = "PUBLISHED"
        optionB = "DRAFT"
        optionC = "ACTIVE"
        optionD = "OPEN"
        correctAnswer = "B"
        marks = 6
    } | ConvertTo-Json)

Invoke-RestMethod -Uri "http://localhost:8080/exams/$examId/publish" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method PUT | Out-Null

# Student 1 takes & submits exam (10/10)
$attempt1 = Invoke-RestMethod -Uri "http://localhost:8080/submissions/start/$examId" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method POST
$attempt1Id = $attempt1.attemptId

Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attempt1Id/answers" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method POST -ContentType "application/json" `
    -Body (@{ questionId = $q1.id; selectedAnswer = "A" } | ConvertTo-Json) | Out-Null
Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attempt1Id/answers" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method POST -ContentType "application/json" `
    -Body (@{ questionId = $q2.id; selectedAnswer = "B" } | ConvertTo-Json) | Out-Null
Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attempt1Id/submit" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method POST | Out-Null

# Student 2 takes & submits exam (4/10)
$attempt2 = Invoke-RestMethod -Uri "http://localhost:8080/submissions/start/$examId" `
    -Headers @{ "Authorization" = "Bearer $s2Token" } -Method POST
$attempt2Id = $attempt2.attemptId

Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attempt2Id/answers" `
    -Headers @{ "Authorization" = "Bearer $s2Token" } -Method POST -ContentType "application/json" `
    -Body (@{ questionId = $q1.id; selectedAnswer = "A" } | ConvertTo-Json) | Out-Null
Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attempt2Id/answers" `
    -Headers @{ "Authorization" = "Bearer $s2Token" } -Method POST -ContentType "application/json" `
    -Body (@{ questionId = $q2.id; selectedAnswer = "D" } | ConvertTo-Json) | Out-Null
Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attempt2Id/submit" `
    -Headers @{ "Authorization" = "Bearer $s2Token" } -Method POST | Out-Null

Start-Sleep -Seconds 1
$evalBefore = Invoke-RestMethod -Uri "http://localhost:8080/evaluations/results/$attempt1Id" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method GET
Write-Host "  Exam #$examId evaluated: Attempt #$attempt1Id Score = $($evalBefore.score)/$($evalBefore.totalMarks) ($($evalBefore.status))" -ForegroundColor Green

# 4. Teacher Endpoints via Gateway
Write-Host "`n[4/9] Testing Teacher Retrieval Endpoints via API Gateway..." -ForegroundColor Yellow
$teacherExams = Invoke-RestMethod -Uri "http://localhost:8080/feedback/teacher/exams" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method GET
$examSubs = Invoke-RestMethod -Uri "http://localhost:8080/feedback/teacher/exams/$examId/submissions" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method GET
$review1 = Invoke-RestMethod -Uri "http://localhost:8080/feedback/teacher/submissions/$attempt1Id" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method GET
Write-Host "  Retrieved $($teacherExams.Count) exam(s), $($examSubs.Count) submission(s) for exam #$examId, review has $($review1.questions.Count) questions." -ForegroundColor Green

# 5. Create Draft Feedback & Verify Duplicate Prevention
Write-Host "`n[5/9] Testing Draft Creation & Duplicate Prevention..." -ForegroundColor Yellow
$createBody = @{
    overallPerformance = "Strong command of microservice port assignments and draft lifecycle."
    overallComment = "Great work on both questions."
    strengths = "Accurate identification of service ports and status states."
    areasForImprovement = "Continue practicing edge-case authorization scenarios."
    recommendedTopics = "Spring Cloud Gateway Routing"
    questionFeedbacks = @(
        @{
            questionId = $q1.id
            teacherComment = "Correct port 8085 selected."
            mistakeSummary = "None"
            mistakeExplanation = "FEEDBACK-SERVICE runs on 8085."
            improvementSuggestion = "Keep it up."
            learningReference = "Architecture Port Map"
        }
    )
} | ConvertTo-Json -Depth 4

$draft1 = Invoke-RestMethod -Uri "http://localhost:8080/feedback/teacher/submissions/$attempt1Id" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" -Body $createBody
$fb1Id = $draft1.id
Write-Host "  Created DRAFT feedback #$fb1Id for submission #$attempt1Id (status=$($draft1.status))" -ForegroundColor Green

try {
    Invoke-WebRequest -Uri "http://localhost:8080/feedback/teacher/submissions/$attempt1Id" `
        -Headers @{ "Authorization" = "Bearer $adminToken" } `
        -Method POST -ContentType "application/json" -Body $createBody -UseBasicParsing | Out-Null
    throw "Duplicate feedback creation should have failed with 409!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 409) { throw "Expected 409 on duplicate, got $code" }
    Write-Host "  Duplicate feedback prevented (409 Conflict)." -ForegroundColor Green
}

# 6. Verify Student Cannot Read Unpublished Draft Feedback & Cannot Modify
Write-Host "`n[6/9] Verifying Unpublished Feedback Protection & Student Write Blocking..." -ForegroundColor Yellow
$s1MyBeforePublish = Invoke-RestMethod -Uri "http://localhost:8080/feedback/student/my-feedback" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method GET
if ($s1MyBeforePublish.Count -ne 0) {
    throw "Expected 0 published feedbacks for student 1 before publish!"
}

try {
    Invoke-WebRequest -Uri "http://localhost:8080/feedback/student/$fb1Id" `
        -Headers @{ "Authorization" = "Bearer $s1Token" } -Method GET -UseBasicParsing | Out-Null
    throw "Student should not access unpublished draft feedback!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 403) { throw "Expected 403 on unpublished feedback, got $code" }
    Write-Host "  Student blocked from reading unpublished draft feedback (403 Forbidden)." -ForegroundColor Green
}

try {
    Invoke-WebRequest -Uri "http://localhost:8080/feedback/teacher/$fb1Id" `
        -Headers @{ "Authorization" = "Bearer $s1Token" } -Method PUT -ContentType "application/json" -Body $createBody -UseBasicParsing | Out-Null
    throw "Student should not update feedback!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 403) { throw "Expected 403 when student tries PUT, got $code" }
    Write-Host "  Student blocked from modifying feedback (403 Forbidden)." -ForegroundColor Green
}

# 7. Update Draft & Publish Feedback
Write-Host "`n[7/9] Testing Draft Update & Publish..." -ForegroundColor Yellow
$updateBody = @{
    overallPerformance = "Excellent accuracy and conceptual clarity."
    overallComment = "Updated comment: well done on all concepts."
    strengths = "Microservice architecture and security isolation."
    areasForImprovement = "Practice distributed tracing next."
    recommendedTopics = "Gateway & Eureka"
    questionFeedbacks = @(
        @{
            questionId = $q1.id
            teacherComment = "Spot on for port 8085."
            mistakeSummary = "None"
            mistakeExplanation = "Correct port."
            improvementSuggestion = "None needed."
            learningReference = "Service Registry Docs"
        },
        @{
            questionId = $q2.id
            teacherComment = "Accurate understanding of DRAFT state."
            mistakeSummary = "None"
            mistakeExplanation = "DRAFT feedback stays hidden from students."
            improvementSuggestion = "Review RBAC rules too."
            learningReference = "Security Guidelines"
        }
    )
} | ConvertTo-Json -Depth 4

$updated1 = Invoke-RestMethod -Uri "http://localhost:8080/feedback/teacher/$fb1Id" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method PUT -ContentType "application/json" -Body $updateBody
Write-Host "  Updated DRAFT #$fb1Id with $($updated1.questionFeedbacks.Count) question feedback items." -ForegroundColor Green

$published1 = Invoke-RestMethod -Uri "http://localhost:8080/feedback/teacher/$fb1Id/publish" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method POST
Write-Host "  Published feedback #$fb1Id (status=$($published1.status), publishedAt=$($published1.publishedAt))" -ForegroundColor Green

try {
    Invoke-WebRequest -Uri "http://localhost:8080/feedback/teacher/$fb1Id" `
        -Headers @{ "Authorization" = "Bearer $adminToken" } -Method PUT -ContentType "application/json" -Body $updateBody -UseBasicParsing | Out-Null
    throw "Editing published feedback should be blocked!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 409) { throw "Expected 409 editing published feedback, got $code" }
    Write-Host "  Published feedback locked against modification (409 Conflict)." -ForegroundColor Green
}

# 8. Student Retrieval & Cross-Student Isolation
Write-Host "`n[8/9] Verifying Student Retrieval & Cross-Student Ownership..." -ForegroundColor Yellow
$s1MyAfterPublish = Invoke-RestMethod -Uri "http://localhost:8080/feedback/student/my-feedback" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method GET
if ($s1MyAfterPublish.Count -ne 1) {
    throw "Expected 1 published feedback for student 1, got $($s1MyAfterPublish.Count)"
}

$s1ById = Invoke-RestMethod -Uri "http://localhost:8080/feedback/student/$fb1Id" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method GET
Write-Host "  Student 1 retrieved published feedback #$($s1ById.id) with $($s1ById.questionFeedbacks.Count) question remarks." -ForegroundColor Green

try {
    Invoke-WebRequest -Uri "http://localhost:8080/feedback/student/$fb1Id" `
        -Headers @{ "Authorization" = "Bearer $s2Token" } -Method GET -UseBasicParsing | Out-Null
    throw "Student 2 should NOT access Student 1's feedback!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 403) { throw "Expected 403 on cross-student access, got $code" }
    Write-Host "  Cross-student isolation enforced: Student 2 blocked from Student 1's feedback (403 Forbidden)." -ForegroundColor Green
}

# 9. Verify Existing Evaluation Results Unchanged
Write-Host "`n[9/9] Verifying Existing Evaluation Results Unchanged..." -ForegroundColor Yellow
$evalAfter = Invoke-RestMethod -Uri "http://localhost:8080/evaluations/results/$attempt1Id" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method GET
if ($evalAfter.score -ne $evalBefore.score -or $evalAfter.totalMarks -ne $evalBefore.totalMarks -or $evalAfter.status -ne $evalBefore.status) {
    throw "Evaluation result mutated unexpectedly!"
}
Write-Host "  Evaluation result intact: Score=$($evalAfter.score)/$($evalAfter.totalMarks), Percentage=$($evalAfter.percentage)%, Status=$($evalAfter.status)" -ForegroundColor Green

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host "ALL FEEDBACK SERVICE E2E CHECKS PASSED SUCCESSFULLY!" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan

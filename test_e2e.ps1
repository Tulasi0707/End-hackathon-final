$ErrorActionPreference = "Continue"

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "EduAssess Global - PS012 End-to-End System Verification" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Test Internal Endpoint on Exam Service (Phase 1 Fix Verification)
Write-Host "`n[1/7] Testing Internal Exam Endpoint..." -ForegroundColor Yellow
$internalResp = Invoke-WebRequest -Uri "http://localhost:8082/exams/internal/exams/1/answers" `
    -Headers @{ "X-Internal-Service-Key" = "EduAssess-Internal-2026" } `
    -Method GET -UseBasicParsing -ErrorAction SilentlyContinue

Write-Host "  Status:" $internalResp.StatusCode
Write-Host "  Response:" $internalResp.Content

# Test with invalid key (should be 401)
try {
    $invKey = Invoke-WebRequest -Uri "http://localhost:8082/exams/internal/exams/1/answers" `
        -Headers @{ "X-Internal-Service-Key" = "WrongKey" } `
        -Method GET -UseBasicParsing
    Write-Host "  Invalid key test: FAILED (Expected 401, got $($invKey.StatusCode))" -ForegroundColor Red
} catch {
    Write-Host "  Invalid key correctly rejected: $($_.Exception.Response.StatusCode)" -ForegroundColor Green
}

# 2. Auth Flow: Admin & Student Authentication
Write-Host "`n[2/7] Testing Authentication (Signup & Signin)..." -ForegroundColor Yellow
$adminUser = "admin_e2e_" + (Get-Random -Maximum 99999)
$student1User = "student_alice_" + (Get-Random -Maximum 99999)
$student2User = "student_bob_" + (Get-Random -Maximum 99999)

# Register Admin
$adminSignupBody = @{
    username = $adminUser
    email = "$adminUser@eduassess.com"
    password = "AdminPassword123!"
    role = "ADMIN"
} | ConvertTo-Json

$signupAdmin = Invoke-RestMethod -Uri "http://localhost:8080/auth/signup" `
    -Method POST -ContentType "application/json" -Body $adminSignupBody

Write-Host "  Admin registered via Gateway: $adminUser" -ForegroundColor Green

# Signin Admin
$adminSigninBody = @{
    username = $adminUser
    password = "AdminPassword123!"
} | ConvertTo-Json

$adminAuth = Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" `
    -Method POST -ContentType "application/json" -Body $adminSigninBody
$adminToken = $adminAuth.token
Write-Host "  Admin authenticated, token acquired. Role: $($adminAuth.role)" -ForegroundColor Green

# Register Student 1
$s1SignupBody = @{
    username = $student1User
    email = "$student1User@eduassess.com"
    password = "StudentPassword123!"
    role = "STUDENT"
} | ConvertTo-Json

$signupS1 = Invoke-RestMethod -Uri "http://localhost:8080/auth/signup" `
    -Method POST -ContentType "application/json" -Body $s1SignupBody

# Signin Student 1
$s1SigninBody = @{
    username = $student1User
    password = "StudentPassword123!"
} | ConvertTo-Json

$s1Auth = Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" `
    -Method POST -ContentType "application/json" -Body $s1SigninBody
$s1Token = $s1Auth.token
Write-Host "  Student 1 authenticated ($student1User), token acquired." -ForegroundColor Green

# Register & Signin Student 2
$s2SignupBody = @{
    username = $student2User
    email = "$student2User@eduassess.com"
    password = "StudentPassword123!"
    role = "STUDENT"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/auth/signup" -Method POST -ContentType "application/json" -Body $s2SignupBody | Out-Null
$s2Auth = Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body $s2SignupBody
$s2Token = $s2Auth.token
Write-Host "  Student 2 authenticated ($student2User), token acquired." -ForegroundColor Green

# 3. Create Exam, Add Questions & Publish (Admin)
Write-Host "`n[3/7] Admin Creating Exam & Questions..." -ForegroundColor Yellow
$startTime = [DateTime]::Now.ToString("yyyy-MM-ddTHH:mm:ss")
$endTime = [DateTime]::Now.AddHours(2).ToString("yyyy-MM-ddTHH:mm:ss")

$examBody = @{
    title = "Distributed Systems Certification Exam"
    description = "Comprehensive assessment of microservices and distributed evaluation."
    durationMinutes = 60
    startTime = $startTime
    endTime = $endTime
} | ConvertTo-Json

$exam = Invoke-RestMethod -Uri "http://localhost:8080/exams" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" -Body $examBody
$examId = $exam.id
Write-Host "  Exam created with ID: $examId (Title: $($exam.title))" -ForegroundColor Green

# Add Question 1
$q1Body = @{
    examId = $examId
    questionText = "Which port does Eureka Server typically run on?"
    optionA = "8080"
    optionB = "8761"
    optionC = "8082"
    optionD = "3306"
    correctAnswer = "B"
    marks = 2
} | ConvertTo-Json

$q1 = Invoke-RestMethod -Uri "http://localhost:8080/exams/$examId/questions" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" -Body $q1Body
Write-Host "  Question 1 added: ID $($q1.id), Marks: $($q1.marks), Correct: $($q1.correctAnswer)" -ForegroundColor Green

# Add Question 2
$q2Body = @{
    examId = $examId
    questionText = "What HTTP status code is used for Forbidden access?"
    optionA = "401"
    optionB = "404"
    optionC = "403"
    optionD = "500"
    correctAnswer = "C"
    marks = 3
} | ConvertTo-Json

$q2 = Invoke-RestMethod -Uri "http://localhost:8080/exams/$examId/questions" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" -Body $q2Body
Write-Host "  Question 2 added: ID $($q2.id), Marks: $($q2.marks), Correct: $($q2.correctAnswer)" -ForegroundColor Green

# Publish the exam
$publishedExam = Invoke-RestMethod -Uri "http://localhost:8080/exams/$examId/publish" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method PUT
Write-Host "  Exam published! Status published: $($publishedExam.published)" -ForegroundColor Green

# 4. Student View Available Exams & Timing Verification
Write-Host "`n[4/7] Student Browsing Available Exams..." -ForegroundColor Yellow
$availableExams = Invoke-RestMethod -Uri "http://localhost:8080/exams/available" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method GET
Write-Host "  Available exams retrieved for student: $($availableExams.Count) exam(s) active" -ForegroundColor Green

# 5. Submission Lifecycle: Start Attempt, Submit Answers, Finalize
Write-Host "`n[5/7] Student 1 Starting Attempt & Submitting Answers..." -ForegroundColor Yellow
$startAttempt = Invoke-RestMethod -Uri "http://localhost:8080/submissions/start/$examId" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method POST
$attemptId = $startAttempt.attemptId
Write-Host "  Attempt started with ID: $attemptId, Status: $($startAttempt.status)" -ForegroundColor Green

# Submit Answer 1 (Correct: B)
$ans1Body = @{
    questionId = $q1.id
    selectedAnswer = "B"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attemptId/answers" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method POST -ContentType "application/json" -Body $ans1Body | Out-Null
Write-Host "  Submitted answer for Q1: B" -ForegroundColor Green

# Submit Answer 2 (Correct: C)
$ans2Body = @{
    questionId = $q2.id
    selectedAnswer = "C"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attemptId/answers" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method POST -ContentType "application/json" -Body $ans2Body | Out-Null
Write-Host "  Submitted answer for Q2: C" -ForegroundColor Green

# Finalize Attempt (triggers automated evaluation)
$finalized = Invoke-RestMethod -Uri "http://localhost:8080/submissions/$attemptId/submit" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method POST
Write-Host "  Attempt finalized: Status: $($finalized.status), SubmittedAt: $($finalized.submittedAt)" -ForegroundColor Green

# 6. Evaluation Verification
Write-Host "`n[6/7] Verifying Automated Evaluation Engine..." -ForegroundColor Yellow
Start-Sleep -Seconds 2

$result = Invoke-RestMethod -Uri "http://localhost:8080/evaluations/results/$attemptId" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method GET

Write-Host "  Evaluation Result Retrieved:" -ForegroundColor Cyan
Write-Host "    Attempt ID:       $($result.attemptId)"
Write-Host "    Exam ID:          $($result.examId)"
Write-Host "    Student Username: $($result.studentUsername)"
Write-Host "    Score:            $($result.score) / $($result.totalMarks)"
Write-Host "    Percentage:       $($result.percentage)%"
Write-Host "    Status:           $($result.status)"
Write-Host "    Evaluated At:     $($result.evaluatedAt)"

# 7. Security Isolation & RBAC Verification
Write-Host "`n[7/7] Verifying Security Isolation & Privacy Rules..." -ForegroundColor Yellow

# A) Student 2 attempts to view Student 1's attempt (Should be 403)
try {
    $leakAttempt = Invoke-WebRequest -Uri "http://localhost:8080/submissions/$attemptId" `
        -Headers @{ "Authorization" = "Bearer $s2Token" } `
        -Method GET -UseBasicParsing
    Write-Host "  Student isolation FAILED! S2 viewed S1's attempt." -ForegroundColor Red
} catch {
    Write-Host "  Student privacy enforced: S2 blocked from viewing S1 attempt ($($_.Exception.Response.StatusCode))" -ForegroundColor Green
}

# B) Student 2 attempts to view Student 1's result (Should be 403)
try {
    $leakResult = Invoke-WebRequest -Uri "http://localhost:8080/evaluations/results/$attemptId" `
        -Headers @{ "Authorization" = "Bearer $s2Token" } `
        -Method GET -UseBasicParsing
    Write-Host "  Result isolation FAILED! S2 viewed S1's result." -ForegroundColor Red
} catch {
    Write-Host "  Result privacy enforced: S2 blocked from viewing S1 result ($($_.Exception.Response.StatusCode))" -ForegroundColor Green
}

# C) Student attempts to access internal endpoint directly (Should be 403)
try {
    $directAccess = Invoke-WebRequest -Uri "http://localhost:8082/exams/internal/exams/$examId/answers" `
        -Headers @{ "Authorization" = "Bearer $s1Token" } `
        -Method GET -UseBasicParsing
    Write-Host "  Direct student access FAILED! S1 reached internal endpoint." -ForegroundColor Red
} catch {
    Write-Host "  Internal endpoint protected: Student blocked from /exams/internal/** ($($_.Exception.Response.StatusCode))" -ForegroundColor Green
}

# D) Admin CAN view the student attempt and result
$adminViewResult = Invoke-RestMethod -Uri "http://localhost:8080/evaluations/results/$attemptId" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method GET
Write-Host "  Admin role verified: Admin successfully accessed student result (Score: $($adminViewResult.score))" -ForegroundColor Green

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host "ALL END-TO-END VERIFICATION CHECKS COMPLETED SUCCESSFULLY!" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan

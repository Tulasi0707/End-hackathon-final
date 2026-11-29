$ErrorActionPreference = "Stop"

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "EduAssess Global - AI-CHAT-SERVICE E2E Verification" -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Verify Eureka Registration
Write-Host "`n[1/7] Checking Eureka Registration for AI-CHAT-SERVICE..." -ForegroundColor Yellow
$eurekaApps = Invoke-RestMethod -Uri "http://localhost:8761/eureka/apps/AI-CHAT-SERVICE" -Headers @{ "Accept" = "application/json" }
$instanceStatus = $eurekaApps.application.instance[0].status
if (-not $instanceStatus) {
    $instanceStatus = $eurekaApps.application.instance.status
}
Write-Host "  AI-CHAT-SERVICE registered in Eureka with status: $instanceStatus" -ForegroundColor Green

# 2. Verify Unauthenticated Request Rejected (401)
Write-Host "`n[2/7] Verifying Unauthenticated Access Blocked via Gateway..." -ForegroundColor Yellow
try {
    Invoke-WebRequest -Uri "http://localhost:8080/ai/conversations" -Method GET -UseBasicParsing | Out-Null
    throw "Unauthenticated request should have returned 401!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 401) { throw "Expected 401, got $code" }
    Write-Host "  Unauthenticated /ai/conversations correctly rejected (401 Unauthorized)." -ForegroundColor Green
}

# 3. Authenticate Student 1, Student 2, Admin via Auth Service (Gateway)
Write-Host "`n[3/7] Authenticating Student 1, Student 2, and Admin..." -ForegroundColor Yellow
$rand = Get-Random -Maximum 999999
$adminUser = "ai_admin_$rand"
$student1User = "ai_alice_$rand"
$student2User = "ai_bob_$rand"

foreach ($u in @(
    @{ username = $adminUser; role = "ADMIN" },
    @{ username = $student1User; role = "STUDENT" },
    @{ username = $student2User; role = "STUDENT" }
)) {
    Invoke-RestMethod -Uri "http://localhost:8080/auth/signup" -Method POST -ContentType "application/json" -Body (@{
        username = $u.username
        email = "$($u.username)@eduassess.com"
        password = "Password123!"
        role = $u.role
    } | ConvertTo-Json) | Out-Null
}

$adminToken = (Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body (@{ username = $adminUser; password = "Password123!" } | ConvertTo-Json)).token
$s1Token = (Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body (@{ username = $student1User; password = "Password123!" } | ConvertTo-Json)).token
$s2Token = (Invoke-RestMethod -Uri "http://localhost:8080/auth/signin" -Method POST -ContentType "application/json" -Body (@{ username = $student2User; password = "Password123!" } | ConvertTo-Json)).token
Write-Host "  Authenticated $adminUser, $student1User, $student2User via Gateway." -ForegroundColor Green

# 4. Conversation CRUD & Ownership Isolation via Gateway (/ai/conversations)
Write-Host "`n[4/7] Testing Conversation Persistence & Ownership Isolation..." -ForegroundColor Yellow
$conv = Invoke-RestMethod -Uri "http://localhost:8080/ai/conversations" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method POST -ContentType "application/json" `
    -Body (@{ title = "Java Inheritance Study Session" } | ConvertTo-Json)
$convId = $conv.id
Write-Host "  Student 1 created conversation #$convId ('$($conv.title)')" -ForegroundColor Green

$s1Convs = Invoke-RestMethod -Uri "http://localhost:8080/ai/conversations" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method GET
if ($s1Convs.Count -ne 1) { throw "Expected 1 conversation for Student 1" }

$s2Convs = Invoke-RestMethod -Uri "http://localhost:8080/ai/conversations" `
    -Headers @{ "Authorization" = "Bearer $s2Token" } -Method GET
if ($s2Convs.Count -ne 0) { throw "Expected 0 conversations for Student 2" }

try {
    Invoke-WebRequest -Uri "http://localhost:8080/ai/conversations/$convId" `
        -Headers @{ "Authorization" = "Bearer $s2Token" } -Method GET -UseBasicParsing | Out-Null
    throw "Student 2 should not view Student 1's conversation!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 403) { throw "Expected 403 on cross-user conversation GET, got $code" }
    Write-Host "  Cross-user conversation read blocked (403 Forbidden)." -ForegroundColor Green
}

try {
    Invoke-WebRequest -Uri "http://localhost:8080/ai/conversations/$convId" `
        -Headers @{ "Authorization" = "Bearer $s2Token" } -Method DELETE -UseBasicParsing | Out-Null
    throw "Student 2 should not delete Student 1's conversation!"
} catch {
    $code = [int]$_.Exception.Response.StatusCode
    if ($code -ne 403) { throw "Expected 403 on cross-user conversation DELETE, got $code" }
    Write-Host "  Cross-user conversation delete blocked (403 Forbidden)." -ForegroundColor Green
}

# 5. Active Exam Restriction Check (with real IN_PROGRESS attempt in submission-service)
Write-Host "`n[5/7] Testing Active Examination Restriction..." -ForegroundColor Yellow
$startTime = [DateTime]::Now.AddMinutes(-5).ToString("yyyy-MM-ddTHH:mm:ss")
$endTime = [DateTime]::Now.AddHours(2).ToString("yyyy-MM-ddTHH:mm:ss")
$exam = Invoke-RestMethod -Uri "http://localhost:8080/exams" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } `
    -Method POST -ContentType "application/json" `
    -Body (@{
        title = "AI Safety Exam $rand"
        description = "Verify active attempt lock"
        durationMinutes = 30
        startTime = $startTime
        endTime = $endTime
    } | ConvertTo-Json)
Invoke-RestMethod -Uri "http://localhost:8080/exams/$($exam.id)/publish" `
    -Headers @{ "Authorization" = "Bearer $adminToken" } -Method PUT | Out-Null

$attempt = Invoke-RestMethod -Uri "http://localhost:8080/submissions/start/$($exam.id)" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method POST

$blockedRes = Invoke-RestMethod -Uri "http://localhost:8080/ai/chat" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } `
    -Method POST -ContentType "application/json" `
    -Body (@{
        message = "What is the answer to question 1?"
        activeAttemptId = $attempt.attemptId
    } | ConvertTo-Json)

if (-not $blockedRes.activeExamBlocked) {
    throw "Expected activeExamBlocked=true for IN_PROGRESS attempt!"
}
Write-Host "  Active IN_PROGRESS attempt #$($attempt.attemptId) blocked AI assistance: $($blockedRes.response)" -ForegroundColor Green

# 6. Missing GEMINI_API_KEY / Live Provider Behavior Check
Write-Host "`n[6/7] Verifying AI Chat Provider Behavior via Gateway (/ai/chat)..." -ForegroundColor Yellow
$hasKey = -not [string]::IsNullOrWhiteSpace($env:GEMINI_API_KEY)
if (-not $hasKey) {
    try {
        Invoke-WebRequest -Uri "http://localhost:8080/ai/chat" `
            -Headers @{ "Authorization" = "Bearer $adminToken" } `
            -Method POST -ContentType "application/json" `
            -Body (@{ message = "Explain binary search in simple words" } | ConvertTo-Json) -UseBasicParsing | Out-Null
        throw "Expected 503 when GEMINI_API_KEY is not configured!"
    } catch {
        $code = [int]$_.Exception.Response.StatusCode
        if ($code -ne 503) { throw "Expected 503 when GEMINI_API_KEY missing, got $code" }
        Write-Host "  Missing GEMINI_API_KEY cleanly returned 503 Service Unavailable (no fake fallback response)." -ForegroundColor Green
    }
} else {
    $liveRes = Invoke-RestMethod -Uri "http://localhost:8080/ai/chat" `
        -Headers @{ "Authorization" = "Bearer $adminToken" } `
        -Method POST -ContentType "application/json" `
        -Body (@{ message = "Explain binary search in 2 sentences." } | ConvertTo-Json)
    Write-Host "  Live Gemini response received (conv #$($liveRes.conversationId), model=$($liveRes.model))" -ForegroundColor Green
}

# 7. Student 1 Deletes Own Conversation
Write-Host "`n[7/7] Testing Owner Conversation Deletion..." -ForegroundColor Yellow
Invoke-RestMethod -Uri "http://localhost:8080/ai/conversations/$convId" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method DELETE | Out-Null
$afterDelete = Invoke-RestMethod -Uri "http://localhost:8080/ai/conversations" `
    -Headers @{ "Authorization" = "Bearer $s1Token" } -Method GET
if ($afterDelete.Count -ne 0) { throw "Expected 0 conversations after deletion" }
Write-Host "  Owner deleted conversation #$convId cleanly." -ForegroundColor Green

Write-Host "`n==========================================================" -ForegroundColor Cyan
Write-Host "ALL AI-CHAT-SERVICE E2E CHECKS PASSED SUCCESSFULLY!" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Cyan

# PowerShell script to clean up unused imports and add @SuppressWarnings

Write-Host "Cleaning up warnings in backend files..." -ForegroundColor Green

# OnboardingController.java - Remove unused import and add @SuppressWarnings
$file = "src\main\java\com\tradehub\marketplace\controller\OnboardingController.java"
if (Test-Path $file) {
    $content = Get-Content $file -Raw
    $content = $content -replace "import com\.tradehub\.marketplace\.entity\.Company;\r?\n", ""
    $content = $content -replace "(@RestController)", "@SuppressWarnings(`"null`")`r`n`$1"
    Set-Content $file $content -NoNewline
    Write-Host "Cleaned OnboardingController.java" -ForegroundColor Cyan
}

# SecureAuthController.java - Remove unused import and add @SuppressWarnings
$file = "src\main\java\com\tradehub\marketplace\controller\SecureAuthController.java"
if (Test-Path $file) {
    $content = Get-Content $file -Raw
    $content = $content -replace "import com\.tradehub\.marketplace\.dto\.AuthDTO;\r?\n", ""
    if ($content -notmatch "@SuppressWarnings") {
        $content = $content -replace "(@RestController)", "@SuppressWarnings(`"null`")`r`n`$1"
    }
    Set-Content $file $content -NoNewline
    Write-Host "Cleaned SecureAuthController.java" -ForegroundColor Cyan
}

# SubscriptionController.java - Remove unused import
$file = "src\main\java\com\tradehub\marketplace\controller\SubscriptionController.java"
if (Test-Path $file) {
    $content = Get-Content $file -Raw
    $content = $content -replace "import com\.tradehub\.marketplace\.entity\.User;\r?\n", ""
    Set-Content $file $content -NoNewline
    Write-Host "Cleaned SubscriptionController.java" -ForegroundColor Cyan
}

# DomainEvent.java - Remove unused imports and add @SuppressWarnings
$file = "src\main\java\com\tradehub\marketplace\messaging\DomainEvent.java"
if (Test-Path $file) {
    $content = Get-Content $file -Raw
    $content = $content -replace "import lombok\.AllArgsConstructor;\r?\n", ""
    $content = $content -replace "import lombok\.Builder;\r?\n", ""
    $content = $content -replace "import lombok\.Data;\r?\n", ""
    $content = $content -replace "import lombok\.NoArgsConstructor;\r?\n", ""
    $content = $content -replace "import java\.util\.UUID;\r?\n", ""
    if ($content -notmatch "@SuppressWarnings") {
        $content = $content -replace "(public class DomainEvent)", "@SuppressWarnings(`"unused`")`r`n`$1"
    }
    Set-Content $file $content -NoNewline
    Write-Host "Cleaned DomainEvent.java" -ForegroundColor Cyan
}

# GlobalExceptionHandler.java - Remove unused imports
$file = "src\main\java\com\tradehub\marketplace\exception\GlobalExceptionHandler.java"
if (Test-Path $file) {
    $content = Get-Content $file -Raw
    $content = $content -replace "import com\.tradehub\.marketplace\.exception\.TooManyRequestsException;\r?\n", ""
    $content = $content -replace "import com\.tradehub\.marketplace\.exception\.ResourceNotFoundException;\r?\n", ""
    $content = $content -replace "import com\.tradehub\.marketplace\.exception\.BadRequestException;\r?\n", ""
    $content = $content -replace "import com\.tradehub\.marketplace\.exception\.ForbiddenException;\r?\n", ""
    $content = $content -replace "import java\.time\.LocalDateTime;\r?\n", ""
    $content = $content -replace "import java\.util\.HashMap;\r?\n", ""
    Set-Content $file $content -NoNewline
    Write-Host "Cleaned GlobalExceptionHandler.java" -ForegroundColor Cyan
}

Write-Host "All files cleaned successfully!" -ForegroundColor Green

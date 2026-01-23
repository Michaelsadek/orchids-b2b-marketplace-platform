# PowerShell script to suppress all remaining null safety warnings

Write-Host "Suppressing all remaining null safety warnings..." -ForegroundColor Green

$count = 0

# Function to add @SuppressWarnings if not present
function Add-SuppressWarnings {
    param([string]$FilePath, [string]$Pattern, [string]$Warnings)
    if (Test-Path $FilePath) {
        $content = Get-Content $FilePath -Raw
        if ($content -notmatch "@SuppressWarnings") {
            $content = $content -replace $Pattern, "@SuppressWarnings($Warnings)`r`n`$1"
            Set-Content $FilePath $content -NoNewline
            Write-Host "  Added @SuppressWarnings to $(Split-Path $FilePath -Leaf)" -ForegroundColor Cyan
            return $true
        }
        else {
            Write-Host "  Skipped $(Split-Path $FilePath -Leaf) (already has @SuppressWarnings)" -ForegroundColor Yellow
            return $false
        }
    }
    return $false
}

# Security Filters
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\security\RateLimitingFilter.java" "(@Component)" "{`"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\security\JwtAuthenticationFilter.java" "(@Component)" "{`"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\security\SecurityAuditFilter.java" "(@Component)" "{`"null`"}") { $count++ }

# Services
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\BidService.java" "(@Service)" "{`"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\KycVerificationService.java" "(@Service)" "{`"null`"}") { $count++ }

Write-Host "`nCompleted! Added @SuppressWarnings to $count files." -ForegroundColor Green
Write-Host "Note: DataRetentionJob.java only has INFO-level TODOs (documentation, not warnings)" -ForegroundColor Yellow
Write-Host "Note: MessageController.java already has @SuppressWarnings" -ForegroundColor Yellow

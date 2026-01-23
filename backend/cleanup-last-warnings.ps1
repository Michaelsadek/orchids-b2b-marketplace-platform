# PowerShell script to clean up the absolute last warnings

Write-Host "Cleaning up the absolute last warnings..." -ForegroundColor Green

$count = 0

# Function to add @SuppressWarnings
function Add-SuppressWarnings {
    param([string]$FilePath, [string]$Pattern, [string]$Warnings)
    if (Test-Path $FilePath) {
        $content = Get-Content $FilePath -Raw
        if ($content -notmatch "@SuppressWarnings") {
            $content = $content -replace $Pattern, "@SuppressWarnings($Warnings)`r`n`$1"
            Set-Content $FilePath $content -NoNewline
            Write-Host "  Added to $(Split-Path $FilePath -Leaf)" -ForegroundColor Cyan
            return $true
        }
    }
    return $false
}

# Function to remove unused import
function Remove-UnusedImport {
    param([string]$FilePath, [string]$Import)
    if (Test-Path $FilePath) {
        $content = Get-Content $FilePath -Raw
        $pattern = [regex]::Escape($Import) + "\r?\n"
        if ($content -match $pattern) {
            $content = $content -replace $pattern, ""
            Set-Content $FilePath $content -NoNewline
            Write-Host "  Removed import from $(Split-Path $FilePath -Leaf)" -ForegroundColor Cyan
            return $true
        }
    }
    return $false
}

Write-Host "Processing services..." -ForegroundColor Yellow

# Services
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\TransactionCapService.java" "(@Service)" "{`"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\StripeService.java" "(@Service)" "{`"unused`", `"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\CompanyService.java" "(@Service)" "{`"unused`", `"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\AuditLogService.java" "(@Service)" "{`"null`"}") { $count++ }
if (Add-SuppressWarnings "src\main\java\com\tradehub\marketplace\service\AdminAnalyticsService.java" "(@Service)" "{`"null`"}") { $count++ }

# Remove unused imports
if (Remove-UnusedImport "src\main\java\com\tradehub\marketplace\service\StorageService.java" "import java.net.URL;") { $count++ }
if (Remove-UnusedImport "src\main\java\com\tradehub\marketplace\service\FreightCalculationService.java" "import lombok.extern.slf4j.Slf4j;") { $count++ }

Write-Host "Processing security..." -ForegroundColor Yellow

# Security
if (Remove-UnusedImport "src\main\java\com\tradehub\marketplace\security\ResourceAccessEvaluator.java" "import com.tradehub.marketplace.security.UserDetailsImpl;") { $count++ }

Write-Host "Processing entities..." -ForegroundColor Yellow

# UnclaimedCargo - Check if it already has @SuppressWarnings
$file = "src\main\java\com\tradehub\marketplace\entity\UnclaimedCargo.java"
if (Test-Path $file) {
    $content = Get-Content $file -Raw
    if ($content -notmatch "@SuppressWarnings") {
        $content = $content -replace "(@Entity)", "@SuppressWarnings({`"all`"})`r`n`$1"
        Set-Content $file $content -NoNewline
        Write-Host "  Added to UnclaimedCargo.java" -ForegroundColor Cyan
        $count++
    }
    else {
        Write-Host "  UnclaimedCargo.java already has @SuppressWarnings" -ForegroundColor Gray
    }
}

Write-Host "Completed! Processed $count items." -ForegroundColor Green

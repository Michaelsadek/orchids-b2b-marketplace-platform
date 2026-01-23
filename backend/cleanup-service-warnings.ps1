# PowerShell script to add @SuppressWarnings to service files with null safety warnings

Write-Host "Adding @SuppressWarnings annotations to service files..." -ForegroundColor Green

# Function to add @SuppressWarnings if not already present
function Add-SuppressWarnings {
    param(
        [string]$FilePath,
        [string]$Pattern,
        [string]$Warnings
    )
    
    if (Test-Path $FilePath) {
        $content = Get-Content $FilePath -Raw
        
        # Check if @SuppressWarnings already exists
        if ($content -notmatch "@SuppressWarnings") {
            # Add @SuppressWarnings before the class/interface declaration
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
    else {
        Write-Host "  File not found: $FilePath" -ForegroundColor Red
        return $false
    }
}

# Function to remove unused imports
function Remove-UnusedImport {
    param(
        [string]$FilePath,
        [string]$ImportPattern
    )
    
    if (Test-Path $FilePath) {
        $content = Get-Content $FilePath -Raw
        $content = $content -replace $ImportPattern, ""
        Set-Content $FilePath $content -NoNewline
    }
}

$count = 0

# OwnershipValidationService.java (security package)
$file = "src\main\java\com\tradehub\marketplace\security\OwnershipValidationService.java"
if (Add-SuppressWarnings $file "(@Service)" "{`"unused`", `"null`"}") { $count++ }

# OwnershipValidationService.java (service package)
$file = "src\main\java\com\tradehub\marketplace\service\OwnershipValidationService.java"
if (Add-SuppressWarnings $file "(@Service)" "{`"null`"}") { $count++ }

# EscrowService.java
$file = "src\main\java\com\tradehub\marketplace\service\EscrowService.java"
if (Add-SuppressWarnings $file "(@Service)" "{`"unused`", `"null`"}") { $count++ }

# TrustScoreService.java
$file = "src\main\java\com\tradehub\marketplace\service\TrustScoreService.java"
if (Test-Path $file) {
    # Remove unused import first
    Remove-UnusedImport $file "import java\.util\.ArrayList;\r?\n"
    if (Add-SuppressWarnings $file "(@Service)" "{`"unused`", `"null`"}") { $count++ }
}

Write-Host "`nCompleted! Added @SuppressWarnings to $count files." -ForegroundColor Green
Write-Host "Note: DataRetentionJob.java only has INFO-level TODOs (no action needed)" -ForegroundColor Yellow

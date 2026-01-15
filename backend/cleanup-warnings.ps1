#!/usr/bin/env pwsh
# Comprehensive cleanup script for remaining warnings

Write-Host "Cleaning up remaining warnings..." -ForegroundColor Cyan

# List of files with unused imports to clean
$filesToClean = @(
    @{
        File = "backend/src/main/java/com/tradehub/marketplace/controller/OnboardingController.java"
        UnusedImport = "import com.tradehub.marketplace.entity.Company;"
    },
    @{
        File = "backend/src/main/java/com/tradehub/marketplace/controller/SecureAuthController.java"
        UnusedImport = "import com.tradehub.marketplace.dto.AuthDTO;"
    },
    @{
        File = "backend/src/main/java/com/tradehub/marketplace/controller/StripeController.java"
        UnusedImport = "import com.stripe.model.StripeObject;"
    },
    @{
        File = "backend/src/main/java/com/tradehub/marketplace/controller/SubscriptionController.java"
        UnusedImport = "import com.tradehub.marketplace.entity.User;"
    },
    @{
        File = "backend/src/main/java/com/tradehub/marketplace/service/ProductService.java"
        UnusedImport = "import com.tradehub.marketplace.entity.Company;"
    },
    @{
        File = "backend/src/main/java/com/tradehub/marketplace/service/TrustScoreService.java"
        UnusedImport = "import java.util.ArrayList;"
    }
)

foreach ($item in $filesToClean) {
    $filePath = $item.File
    $unusedImport = $item.UnusedImport
    
    if (Test-Path $filePath) {
        Write-Host "Processing: $filePath" -ForegroundColor Yellow
        $content = Get-Content $filePath -Raw
        $newContent = $content -replace [regex]::Escape($unusedImport) + "`r?`n", ""
        Set-Content -Path $filePath -Value $newContent -NoNewline
        Write-Host "  ✓ Removed unused import" -ForegroundColor Green
    }
}

Write-Host "`nCleanup complete!" -ForegroundColor Green
Write-Host "`nNote: DTO field warnings are expected (used by Jackson for JSON serialization)" -ForegroundColor Cyan
Write-Host "Note: Null safety warnings can be suppressed with @SuppressWarnings(`"null`")" -ForegroundColor Cyan

$ErrorActionPreference = "Stop"

if (-not $env:SONAR_HOST_URL) {
    throw "SONAR_HOST_URL is not set. Example: http://localhost:9000"
}

if (-not $env:SONAR_TOKEN) {
    throw "SONAR_TOKEN is not set."
}

Write-Host "Running backend tests first..." -ForegroundColor Cyan
.\run-all-backend-tests.ps1

Write-Host "Running frontend tests..." -ForegroundColor Cyan
Push-Location "..\..\..\Downloads\booknest-frontend"
try {
    npm run test:ci
} finally {
    Pop-Location
}

Write-Host "Running SonarScanner..." -ForegroundColor Cyan
sonar-scanner `
  -Dsonar.host.url=$env:SONAR_HOST_URL `
  -Dsonar.token=$env:SONAR_TOKEN `
  -Dproject.settings=sonar-project.properties

Write-Host "SonarQube scan completed." -ForegroundColor Green

$ErrorActionPreference = "Stop"

$services = @(
    "book-service\book-service",
    "BookNestApiGateway\BookNestApiGateway",
    "BookNestAuthService\BookNestAuthService",
    "BookNestBookService\BookNestBookService",
    "cart\cart",
    "eurekaserver\eureka-server",
    "notificaation\notification",
    "order\order",
    "review\review",
    "wallet\wallet",
    "wishlist\wishlist"
)

foreach ($service in $services) {
    Write-Host "`n=== Running tests for $service ===" -ForegroundColor Cyan
    Push-Location $service
    try {
        mvn test
    } finally {
        Pop-Location
    }
}

Write-Host "`nAll backend microservice tests completed." -ForegroundColor Green

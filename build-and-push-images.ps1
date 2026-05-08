$ErrorActionPreference = "Stop"

if (-not $env:DOCKER_REGISTRY) {
    throw "DOCKER_REGISTRY is not set. Example: ghcr.io/your-org"
}

if (-not $env:IMAGE_TAG) {
    $env:IMAGE_TAG = "latest"
}

$services = @(
    @{ Name = "booknest-eureka-server"; Path = "eurekaserver\eureka-server" },
    @{ Name = "booknest-api-gateway"; Path = "BookNestApiGateway\BookNestApiGateway" },
    @{ Name = "booknest-auth-service"; Path = "BookNestAuthService\BookNestAuthService" },
    @{ Name = "booknest-book-service"; Path = "book-service\book-service" },
    @{ Name = "booknest-cart-service"; Path = "cart\cart" },
    @{ Name = "booknest-order-service"; Path = "order\order" },
    @{ Name = "booknest-wallet-service"; Path = "wallet\wallet" },
    @{ Name = "booknest-review-service"; Path = "review\review" },
    @{ Name = "booknest-notification-service"; Path = "notificaation\notification" },
    @{ Name = "booknest-wishlist-service"; Path = "wishlist\wishlist" }
)

foreach ($service in $services) {
    $image = "$($env:DOCKER_REGISTRY)/$($service.Name):$($env:IMAGE_TAG)"
    Write-Host "`nBuilding $image from $($service.Path)" -ForegroundColor Cyan
    docker build -t $image $service.Path
    Write-Host "Pushing $image" -ForegroundColor Yellow
    docker push $image
}

Write-Host "`nAll backend images built and pushed." -ForegroundColor Green

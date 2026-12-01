# SmartXerox Printer Service API

Base URL: http://localhost:8086/api/v1/printers

- POST / — register printer
- GET /{printerId} — printer details
- GET /shop/{shopId} — shop printers
- PATCH /{printerId}/status — update printer status
- GET /{printerId}/readiness — capability and paper-stock check
- POST /{printerId}/inventory/refill — refill paper stock
- POST /{printerId}/inventory/consume — consume paper stock idempotently
- GET /health — public health endpoint

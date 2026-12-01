# SmartXerox Printer Service API

Base URL: `http://localhost:8086/api/v1/printers`

Management mutations require `X-Printer-Admin-Key`.

## Register printer
`POST /` — printer defaults to OFFLINE and supported paper inventory starts at zero.

## Printer status
`PATCH /{printerId}/status` — set ONLINE, OFFLINE, ERROR, or PAUSED.

## Shop printers
`GET /shop/{shopId}` — admin key required.

## Paper inventory
`GET /{printerId}/inventory?paperSize=A4` — current stock and low-stock flag.

`POST /{printerId}/inventory/refill` — admin key required; records a refill adjustment with an idempotency key.

## Readiness
`POST /{printerId}/readiness` checks printer state, paper size, color/duplex capability, and stock.

Request:
```json
{"pages":10,"copies":2,"paperSize":"A4","sides":"DUPLEX","color":false}
```
Required sheets = ceil(pages / 2) × copies for duplex; pages × copies for simplex.

## Consume inventory
`POST /{printerId}/inventory/consume` — admin key required. Requires a clean readiness check and records an idempotent stock decrement associated with the order.

## Health
`GET /health` — public.

Stock is never decremented below zero. Repeated idempotency keys with changed request parameters are rejected.

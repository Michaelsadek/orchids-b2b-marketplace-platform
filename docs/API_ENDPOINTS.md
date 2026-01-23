# Teleport B2B Marketplace - API Documentation

## Overview

This document describes the REST API endpoints for the Teleport B2B Import-Export Marketplace platform.

**Base URL:** `https://api.teleport.io/v1` (Production)  
**Base URL:** `http://localhost:8081/api` (Development)

---

## Authentication

### Sign In
```http
POST /auth/signin
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass@123"
}
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "user": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "role": "BUYER"
  }
}
```

### Register Company
```http
POST /auth/signup/company
Content-Type: application/json

{
  "email": "company@example.com",
  "password": "SecurePass@123",
  "name": "John Doe",
  "companyName": "Acme Trading Ltd",
  "registrationNumber": "UK123456789",
  "country": "United Kingdom",
  "businessType": "Trading Company"
}
```

### Register Individual
```http
POST /auth/signup/individual
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass@123",
  "name": "John Doe"
}
```

### OAuth Callback
```http
GET /auth/oauth/{provider}/callback?code={code}&state={state}
```
Providers: `google`, `microsoft`, `apple`

---

## Companies

### List Companies
```http
GET /companies?page=0&size=20&verified=true&country=US
Authorization: Bearer {token}
```

### Get Company
```http
GET /companies/{companyId}
Authorization: Bearer {token}
```

### Update Company
```http
PUT /companies/{companyId}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Updated Company Name",
  "description": "Updated description",
  "address": "123 New Street"
}
```

---

## Company Verification

### Get Verification Status
```http
GET /companies/{companyId}/verification
Authorization: Bearer {token}
```

**Response:**
```json
{
  "companyId": 1,
  "status": "PENDING",
  "documents": [
    {
      "id": 1,
      "type": "BUSINESS_REGISTRATION",
      "fileName": "business_cert.pdf",
      "status": "PENDING",
      "uploadedAt": "2026-01-20T10:30:00Z"
    }
  ],
  "submittedAt": "2026-01-20T10:30:00Z"
}
```

### Upload Verification Document
```http
POST /companies/{companyId}/verification/documents
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [binary]
documentType: BUSINESS_REGISTRATION | TAX_CERTIFICATE | IMPORT_EXPORT_LICENSE
```

---

## Products

### List Products
```http
GET /products?page=0&size=20&category={category}&search={query}
Authorization: Bearer {token}
```

### Create Product
```http
POST /products
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Industrial Steel Bolts M10",
  "description": "High-quality stainless steel bolts",
  "category": "Industrial Hardware",
  "price": 0.50,
  "currency": "USD",
  "minimumOrder": 1000,
  "unit": "pieces"
}
```

### Get Product
```http
GET /products/{productId}
Authorization: Bearer {token}
```

---

## RFQs (Request for Quotes)

### Create RFQ
```http
POST /rfqs
Authorization: Bearer {token}
Content-Type: application/json

{
  "title": "Industrial Steel Bolts M10",
  "category": "Industrial Hardware",
  "description": "Looking for high-quality stainless steel bolts...",
  "quantity": 10000,
  "unit": "pieces",
  "targetPrice": 0.45,
  "currency": "USD",
  "deliveryDate": "2026-03-01",
  "destinationCountry": "United States",
  "destinationPort": "Los Angeles",
  "incoterm": "FOB",
  "visibility": "PUBLIC",
  "certifications": ["ISO 9001", "CE"]
}
```

### List RFQs
```http
GET /rfqs?page=0&size=20&status=OPEN&category={category}
Authorization: Bearer {token}
```

### Get RFQ
```http
GET /rfqs/{rfqId}
Authorization: Bearer {token}
```

### Submit Quote
```http
POST /rfqs/{rfqId}/quotes
Authorization: Bearer {token}
Content-Type: application/json

{
  "unitPrice": 0.42,
  "currency": "USD",
  "quantity": 10000,
  "deliveryDays": 30,
  "validUntil": "2026-02-15",
  "notes": "Can offer 5% discount for orders over 50,000 units",
  "termsAndConditions": "Standard terms apply"
}
```

### List Quotes for RFQ
```http
GET /rfqs/{rfqId}/quotes
Authorization: Bearer {token}
```

---

## Orders

### Create Order from Quote
```http
POST /orders
Authorization: Bearer {token}
Content-Type: application/json

{
  "quoteId": 123,
  "shippingAddress": {
    "address": "123 Main St",
    "city": "Los Angeles",
    "state": "CA",
    "country": "US",
    "postalCode": "90001"
  }
}
```

### Get Order
```http
GET /orders/{orderId}
Authorization: Bearer {token}
```

### List Orders
```http
GET /orders?page=0&size=20&status={status}
Authorization: Bearer {token}
```

**Status:** `PENDING`, `CONFIRMED`, `IN_PRODUCTION`, `SHIPPED`, `DELIVERED`, `COMPLETED`, `CANCELLED`

---

## Escrow

### Get Escrow Details
```http
GET /escrows/{orderId}
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": "ESC-2026-001234",
  "orderId": "ORD-2026-005678",
  "totalAmount": 125000,
  "currency": "USD",
  "status": "ACTIVE",
  "milestones": [
    {
      "id": "m1",
      "name": "Initial Deposit",
      "amount": 37500,
      "percentage": 30,
      "status": "RELEASED",
      "releasedAt": "2026-01-10T15:00:00Z"
    },
    {
      "id": "m2",
      "name": "Production Complete",
      "amount": 50000,
      "percentage": 40,
      "status": "READY",
      "documentsRequired": ["QUALITY_INSPECTION", "PACKING_LIST"]
    }
  ]
}
```

### Release Milestone
```http
POST /escrows/{escrowId}/milestones/{milestoneId}/release
Authorization: Bearer {token}
Content-Type: application/json
X-MFA-Code: 123456

{
  "notes": "Quality inspection passed, releasing funds"
}
```

### Raise Dispute
```http
POST /escrows/{escrowId}/disputes
Authorization: Bearer {token}
Content-Type: application/json

{
  "reason": "QUALITY_ISSUE",
  "description": "Products do not match specifications",
  "evidence": ["doc-id-1", "doc-id-2"]
}
```

---

## Documents

### Upload Document
```http
POST /documents
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [binary]
documentType: COMMERCIAL_INVOICE | BILL_OF_LADING | CERTIFICATE_OF_ORIGIN | etc
orderId: ORD-2026-005678 (optional)
```

### Get Document
```http
GET /documents/{documentId}
Authorization: Bearer {token}
```

### List Documents
```http
GET /documents?orderId={orderId}&type={type}
Authorization: Bearer {token}
```

### Document Types
- `COMMERCIAL_INVOICE`
- `PROFORMA_INVOICE`
- `BILL_OF_LADING`
- `CERTIFICATE_OF_ORIGIN`
- `PACKING_LIST`
- `QUALITY_INSPECTION`
- `CUSTOMS_DECLARATION`
- `IMPORT_LICENSE`
- `EXPORT_LICENSE`

---

## Shipments

### Get Shipment
```http
GET /shipments/{shipmentId}
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": "SHIP-2026-001",
  "orderId": "ORD-2026-005678",
  "carrier": "Maersk",
  "trackingNumber": "MSKU1234567",
  "status": "IN_TRANSIT",
  "origin": {
    "port": "Shanghai",
    "country": "CN"
  },
  "destination": {
    "port": "Los Angeles",
    "country": "US"
  },
  "estimatedArrival": "2026-02-15",
  "events": [
    {
      "date": "2026-01-20T08:00:00Z",
      "status": "DEPARTED_ORIGIN",
      "location": "Shanghai Port",
      "description": "Container departed origin port"
    }
  ]
}
```

### List Shipments
```http
GET /shipments?orderId={orderId}&status={status}
Authorization: Bearer {token}
```

---

## Messages

### Send Message
```http
POST /messages
Authorization: Bearer {token}
Content-Type: application/json

{
  "recipientId": 123,
  "subject": "Question about Order #ORD-2026-005678",
  "body": "Hello, I have a question about..."
}
```

### List Conversations
```http
GET /messages/conversations
Authorization: Bearer {token}
```

### Get Conversation
```http
GET /messages/conversations/{conversationId}
Authorization: Bearer {token}
```

---

## Admin Endpoints

### List Pending Verifications
```http
GET /admin/verifications?status=PENDING
Authorization: Bearer {token}
X-Role: ADMIN
```

### Approve Document
```http
POST /admin/verifications/{documentId}/approve
Authorization: Bearer {token}
X-Role: ADMIN
Content-Type: application/json

{
  "notes": "Document verified successfully"
}
```

### Reject Document
```http
POST /admin/verifications/{documentId}/reject
Authorization: Bearer {token}
X-Role: ADMIN
Content-Type: application/json

{
  "reason": "Document is expired",
  "notes": "Please upload a current document"
}
```

### Approve Company
```http
POST /admin/companies/{companyId}/approve
Authorization: Bearer {token}
X-Role: ADMIN
```

### Suspend User
```http
POST /admin/users/{userId}/suspend
Authorization: Bearer {token}
X-Role: ADMIN
Content-Type: application/json

{
  "reason": "Repeated policy violations",
  "duration": "30d"
}
```

---

## Audit Logs

### Get Audit Logs
```http
GET /admin/audit-logs?entityType={type}&entityId={id}&action={action}&from={date}&to={date}
Authorization: Bearer {token}
X-Role: ADMIN
```

**Response:**
```json
{
  "logs": [
    {
      "id": 1,
      "timestamp": "2026-01-20T10:30:00Z",
      "userId": 123,
      "action": "DOCUMENT_UPLOAD",
      "entityType": "DOCUMENT",
      "entityId": "doc-123",
      "details": {
        "documentType": "BILL_OF_LADING",
        "fileName": "bol.pdf"
      },
      "ipAddress": "192.168.1.1"
    }
  ]
}
```

---

## Error Responses

All error responses follow this format:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": ["email is required", "password must be at least 8 characters"],
  "timestamp": "2026-01-20T10:30:00Z"
}
```

### Common Error Codes

| Status | Error | Description |
|--------|-------|-------------|
| 400 | Bad Request | Invalid input data |
| 401 | Unauthorized | Missing or invalid token |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Resource already exists |
| 422 | Unprocessable Entity | Business logic error |
| 429 | Too Many Requests | Rate limit exceeded |
| 500 | Internal Server Error | Server error |

---

## Rate Limits

| Endpoint Type | Limit | Window |
|--------------|-------|--------|
| General API | 60 req | 1 min |
| Authentication | 5 req | 1 min |
| File Upload | 10 req | 1 min |
| Admin Operations | 30 req | 1 min |

Rate limit headers are included in all responses:
- `X-RateLimit-Limit`
- `X-RateLimit-Remaining`
- `X-RateLimit-Reset`

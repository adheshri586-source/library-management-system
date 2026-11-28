# Library Management System — REST API Documentation

Base URL: `http://localhost:8080/api`

All endpoints except `/api/auth/login` and `/api/auth/register` require:
```
Authorization: Bearer <JWT_TOKEN>
```

## Authentication

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@library.com","password":"admin123"}'
```

### Register Member
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Jane Doe","email":"jane@example.com","password":"password123","phone":"555-0199"}'
```

## Books & Catalogue

### Search Books (Paginated & Sorted)
```bash
curl "http://localhost:8080/api/books?search=Clean&availableOnly=true&page=0&size=10&sortBy=title&sortDir=asc" \
  -H "Authorization: Bearer $TOKEN"
```

### Create Book (Admin / Librarian)
```bash
curl -X POST http://localhost:8080/api/books \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"isbn":"978-0134494166","title":"Clean Architecture","author":"Robert C. Martin","publisher":"Prentice Hall","publicationYear":2017,"categoryId":1,"shelfLocation":"CS-A4","initialCopies":2}'
```

## Members & Staff

### List Users (Admin / Librarian)
```bash
curl "http://localhost:8080/api/members?role=MEMBER&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

## Circulation (Loans, Returns, Renewals)

### Issue Book (Admin / Librarian, Transactional)
```bash
curl -X POST http://localhost:8080/api/loans/issue \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"memberId":3,"bookId":1,"notes":"Standard 14-day loan"}'
```

### Return Book (Admin / Librarian, Transactional + Auto-Fine & Reservation Queue)
```bash
curl -X POST http://localhost:8080/api/loans/1/return \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"notes":"Returned in good condition"}'
```

### Renew Loan (Member for own loan, or Staff)
```bash
curl -X POST http://localhost:8080/api/loans/1/renew \
  -H "Authorization: Bearer $TOKEN"
```

## Reservations

### Place Hold Request
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"bookId":1}'
```

## Fines

### Pay Fine (Admin / Librarian)
```bash
curl -X POST http://localhost:8080/api/fines/1/pay \
  -H "Authorization: Bearer $TOKEN"
```

## Feedback & Reviews

### Submit Feedback (Any Authenticated User / Member)
```bash
curl -X POST http://localhost:8080/api/feedbacks \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"category":"BOOK","title":"Need more cloud computing books","comments":"Please add AWS certified architect guides","rating":5}'
```

### List Feedback (Members see their own, Staff see all)
```bash
curl "http://localhost:8080/api/feedbacks?status=PENDING&page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
```

### Respond to Feedback (Admin / Librarian)
```bash
curl -X POST http://localhost:8080/api/feedbacks/1/respond \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"response":"We have ordered 3 new AWS guides for next month.","status":"RESOLVED"}'
```

## Reports & Settings

- `GET /api/reports/dashboard` — Summary counts & fine totals
- `GET /api/reports/overdue?page=0&size=10` — Overdue loans report (Admin / Librarian)
- `GET /api/reports/activity?page=0&size=15` — Borrowing activity report (Admin / Librarian)
- `GET /api/settings` — Read library circulation & fine rules
- `PUT /api/settings` — Update library rules (Admin only)

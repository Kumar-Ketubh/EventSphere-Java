# EventSphere

A campus event booking app for college students. Browse talks, workshops and fests, book a seat, get a ticket with a booking code, add it to your calendar, and cancel before the event starts.

**Live:** https://eventsphere-java.onrender.com
(Free hosting: the first visit after a quiet spell can take up to a minute to wake up.)

**Demo login:** `student@college.edu` / `password123`

## Features

- Sign up and log in (JWT tokens)
- Events dashboard grouped as **On now**, **Coming up** and **Past events**, with seats left
- Book a seat: duplicates and full events are refused, and seat counts stay correct even when many people book at once (transaction + row lock)
- **My bookings** page
- Ticket page with a booking code (e.g. `ES-0042`), **Download ticket** (save as PDF) and **Add to calendar** (`.ics`)
- Cancel a booking before the event starts, which frees the seat
- Works on phones and desktops

## Tech stack

| Part | Technology |
|---|---|
| Back end | Java 17, Spring Boot 3.2 (Web, JDBC, Security, OAuth2 Resource Server) |
| Database | H2 in-memory (local), PostgreSQL (deployed) |
| Front end | React 18, Vite, Tailwind CSS, shadcn/ui, Magic UI |
| Tests | JUnit 5, Mockito |
| Deployment | Docker on Render |

## Run it locally

You need Java 17, Maven and Node.js 18+.

```bash
# 1. Back end (http://localhost:8080)
cd backend
mvn spring-boot:run
```

```bash
# 2. Front end (http://localhost:5173), in a second terminal
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 and log in with the demo account. The local database is in memory, so data resets when the back end restarts.

Run the tests with `cd backend && mvn test`.

## Configuration

| Variable | Purpose | Default |
|---|---|---|
| `DATABASE_URL` | PostgreSQL connection (`postgres://user:pass@host:port/db`) | In-memory H2 |
| `EVENTSPHERE_JWT_SECRET` | Key used to sign login tokens (32+ characters) | Random key per start (logins end on restart) |
| `CORS_ALLOWED_ORIGINS` | Front-end origins allowed to call the API | `http://localhost:5173,http://localhost:3000` |
| `PORT` | Server port | `8080` |

## Project layout

```
backend/    Spring Boot REST API (controller -> service -> repository -> database)
frontend/   React single-page app
Dockerfile  Builds the front end and back end into one image
FLOW.md     How a request moves through the app
DECISIONS.md  Why things are built the way they are
```

## Team

| Name | Roll number |
|---|---|
| Aditya Kochar | 1024030310 |
| Kumar Ketubh | 1024030311 |
| Jaskaran Singh | 1024031181 |

Built for UCS553: Enterprise Web Application, Thapar Institute of Engineering & Technology, under the guidance of Saurabh Arora.

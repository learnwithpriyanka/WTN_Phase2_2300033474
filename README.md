# Wipro TalentNext · Java Full Stack Phase 2 Submission

**Roll Number:** `2300033474` · **Repository:** `WTN_Phase2_2300033474`

## Structure

```
WTN_Phase2_2300033474/
├── README.md
├── Lab_Practice_Exercises/
│   ├── Backend/              Day01–Day13 (Spring REST, JPA, testing, OpenAPI, microservices, Eureka, Gateway, Resilience4J, Kafka, GenAI)
│   ├── React/                Day14–Day22 (setup, components, props/state, events, forms, HOC, Context/Router, Node, API integration)
│   └── TypeScript-Angular/   Day23–Day32 (TypeScript, Angular CLI, binding, directives/pipes, lifecycle, services/DI, routing, forms, Material)
└── Capstone_Project/         Evently — Event Management and Ticket Booking System
    ├── Frontend/             React 19 + TypeScript
    ├── Backend/              Spring Cloud Gateway + 7 Spring Boot microservices (auth, organizer, event, ticket, payment, check-in, notification)
    ├── Database/             MySQL schema and seed scripts
    ├── Documentation/        Architecture, API, demo walkthrough, verification
    ├── Postman/              API collection
    └── Screenshots/          Application screenshots
```

## Lab Practice Exercises

All 32 day-wise lab exercises are completed with source code. Each day folder
contains a README (concepts, exercises completed, how to run, expected output)
plus the code for that day. Track-wise checklists are in
`Backend/CHECKLIST.md`, `React/CHECKLIST.md` and
`TypeScript-Angular/CHECKLIST.md`.

## Capstone Project — Evently

Event Management and Ticket Booking System (Project 16). Organizers publish
events and control seats; students discover events, reserve tickets with
sandbox payment, and receive one pass per guest; check-in admits each pass
once; organizers compare sales with attendance and export CSV reports.

Stack: React 19 + TypeScript → Spring Cloud Gateway (JWT validation) →
seven Spring Boot services → MySQL + Apache Kafka. Payments are simulated
for the local demo; no real financial details are collected.

## How to Run (Capstone)

Requires Docker Desktop (Linux containers, Compose v2+, ~8 GB memory).

```sh
cd Capstone_Project
[ -f .env ] || cp .env.example .env
docker compose build gateway
docker compose up -d --no-build
```

Open http://localhost:4000 after http://localhost:4000/api/health reports
`status: ok`. Demo accounts and the full walkthrough are in
`Capstone_Project/README.md` and `Capstone_Project/Documentation/DEMO.md`.

Frontend only (development):

```sh
cd Capstone_Project/Frontend
npm ci
npm run build
```

## Evaluation Checklist

- [x] Lab exercises Day01–Day32 completed with code and READMEs
- [x] Capstone frontend (React + TypeScript) — build verified
- [x] Capstone backend microservices with gateway, JWT, Kafka, MySQL
- [x] Database schema and seed scripts included
- [x] Postman collection included
- [x] Architecture and demo documentation included
- [x] Screenshots included

Note: backend services are built and run through Docker Compose as documented
above; verify with `docker compose build` on a machine with Docker/Java.

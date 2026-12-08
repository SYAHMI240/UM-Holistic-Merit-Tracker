# UM Holistic Merit Tracker (Group W ASSISTS)

**Universiti Malaya — Fundamentals of Programming (FOP) Hackathon**  
**Track 2:** Campus Life & Student Services

A full-stack Java + HTML/CSS/JS companion platform that bridges the gaps in STARecs by tracking pending AJK approvals, unregistered external community events, academic achievements, and semester-by-semester subject carry marks & CGPA—powered by a hybrid AI Auto-Classifier and Merit Advisor.

---

## 1. Repository Structure

```text
├── docs/
│   ├── AGENTS.md           # AI prompt guardrails (strict zero-collections & workflow rules)
│   ├── SPEC.md             # Approved system specification, OOP design, & schemas
│   └── TICKETS.md          # Vertical task breakdown (T01–T08) & verification checks
├── src/
│   ├── model/              # MeritEntry & User inheritance hierarchies, SubjectRecord, GradeScale
│   ├── exception/          # 6 custom exceptions (InvalidEntryException, InvalidWeightageException, etc.)
│   ├── service/            # Plain-array managers, FileManager (.txt I/O), AIService, MeritService
│   ├── ui/                 # HttpApiServer.java (localhost:8080 bridge)
│   └── Main.java           # Application entry point
├── frontend/               # index.html, style.css, app.js (thin UI layer)
├── data/                   # Persistent pipe-delimited files (users.txt, merit.txt, subjects.txt)
└── out/                    # Compiled .class files (git-ignored)
```

---

## 2. Quickstart: Compile & Run

**Prerequisites:** Java JDK 17+ installed (`javac` and `java` available in terminal). No Maven, Gradle, or external JARs required.

### Step 1: Set Your Gemini API Key (Optional for Offline Fallback)
The AI Auto-Classifier and Merit Advisor read `GEMINI_API_KEY` from your environment variables. If unset, the system gracefully catches `AIServiceException` and falls back to Java keyword rules.

* **Windows PowerShell:**
  ```powershell
  $env:GEMINI_API_KEY="your_api_key_here"
  ```
* **Mac / Linux:**
  ```bash
  export GEMINI_API_KEY="your_api_key_here"
  ```

### Step 2: Compile & Start the Server
* **Windows PowerShell:**
  ```powershell
  mkdir -Force out
  javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
  java -cp out Main
  ```
* **Mac / Linux:**
  ```bash
  mkdir -p out
  javac -d out $(find src -name "*.java")
  java -cp out Main
  ```

Open **`http://localhost:8080`** in your browser.

### Demo Accounts (Seeded in `data/users.txt`)
| Role | User ID | Password | Notes |
| :--- | :--- | :--- | :--- |
| **Student** | `S001` | `pass123` | Pre-loaded with sample merit entries & 2 subjects |
| **Student (Fresher)** | `S002` | `pass123` | Empty profile for testing fresh onboarding |
| **Admin / AJK** | `A001` | `admin123` | Reviewer queue to approve/reject `PENDING` entries |

---

## 3. Team Workflow & Ticket Assignment

We are building strictly via `docs/TICKETS.md`. **Do not build multiple tickets in one long AI chat.**

### Ticket Split
* **Member A:** `T01` (Models + Custom Exceptions) → `T02` (Plain-array managers + `.txt` File I/O)
* **Member B:** `T03` (Merit business rules) → `T04` (Hybrid Gemini `AIService`)
* **Member C:** `T05` (Java `HttpServer` bridge) → `T06` (Frontend login, Merit tab, Admin queue)
* **Member D:** `T07` (CGPA & Carry-Mark backend) → `T08` (CGPA endpoints + Academic tab)

> **Execution Order:** `T01` must be merged first. Once `T01` is on `main`, `T02`, `T04`, and `T07` can be developed in parallel.

### How to Implement Your Ticket with AI
1. Pull the latest `main` branch and create a feature branch (e.g., `git checkout -b feat/T01-models`).
2. Open a **brand-new chat** in Claude / ChatGPT / Gemini.
3. Paste the contents of `docs/AGENTS.md`, `docs/SPEC.md`, and **only your assigned ticket** from `docs/TICKETS.md`.
4. Type `/implement T0X` (replacing `T0X` with your ticket ID).
5. Run the ticket's **Verification Check** locally before opening a Pull Request.

---

## 4. Mandatory Hackathon Guardrails (Check Before Every Push)

Every PR will be rejected if it violates any FOP rubric rule:

1. **Zero `java.util.*` Imports:** Never use `ArrayList`, `HashMap`, `List`, `Map`, `Set`, or `Collections`. Store all objects in plain fixed-size arrays (`MeritEntry[]`, `User[]`, `SubjectRecord[]`) with explicit integer counters (`int xxxCount`).
2. **Mandatory Zero-Collections Scan:** Run this before every commit—it must return **zero matches**:
   * **PowerShell:**
     ```powershell
     Select-String -Path src\*\*.java -Pattern "java\.util|ArrayList|HashMap|List<|Map<|Set<|Collections"
     ```
   * **Mac / Linux:**
     ```bash
     grep -rnE "java\.util|ArrayList|LinkedList|HashMap|HashSet|Vector|List<|Map<|Set<|Collections" src
     ```
3. **Pure Java Backend:** Keep all calculations, validation rules, and file I/O in Java. JavaScript in `/frontend` only sends `fetch()` requests and renders responses.
4. **Never Commit Secrets:** Never paste API keys into source files or `data/*.txt`.
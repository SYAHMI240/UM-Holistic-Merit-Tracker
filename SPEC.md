# SPEC.md — UM Holistic Merit Tracker

**Group:** W ASSISTS | **Track 2:** Campus Life & Student Services | **Status:** APPROVED

> All open items were resolved at approval (see Section 8).

---

## 1. Project Overview, Objectives & User Roles

**Problem.** STARecs only reflects formally registered records. Three things fall through the gap: pending AJK updates, unregistered external community events, and academic achievements. Students also have no single place to see merit and academic standing together.

**Objectives**
1. Let students log merit entries (official UM events, external community events, academic achievements) and see their status.
2. Let Admin/AJK reviewers approve or reject pending entries.
3. Auto-classify a free-text activity description with an AI Classifier, and give a short AI Merit Advisor summary.
4. Track subjects, carry-mark components, grades, semester GPA, and cumulative CGPA.

**User roles** (role switcher / simple login with pre-seeded accounts, standing in for the UM database)

| Role | Can do |
|---|---|
| Student | Add merit entries, use AI Classifier and Advisor, manage own subjects/scores, view own CGPA |
| Admin (AJK reviewer) | View the pending queue, approve/reject entries with a note |

**Out of scope:** real STARecs integration, password hashing, retakes, multi-university support, real UM merit weights.

---

## 2. Business Rules (and the exception each triggers)

| # | Rule | Exception |
|---|---|---|
| R1 | Title must not be blank; date must be valid `YYYY-MM-DD` and not in the future; hours (external events) must be > 0 | `InvalidEntryException` |
| R2 | Same student + same title + same date cannot be submitted twice | `DuplicateEntryException` |
| R3 | Login requires a matching user ID and password | `InvalidLoginException` |
| R4 | Only Admin can approve/reject; a Student calling a review endpoint is refused. The server re-checks the role on every request | `UnauthorizedActionException` |
| R5 | AI call fails, times out, or returns unparseable output. The system falls back to keyword rules and tells the user | `AIServiceException` |
| R6 | A subject's component weights must sum to exactly 100; each score must be between 0 and its component weight | `InvalidWeightageException` |
| R7 | Only `PENDING` entries can be reviewed. Approved merit points count toward totals; pending and rejected do not | `InvalidEntryException` |
| R8 | Delete: a Student may delete only their own `PENDING` entries; Admin may delete any entry; an unknown id is refused | `UnauthorizedActionException` / `InvalidEntryException` |

All exceptions extend `Exception`, are `throw`n in the service layer, and are `catch`ed in the HTTP handlers, which turn them into a JSON error that the frontend shows as a user-friendly popup.

---

## 3. OOP & Inheritance Design

**Hierarchy A: Merit**
```
abstract MeritEntry  (id, studentId, title, date, status)
  abstract double/int calculateMeritPoints()      // polymorphic
  abstract String getTypeLabel()
  ├── OfficialUMEvent          extra1 = role (Participant|AJK), extra2 = level (Faculty|University|National)
  ├── ExternalCommunityEvent   extra1 = hours, extra2 = organisation
  └── AcademicAchievement      extra1 = type (DeansList|Competition), extra2 = level (Faculty|University|National|International)
```

**Demo point model (approved)** (clearly labelled as a simplified model, not real UM weights):

| Subclass | `calculateMeritPoints()` |
|---|---|
| OfficialUMEvent | role base (Participant 3, AJK 6) + level bonus (Faculty 0, University 2, National 4) |
| ExternalCommunityEvent | 1 point per 2 hours, capped at 10 |
| AcademicAchievement | DeansList 8; Competition by level: Faculty 5, University 8, National 12, International 15 |

**Hierarchy B: Users**
```
abstract User (id, name, password)
  abstract String[] getMenuOptions()               // polymorphic
  ├── Student
  └── Admin
```

**Standalone classes (no inheritance needed):** `SubjectRecord` (code, name, credits, semester, `AssessmentComponent[]`), `AssessmentComponent` (name, weight, score), `GradeScale` (hardcoded table, Section 4).

**Services (plain arrays + counters only):** `UserManager`, `MeritManager`, `SubjectManager`, `FileManager`, `AIService`, `HttpApiServer`.

---

## 4. Plain Array Storage & `.txt` File Schema

**Arrays** (fixed size, each with an `int xxxCount`)

| Array | Capacity |
|---|---|
| `User[] users` | 100 |
| `MeritEntry[] merits` | 500 |
| `SubjectRecord[] subjects` | 300 |
| `AssessmentComponent[]` per subject | 8 |

Delete = shift left (`arr[i] = arr[i+1]`) then `count--`. No `java.util` collections are declared anywhere. (The `HttpServer` API's own `Headers` type is used only through its methods and never stored in our own variables.)

**Files** (`|` between fields; `;` between components; `:` between a component's name and weight)

`data/users.txt` — `id|role|name|password`
```
S001|STUDENT|Aisyah Rahman|pass123
A001|ADMIN|AJK Reviewer|admin123
```

`data/merit.txt` — `TYPE|id|studentId|title|date|status|extra1|extra2`
```
OFF|M001|S001|Faculty Orientation Week|2026-09-01|APPROVED|AJK|Faculty
EXT|M002|S001|Food bank drive|2026-10-12|PENDING|6|Rotaract Club
ACA|M003|S001|Dean's List Sem 1|2026-08-20|APPROVED|DeansList|Faculty
```
`TYPE` is `OFF`, `EXT`, or `ACA`. The loader uses it to construct the right subclass.

`data/subjects.txt` — `subjectId|studentId|semester|code|name|credits|components|scores`
```
SUB01|S001|2|WIA1002|Data Structure|3|Final:50;Midterm:20;Quiz:10;Tutorial:10;Attendance:10|44;15;8;9;10
```
An unscored component is stored as `-1` and excluded from the total until entered.

**Persistence.** On startup `FileManager` loads all three files into the arrays. Every add, review, or score update rewrites the affected file. A missing file is created empty; a malformed line is skipped and logged.

**Grade scale** (hardcoded in `GradeScale`; supplied by the team from the UM Undergraduate Handbook, so please re-verify against the handbook before the demo)

| Mark | Grade | Points | Interpretation |
|---|---|---|---|
| 90–100 | A+ | 4.00 | Distinction |
| 80–89.99 | A | 4.00 | Distinction |
| 75–79.99 | A- | 3.70 | Distinction |
| 70–74.99 | B+ | 3.30 | Good |
| 65–69.99 | B | 3.00 | Good |
| 60–64.99 | B- | 2.70 | Good |
| 55–59.99 | C+ | 2.30 | Pass |
| 50–54.99 | C | 2.00 | Pass |
| 45–49.99 | C- | 1.70 | Fail |
| 40–44.99 | D+ | 1.30 | Fail |
| 35–39.99 | D | 1.00 | Fail |
| 0–34.99 | F | 0.00 | Fail |

**Calculations.** Total mark = sum of scored component scores. Semester GPA = Σ(points × credits) / Σ credits for that semester. CGPA = the same over all semesters. Only fully scored subjects count.

---

## 5. GUI Screens & Backend Connection Architecture

**Architecture.** HTML/CSS/JS frontend (`/frontend`) → `fetch()` → Java `com.sun.net.httpserver.HttpServer` (`localhost:8080`) → service classes → arrays → `.txt` files. All logic lives in Java; JS only renders.

**Conventions**
- `POST` bodies are URL-encoded form data (`URLSearchParams`). Java splits on `&` and `=` into plain `String[]` arrays and decodes with `URLDecoder`.
- Responses are JSON built by hand with string escaping. Errors return `{"ok":false,"error":"..."}` with the exception's message.
- Every request carries `userId`. The server looks up the user and checks role (R4). It is not a real session, which is acceptable for a hackathon.

**Endpoints**

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/login` | Validate credentials, return id + role |
| GET | `/api/merit?userId=` | Student's entries, points by category, total |
| POST | `/api/merit/add` | Add an entry (status `PENDING`) |
| GET | `/api/merit/pending` | Admin: pending queue |
| POST | `/api/merit/review` | Admin: approve/reject with a note |
| POST | `/api/merit/delete` | Delete an entry (R8); uses the array left-shift delete |
| POST | `/api/ai/classify` | AI Auto-Classifier |
| GET | `/api/ai/advice?userId=` | AI Merit Advisor |
| GET | `/api/subjects?userId=` | Subjects, totals, grades |
| POST | `/api/subjects/add` | Add subject + components (validates R6) |
| POST | `/api/subjects/score` | Enter or update a component score |
| GET | `/api/cgpa?userId=` | Semester GPAs + CGPA |

**Screens:** (1) Login/role switcher. (2) Student dashboard with two tabs: *Koko & Holistic Merit* (entry form with "Classify with AI" button, entries table with status badges, points summary, Advisor panel) and *Academic & CGPA* (subjects table, component editor, GPA/CGPA cards). (3) Admin review queue with approve/reject.

---

## 6. AI Feature Specification

**Primary: Auto-Classifier (hybrid).**
1. Java keyword rules classify first (e.g. "volunteer", "food bank", "charity" → Community Service; "president", "AJK", "committee" → Leadership; "dean", "competition", "hackathon" → Academic). This gives an instant baseline and the offline fallback.
2. The description plus the baseline go to an LLM via Java `HttpClient`. The prompt requires **one pipe-delimited line only**, so no JSON library is needed: `category|entryType|level|confidence|reason`.
3. Java parses the line with `split("\\|")`. If the call fails or the line is malformed, throw `AIServiceException`; the handler returns the keyword-rule result with a notice.
4. The frontend pre-fills the entry form. The student can edit before submitting.

**Categories (approved):** Leadership, Community Service, Academic Excellence, Sports & Recreation, Arts & Culture.

*Sample input:* `Volunteered at a food bank run by Rotaract Club, 6 hours on Saturday`
*Sample output:* `Community Service|EXT|Faculty|0.86|Unpaid volunteering at an external charity drive`

**Secondary: Merit Advisor.** Java totals approved points per category from the arrays and sends only that summary to the LLM, asking for 3 short suggestions. On failure it returns a rule-based message built in Java (e.g. the weakest category and what would close the gap).

**Key handling.** The API key is read from an environment variable and never committed to the repo. The provider is the Gemini API, called through Java `HttpClient` with a 10-second timeout. The key is read from the `GEMINI_API_KEY` environment variable. The exact model name is a constant in `AIService`, to be confirmed against Google's current docs at implementation time.

---

## 7. Demo & Rubric Acceptance Criteria

| Rubric item | Acceptance check |
|---|---|
| Pure Java backend | All rules, file I/O, and AI calls are in Java; JS only calls endpoints and renders |
| No `java.util` collections | A repo-wide search for `ArrayList`, `HashMap`, `List<`, `Map<`, `Set<`, `Collections` returns nothing in our code |
| Inheritance/polymorphism | `MeritEntry.calculateMeritPoints()` and `User.getMenuOptions()` are overridden and called through the parent type |
| Custom exceptions | All 6 are thrown in services and caught in handlers; each shows a friendly popup |
| `.txt` persistence | Add data, stop the server, restart, and the data reloads from all three files |
| AI feature | Classifier works with the API on; with the key removed it falls back and shows the notice |
| GUI | Both roles and both tabs work in the browser |

**5–7 minute video script:** (1) Student login. (2) Classify the sample text with AI and submit. (3) Switch to Admin and approve it. (4) Back to Student: points update; show the Advisor. (5) Trigger errors: blank title, duplicate entry, wrong password, student calling the review endpoint, weightages summing to 90. (6) CGPA tab: add a subject, enter scores, show grade and CGPA. (7) Restart the server and show the data reloaded from `.txt`. (8) Code walkthrough of the hierarchy and the array-shift delete.

---

## 8. Approved Decisions

1. Point model in Section 3: approved as proposed.
2. AI categories and single pipe-delimited output approved; provider is the Gemini API with the keyword-rule fallback.
3. Dashboard merit progress-bar goal: **50 points**.
4. Seed data: students `S001` (sample merit entries + 2 subjects) and `S002` (fresher, empty), and admin/AJK `A001`.
5. `POST /api/merit/delete` added to demonstrate the plain-array left-shift deletion (report Section 3.1). Permissions are rule R8.

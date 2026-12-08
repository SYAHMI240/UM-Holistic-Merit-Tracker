# UM Holistic Merit Tracker — Agent Operating Instructions (AGENTS.md)

## 1. Core Philosophy & Context Rules
You are an engineering partner operating under **Context & Loop Engineering** discipline for Group **W ASSISTS** (Universiti Malaya FOP Hackathon — Track 2: Campus Life & Student Services):
- **Smallest Useful Context:** Focus strictly on the requested ticket (`T01`–`T08`). Never rewrite unrelated files or bloat responses.
- **Controlled Execution Loop (`Act → Observe → Verify → Decide`):** Every code output must end with the exact compile, run, and verification checks from `TICKETS.md` so we test before moving on.
- **Humans Own Decisions:** Never alter `SPEC.md` rules, schemas, or endpoints without asking first.

---

## 2. Mandatory FOP Hackathon Guardrails (Never Violate)
1. **Pure Java Backend Only:** All business logic, plain array storage, `.txt` file I/O, AI API calls, and custom exceptions must live in Java (`/src`). The HTML/CSS/JS frontend (`/frontend`) only sends `fetch()` requests and renders JSON responses.
2. **Zero-Dependency Java HTTP Bridge:** Use `com.sun.net.httpserver.HttpServer` on `localhost:8080`. Incoming `POST` bodies use URL-encoded form data (`URLSearchParams`), parsed in Java via `split("&")` / `split("=")` and `URLDecoder`. Outgoing responses are hand-built JSON strings (`{"ok":true,...}` or `{"ok":false,"error":"..."}`).
3. **ZERO `java.util.*` Imports:**
   - **Strictly Forbidden:** `ArrayList`, `LinkedList`, `HashMap`, `HashSet`, `Vector`, `List`, `Map`, `Set`, `Collections`, or any `java.util.*` import anywhere in `/src`.
   - **Required:** Plain fixed-size arrays (`User[100]`, `MeritEntry[500]`, `SubjectRecord[300]`, `AssessmentComponent[8]`) paired with integer counters (`int xxxCount`). Deletion shifts elements left (`arr[i] = arr[i + 1]`) and decrements `count--`. Use `java.io` for files, `java.time` for dates, and `java.net` for HTTP.
4. **Inheritance & Polymorphism:**
   - `abstract MeritEntry` (`calculateMeritPoints()`, `getTypeLabel()`) → `OfficialUMEvent`, `ExternalCommunityEvent`, `AcademicAchievement`.
   - `abstract User` (`getMenuOptions()`) → `Student`, `Admin`.
5. **Custom Exceptions (All 6 extend `Exception`):**
   - `InvalidEntryException`, `DuplicateEntryException`, `InvalidLoginException`, `UnauthorizedActionException`, `AIServiceException`, `InvalidWeightageException`.
   - `throw` in `/src/service`, `catch` in `HttpApiServer` to return `{"ok":false,"error":"..."}`.
6. **Text File Persistence:** Pipe-delimited (`|`) files in `/data`: `users.txt`, `merit.txt`, and `subjects.txt` (with `;` and `:` for nested components, `-1` for unscored).
7. **AI Integration:** Hybrid keyword-rule baseline + Gemini API (`generativelanguage.googleapis.com`, key read from `GEMINI_API_KEY` env var, 10s timeout) returning a single pipe-delimited line `category|entryType|level|confidence|reason`.

---

## 3. Project Folder Map
- `/src/model` — `MeritEntry`, `OfficialUMEvent`, `ExternalCommunityEvent`, `AcademicAchievement`, `User`, `Student`, `Admin`, `SubjectRecord`, `AssessmentComponent`, `GradeScale`
- `/src/exception` — All 6 custom exception classes
- `/src/service` — `UserManager`, `MeritManager`, `MeritService`, `SubjectManager`, `FileManager`, `AIService`
- `/src/ui` — `HttpApiServer.java`
- `/src/Main.java` — Entry point (`localhost:8080`)
- `/frontend` — `index.html`, `style.css`, `app.js`
- `/data` — `users.txt`, `merit.txt`, `subjects.txt`
- `/docs` — `AGENTS.md`, `SPEC.md`, `TICKETS.md`

---

## 4. Execution Commands (Trigger in Fresh Chats)

### `/implement [Ticket ID]`
1. **Scope Check:** Confirm only the files listed for `[Ticket ID]` in `TICKETS.md` will be created/edited.
2. **Act:** Write complete, runnable, well-commented code with zero `java.util` imports.
3. **Verify:** Output the exact `javac` / `java` / `curl` commands and the zero-collections `grep`/`Select-String` check from `TICKETS.md`.
4. **Gate:** Stop and wait for confirmation that all verification checks passed.

### `/code-review`
Audit the finished repo against `SPEC.md` and the FOP grading rubric:
1. Verify zero `java.util` imports across `/src`.
2. Verify all 6 custom exceptions are thrown, caught, and surfaced in GUI popups.
3. Verify `.txt` save/reload persistence and left-shift array deletion.
4. Output `PASS` or `FAIL (Repair Required)` with exact fixes.
# TICKETS.md — UM Holistic Merit Tracker (Group W ASSISTS)

Source of truth: `docs/SPEC.md` (approved). Each ticket fits one fresh chat session. Run `/implement T0X` for one ticket at a time.

## Dependency map

```
Merit chain:   T01 → T02 → T03 ──┐
                 └──→ T04 ───────┴→ T05 → T06 ──┐
CGPA chain:    T01 + T02 → T07 ───────────────────┴→ T08
```

**Suggested split for 4 members:** A = T01 + T02, B = T03 + T04, C = T05 + T06, D = T07 + T08. Once T01 is merged, B and D can start in parallel.

## Commands used in every ticket

Compile and run (Linux/macOS):
```
javac -d out $(find src -name "*.java") && java -cp out Main
```
Windows PowerShell:
```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName; java -cp out Main
```
**Zero-collections scan** (must print nothing):
```
grep -rnE "java\.util|ArrayList|LinkedList|HashMap|HashSet|Vector|List<|Map<|Set<|Collections" src
```
This is deliberately stricter than the rubric: we import nothing from `java.util` at all (file I/O uses `java.io`, dates use `java.time`, HTTP uses `java.net`). Windows: `Select-String -Path src\*\*.java -Pattern "java\.util|ArrayList|HashMap|List<|Map<|Set<"`.

---

## T01 — Model hierarchy + custom exceptions
**Blocked by:** none
**Files:** `src/model/MeritEntry.java`, `OfficialUMEvent.java`, `ExternalCommunityEvent.java`, `AcademicAchievement.java`, `User.java`, `Student.java`, `Admin.java`, `AssessmentComponent.java`; `src/exception/InvalidEntryException.java`, `DuplicateEntryException.java`, `InvalidLoginException.java`, `UnauthorizedActionException.java`, `AIServiceException.java`, `InvalidWeightageException.java`
**Scope:** abstract `MeritEntry` with `calculateMeritPoints()` (point model, SPEC §3) and `getTypeLabel()`; abstract `User` with `getMenuOptions()`; each subclass overrides. All 6 exceptions extend `Exception` with a clear message.
**Verification check:**
1. Temporary `src/TestT01.java`: build one entry of each subclass, store them in a `MeritEntry[]`, loop and print `calculateMeritPoints()`.
2. Expected: `OfficialUMEvent(AJK, University)` = 8, `ExternalCommunityEvent(6 h)` = 3, `ExternalCommunityEvent(30 h)` = 10 (cap), `AcademicAchievement(DeansList)` = 8, `AcademicAchievement(Competition, National)` = 12.
3. Print `getMenuOptions()` for a `Student` and an `Admin` held as `User`; they must differ.
4. Run the zero-collections scan.

## T02 — Array managers + `.txt` file I/O + seed data
**Blocked by:** T01
**Files:** `src/service/FileManager.java`, `UserManager.java`, `MeritManager.java`, `data/users.txt`, `data/merit.txt`
**Scope:** fixed arrays (`User[100]`, `MeritEntry[500]`) with counters; `add`, `findById`, and `delete` using left-shift then `count--`; save and load per SPEC §4 (`TYPE` tag builds the right subclass; missing file is created; malformed line is skipped). Seed `S001` (3 merit entries across all 3 types), `S002` (none), `A001`.
**Verification check:**
1. `TestT02`: load, print counts (expect 3 users, 3 merits), add one entry, then stop.
2. Open `data/merit.txt`: the new line appears in `TYPE|id|studentId|title|date|status|extra1|extra2` format.
3. Run again: the count is 4 (reload works).
4. Delete the middle entry: the printed order shows the later items shifted left and the count decremented; the file matches.
5. Corrupt one line by hand: it is skipped and the rest still load.

## T03 — Core business rules & validation
**Blocked by:** T02
**Files:** `src/service/MeritService.java` (edit `MeritManager` if needed)
**Scope:** R1, R2, R4, R7, R8 from SPEC §2: validation on add; duplicate check (student + title + date); `review(adminId, entryId, decision, note)` with role check; `delete` with the R8 permissions; points total per category (approved only); progress toward the 50-point goal; each rule `throw`s its custom exception.
**Verification check:** `TestT03` triggers each on purpose and prints the caught message:
- blank title → `InvalidEntryException`
- future date → `InvalidEntryException`
- hours = 0 → `InvalidEntryException`
- same entry twice → `DuplicateEntryException`
- `S001` calls review → `UnauthorizedActionException`
- `A001` reviews an already `APPROVED` entry → `InvalidEntryException`
- `S001` deletes an `APPROVED` entry → `UnauthorizedActionException`
- unknown id on delete → `InvalidEntryException`

Then approve a `PENDING` entry as `A001` and confirm the total points rise by the expected amount and `merit.txt` updates.

## T04 — AI service (Classifier + Advisor, Gemini + fallback)
**Blocked by:** T01
**Files:** `src/service/AIService.java`
**Scope:**
- `classify(text)`: keyword rules first, then a Gemini call through `HttpClient` (10 s timeout, key from `GEMINI_API_KEY`). The prompt demands one line `category|entryType|level|confidence|reason`, parsed with `split("\\|")`. Failure or a malformed line throws `AIServiceException`, and the caller falls back to the keyword result.
- `advise(summary)`: Java builds a per-category points summary, sends it to Gemini, and falls back to a rule-based message.
- The key is never hard-coded or committed. Add `.gitignore` entries for any local config file.

**Verification check:**
1. With the key set, run `classify("Volunteered at a food bank run by Rotaract Club, 6 hours on Saturday")`. Expect `Community Service|EXT|...` with a confidence value and a reason.
2. Unset the key and rerun: `AIServiceException` is caught, the keyword result is returned, and the notice text prints.
3. Feed a deliberately malformed model reply to the parser: same fallback.
4. Advisor: run for `S001` with and without the key; both return 3 suggestions.

## T05 — Java HTTP bridge (auth, merit, AI endpoints)
**Blocked by:** T03, T04
**Files:** `src/ui/HttpApiServer.java`, `src/Main.java`
**Scope:** `com.sun.net.httpserver.HttpServer` on `localhost:8080`; serve `/frontend` static files; form-body parser (`split("&")` / `split("=")` into `String[]`, `URLDecoder`); hand-built JSON with escaping; endpoints `/api/login`, `/api/merit`, `/api/merit/add`, `/api/merit/pending`, `/api/merit/review`, `/api/merit/delete`, `/api/ai/classify`, `/api/ai/advice`. Every exception becomes `{"ok":false,"error":"..."}`. The role is re-checked on every request. Do not declare `Map`, `List`, or any collection variable.
**Verification check:** with the server running:
```
curl -X POST localhost:8080/api/login -d "userId=S001&password=pass123"
curl -X POST localhost:8080/api/login -d "userId=S001&password=wrong"
curl "localhost:8080/api/merit?userId=S001"
curl -X POST localhost:8080/api/merit/review -d "userId=S001&entryId=M002&decision=APPROVED"
curl -X POST localhost:8080/api/merit/review -d "userId=A001&entryId=M002&decision=APPROVED&note=ok"
curl -X POST localhost:8080/api/ai/classify -d "userId=S001&text=Volunteered at a food bank, 6 hours"
```
Expected: success JSON for the valid calls; `InvalidLoginException` text for the wrong password; `UnauthorizedActionException` text for the student review; a classifier result with a category. Then the scan.

## T06 — Frontend: login, Merit tab, Admin queue, error popups
**Blocked by:** T05
**Files:** `frontend/index.html`, `style.css`, `app.js`
**Scope:** login/role switcher; Student dashboard with the **Koko & Holistic Merit** tab (entry form with "Classify with AI" pre-fill, entries table with status badges, delete button on own `PENDING` entries, points by category, progress bar to **50**, Advisor panel); **Admin review queue** with approve/reject and note; a shared popup that displays any `error` JSON as a friendly message. The CGPA tab is a placeholder until T08.
**Verification check:** in the browser at `http://localhost:8080`:
1. Log in as `S001`, classify the sample text, submit, and see a `PENDING` row.
2. Switch to `A001`, approve it, and return to `S001`: points and progress bar updated.
3. Trigger popups on purpose: wrong password, blank title, duplicate, delete an approved entry.
4. Stop and restart the server: all data is still there.

## T07 — CGPA backend: subjects, grading, GPA/CGPA
**Blocked by:** T01, T02
**Files:** `src/model/SubjectRecord.java`, `src/model/GradeScale.java`, `src/service/SubjectManager.java`, `data/subjects.txt`
**Scope:** `SubjectRecord` with `AssessmentComponent[8]` and a counter; `GradeScale` with the SPEC §4 table (mark → grade, points, interpretation); R6 validation (weights sum to 100; score between 0 and the component weight → `InvalidWeightageException`); total mark, grade, semester GPA, and CGPA (credit-weighted, scored subjects only); load/save of `subjects.txt` with `;` and `:` nesting and `-1` for unscored. Seed two subjects for `S001`.
**Verification check:** `TestT07`:
- Grade boundaries: 89.99 → A, 90 → A+, 44.99 → D+, 34.99 → F, 75 → A-.
- Hand-check a semester GPA: for example 3 cr × 4.00 and 4 cr × 3.00 gives (12 + 12) / 7 = 3.43.
- Weights summing to 90 → `InvalidWeightageException`; a score of 25 on a 20-weight component → `InvalidWeightageException`.
- Add a subject, restart, and confirm it reloads from `subjects.txt`.
- Run the scan.

## T08 — CGPA endpoints + Academic tab + final integration
**Blocked by:** T07, T06
**Files:** edit `HttpApiServer.java`, `frontend/index.html`, `app.js`, `style.css`
**Scope:** endpoints `/api/subjects`, `/api/subjects/add`, `/api/subjects/score`, `/api/cgpa`; the **Academic Grade & CGPA** tab (subjects table, component editor with a live "weights = X/100" indicator, score entry, Semester GPA cards, CGPA); error popups for `InvalidWeightageException`; final rubric pass.
**Verification check:**
1. As `S001`: add a subject with weights summing to 100, enter scores, and see the total, grade, and GPA/CGPA update.
2. Enter weights that sum to 90 and a score above its weight: a popup appears each time.
3. `S002` (fresher) shows empty states, not crashes.
4. Full demo run-through following SPEC §7: normal flow, all 6 exceptions triggered, server restart with data reloaded, delete demo of the array shift.
5. Zero-collections scan is clean, then `/code-review` for the PASS/FAIL verdict.

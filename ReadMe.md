# Code Enhancer — Project README

> **For AI agents reading this file:** This document is your single source of truth for the Code Enhancer project. Read it fully before writing, editing, or suggesting any code. Every architectural decision, naming convention, phase boundary, and file location is defined here. Do not deviate from the structure described unless explicitly instructed by the user.

---

## What We Are Building

**Code Enhancer** is a Chrome browser extension that helps developers — especially competitive programmers on LeetCode — understand the time and space complexity of their code, and see an optimized version of it.

The user writes code on LeetCode, clicks the extension button, and a side panel appears showing:
- The **current time complexity** (e.g. O(n²))
- The **current space complexity** (e.g. O(1))
- An **optimized version** of their code
- A plain-English **explanation** of why the complexity is what it is

The product has two parts:
1. A **Java backend** (Spring Boot REST API) — where all analysis logic lives
2. A **Chrome extension** (HTML/CSS/JavaScript) — the UI layer that talks to the backend

---

## Scope (What Is and Is NOT in scope)

### In scope
- Analyzing **Java** and **Python** code only
- Supporting **LeetCode** only (one site to start)
- Detecting time and space complexity via static analysis (no AI cost for common patterns)
- Falling back to an LLM API when static analysis cannot determine complexity
- Returning an optimized code suggestion alongside the complexity result
- Publishing the Chrome extension to the Chrome Web Store
- Deploying the backend to Railway (cloud hosting)

### Out of scope (do not add these)
- Support for C++, JavaScript, Go, or any other language — not in Phase 1 or 2
- Support for GitHub, HackerRank, Replit, or any other site — LeetCode only
- User accounts, authentication, or login
- A database or persistent storage (Phase 1–3 use in-memory caching only)
- A frontend website or dashboard — the extension IS the UI
- Real-time or streaming responses

---

## Architecture Overview

```
[ LeetCode page in Chrome ]
        |
        | User clicks extension button
        v
[ Chrome Extension — content script ]
        |
        | Extracts code + language from Monaco editor
        | Sends POST request to backend
        v
[ Java Spring Boot Backend — REST API ]
        |
        |-- Static analysis (JavaParser / regex)
        |       |-- Pattern detected? → return result immediately
        |       |-- Pattern unknown?  → fall through to AI layer
        |
        |-- AI layer (Anthropic/OpenAI API) — only called when needed
        |       |-- Returns structured JSON (not conversational text)
        |
        |-- In-memory cache (HashMap, keyed by MD5 hash of code)
                |-- Cache hit?  → return cached result (no API call)
                |-- Cache miss? → run analysis, store result, return
        |
        v
[ AnalyzeResponse JSON ]
        |
        v
[ Chrome Extension — side panel UI ]
        Displays: complexity badge, optimized code, explanation
```

---

## Technology Stack

| Layer | Technology | Why |
|---|---|---|
| Backend language | Java 17 | Main language of the project |
| Backend framework | Spring Boot 3.2 | Industry standard, easy REST APIs |
| Build tool | Maven | Dependency management |
| Java code parsing | JavaParser 3.x | AST-based analysis of Java code |
| Python code parsing | Regex + keyword detection | Simpler to start; ANTLR upgrade later |
| AI fallback | Anthropic API (Claude) | Structured JSON output, reliable |
| Caching | Java HashMap (in-memory) | Simple for Phase 1–3; Redis later |
| Extension runtime | Chrome MV3 (Manifest v3) | Current Chrome extension standard |
| Extension UI | HTML + CSS + JavaScript | No frameworks — keep it simple |
| Deployment | Railway | Auto-detects Spring Boot from pom.xml |
| Chrome publishing | Chrome Web Store | $5 one-time developer fee |

---

## Project File Structure

```
code-enhancer/                          ← root of the Java backend project
│
├── pom.xml                             ← Maven dependencies and build config
│
├── src/
│   ├── main/
│   │   ├── java/com/example/codeenhancer/
│   │   │   ├── CodeEnhancerApplication.java    ← entry point, run this
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   └── AnalyzeController.java      ← REST endpoints
│   │   │   │
│   │   │   ├── model/
│   │   │   │   ├── AnalyzeRequest.java         ← incoming JSON shape
│   │   │   │   └── AnalyzeResponse.java        ← outgoing JSON shape
│   │   │   │
│   │   │   ├── service/
│   │   │   │   └── AnalysisService.java        ← all business logic lives here
│   │   │   │
│   │   │   └── config/
│   │   │       └── CorsConfig.java             ← allows browser to call the API
│   │   │
│   │   └── resources/
│   │       └── application.properties          ← server config (port 8080)
│   │
│   └── test/
│       └── java/com/example/codeenhancer/
│           └── controller/
│               └── AnalyzeControllerTest.java  ← MockMvc tests
│
└── README.md                                   ← this file
```

> **Agent rule:** Never create files outside this structure without being explicitly asked. Never rename packages or move files. The package name is always `com.example.codeenhancer`.

---

## API Contract

This is the single endpoint the Chrome extension calls. Do not change the shape of these models without updating both the backend and the extension.

### POST `/api/analyze`

**Request body:**
```json
{
  "code": "for (int i = 0; i < n; i++) { for (int j = 0; j < n; j++) {} }",
  "language": "java"
}
```

| Field | Type | Validation | Allowed values |
|---|---|---|---|
| `code` | String | Required, not blank | Any code string |
| `language` | String | Required, not blank | `"java"` or `"python"` |

**Response body:**
```json
{
  "timeComplexity":  "O(n²)",
  "spaceComplexity": "O(1)",
  "optimizedCode":   "// the improved version of the submitted code",
  "explanation":     "Your code contains two nested loops, each running n times..."
}
```

| Field | Type | Description |
|---|---|---|
| `timeComplexity` | String | Big-O notation for time (e.g. `"O(n)"`, `"O(n²)"`, `"O(log n)"`) |
| `spaceComplexity` | String | Big-O notation for space |
| `optimizedCode` | String | Rewritten code with improved complexity, in the same language |
| `explanation` | String | Plain-English reason for the current complexity and what changed |

### GET `/api/health`

Returns `200 OK` with body `"Code Enhancer API is running!"`. Used to verify the server is up.

---

## Build Phases — What Has Been Done and What Comes Next

### ✅ Phase 1 — Backend skeleton (COMPLETE)
**Goal:** Prove the full request → controller → service → response pipeline works before adding any logic.

What was built:
- Spring Boot 4.1.0 project with Maven (`pom.xml`) — `spring-boot-starter-webmvc` + `spring-boot-starter-validation`, no JPA/database dependency
- `AnalyzeRequest` and `AnalyzeResponse` Java records (`model/`), with `@NotBlank` validation on request fields
- `AnalyzeController` with `POST /api/analyze` and `GET /api/health`
- `AnalysisService` returning a **hardcoded stub response** (no real analysis yet)
- `CorsConfig` (`WebMvcConfigurer`) to allow browser/extension requests to `/api/**`
- `AnalyzeControllerTest` with 5 MockMvc tests (`@WebMvcTest` + `@MockitoBean` for `AnalysisService`)

Note: this project uses Spring Boot 4.1.0, where the web starter is named `spring-boot-starter-webmvc` (not `spring-boot-starter-web`) and `@WebMvcTest` lives in `org.springframework.boot.webmvc.test.autoconfigure`. Building requires JDK 17+ on `JAVA_HOME`/`PATH` — this machine's default `java` resolves to JDK 8, so point Maven at a JDK 17+ install explicitly when running `mvnw`.

How to verify Phase 1 is working:
1. Run `CodeEnhancerApplication.java`
2. `GET http://localhost:8080/api/health` → returns `"Code Enhancer API is running!"`
3. `POST http://localhost:8080/api/analyze` with valid JSON → returns a response with all 4 fields
4. `POST` with missing `code` field → returns `400 Bad Request`

---

### ✅ Phase 2 — Static analysis engine (COMPLETE)
**Goal:** Replace the hardcoded stub in `AnalysisService.analyze()` with real pattern detection. No AI calls yet — static analysis only.

What was built:
- Added `javaparser-core` (3.26.2) dependency to `pom.xml`
- `JavaAnalyzer` (`service/`) — parses the submitted code with `StaticJavaParser` (falling back to wrapping bare snippets in a dummy method if they don't parse as a full compilation unit) and walks the AST to detect all 5 patterns below
- `PythonAnalyzer` (`service/`) — regex + indentation-tracking, since there's no AST available for Python without an extra parser dependency
- `ComplexityResult` (`service/`) — small internal record (`timeComplexity`, `spaceComplexity`, `explanation`) shared by both analyzers and consumed by `AnalysisService`
- `AnalysisService` now routes to `JavaAnalyzer` or `PythonAnalyzer` based on `request.language()` and maps the result into `AnalyzeResponse`
- `optimizedCode` is still a passthrough of the submitted code — actual rewritten/optimized code generation is deferred to the AI layer (Phase 3), since static analysis only detects complexity
- Pattern detection is priority-ordered: BFS/DFS → binary search → sorting → nested/single loops → unknown, so e.g. a BFS loop with a division-by-2 elsewhere isn't misclassified as binary search
- Unit tests: `JavaAnalyzerTest` (7 tests) and `PythonAnalyzerTest` (6 tests), covering all 5 patterns plus the unknown fallback for each analyzer

| Pattern | Time complexity | Space complexity | Detection signal |
|---|---|---|---|
| Single loop | O(n) | O(1) | One `for`/`while` loop |
| Nested loops | O(n²) | O(1) | Two loops, one inside the other |
| Binary search | O(log n) | O(1) | Loop that halves a range each iteration (division by 2) |
| Sorting call | O(n log n) | O(n) | `Arrays.sort()`, `.sort()`, `sorted()` |
| BFS / DFS | O(V+E) | O(n) | Queue/stack + a `visited` tracking variable |
| Unrecognized | O(unknown) | O(unknown) | No pattern matched — never guessed |

How to verify Phase 2 is working:
1. Run the app and `POST /api/analyze` with a nested-loop Java snippet → `"O(n²)"` / `"O(1)"`
2. `POST` a binary-search Java snippet (`mid = (low + high) / 2`) → `"O(log n)"`
3. `POST` a Python snippet using `.sort()` or `sorted()` → `"O(n log n)"`
4. `POST` code with no recognizable pattern → `"O(unknown)"` for both fields
5. `mvn test` → all `JavaAnalyzerTest`/`PythonAnalyzerTest` cases pass

Agent instructions for Phase 2 (retained for reference):
- Do NOT touch `AnalyzeController`, `AnalyzeRequest`, `AnalyzeResponse`, or `CorsConfig`
- Only modify `AnalysisService.java` and add new files in `service/`
- All new analyzer classes go in `com.example.codeenhancer.service`
- Return `"O(unknown)"` if no pattern is recognized — do not guess

---

### 🔲 Phase 3 — AI fallback layer
**Goal:** Use the Anthropic API for the two things static analysis structurally cannot do: (1) determining complexity when static analysis can't, and (2) generating an actual optimized code rewrite, which is a generative task no AST/regex analyzer can perform.

**Design decision (why AI is not "all or nothing"):** We deliberately do NOT let the AI decide complexity on every request. Big-O has a deterministic right answer, and static analysis (`JavaAnalyzer`/`PythonAnalyzer`) already gets it right for free, instantly, with no hallucination risk for the 5 known patterns. LLMs are unreliable at precise complexity reasoning (amortized costs, hidden complexity inside library calls, etc.), so they should only be trusted with complexity when static analysis has no answer. Optimized code, however, is inherently generative — today `AnalysisService` just passes through the original code as `optimizedCode` (see Phase 2 notes) even when complexity is known, which means no real optimization ever happens. That's the gap Phase 3 closes.

What to build:
- Add HTTP client dependency (`spring-boot-starter-webflux` or OkHttp) to `pom.xml`
- Create `AiAnalysisService` in `service/` that calls the Anthropic API
- **Always** call `AiAnalysisService` to generate `optimizedCode` + `explanation` — even when static analysis already knows the complexity. Pass the static analysis result (or "unknown") into the prompt as context so the AI doesn't have to re-derive complexity it's already been given.
- Only ask the AI to *determine* `timeComplexity`/`spaceComplexity` itself when static analysis returned `"O(unknown)"` for that field — otherwise trust the static analyzer's value and use the AI's response only for the code/explanation fields
- The prompt must instruct the model to return **only valid JSON** matching `AnalyzeResponse` fields — no preamble, no markdown fences
- Parse the JSON response back into an `AnalyzeResponse` object
- Store the API key in an environment variable named `ANTHROPIC_API_KEY` — never hardcode it
- Add an in-memory cache (`HashMap<String, AnalyzeResponse>`) keyed by MD5 hash of the submitted code, so repeated submissions of the same code skip the AI call entirely

Agent instructions for Phase 3:
- Do NOT let the AI override a complexity value that static analysis already determined — static analysis is authoritative for known patterns
- DO call the AI on every request that isn't a cache hit, since `optimizedCode` generation always needs it
- Do NOT store the API key in any file — environment variable only
- Cache the final merged `AnalyzeResponse` (static complexity + AI-generated code/explanation), keyed by code hash

---

### 🔲 Phase 4 — Chrome extension (UI)
**Goal:** Build the browser-side extension that detects code on LeetCode and displays results.

Files to create (separate folder from the Java project):
```
chrome-extension/
├── manifest.json          ← MV3 manifest, declares permissions
├── background.js          ← service worker, handles HTTP calls to backend
├── content.js             ← injected into LeetCode, reads Monaco editor
├── sidepanel.html         ← UI shown to the user
├── sidepanel.js           ← logic for the side panel
├── sidepanel.css          ← styles
└── icons/                 ← 16x16, 48x48, 128x128 PNG icons
```

Key implementation details:
- Extract code from LeetCode's Monaco editor: `monaco.editor.getModels()[0].getValue()`
- Detect language from LeetCode's language selector dropdown (reads the DOM element)
- Use Chrome's Side Panel API (`chrome.sidePanel`) — not a popup
- Trigger analysis on button click only — never auto-analyze on keystrokes
- Show a loading spinner while the backend call is in progress
- Syntax highlight the optimized code using `highlight.js` (load from CDN)
- Backend URL in Phase 4 is `http://localhost:8080` — changed to production URL in Phase 5

---

### 🔲 Phase 5 — Deploy and publish
**Goal:** Make the product publicly available.

Steps:
1. Push Java backend to GitHub
2. Connect GitHub repo to Railway — it auto-detects Spring Boot
3. Set `ANTHROPIC_API_KEY` as an environment variable in Railway dashboard
4. Note the deployed URL (e.g. `https://code-enhancer.up.railway.app`)
5. Update the backend URL in `background.js` to the Railway URL
6. Zip the `chrome-extension/` folder
7. Go to [Chrome Web Store Developer Dashboard](https://chrome.google.com/webstore/devconsole), pay $5 one-time fee
8. Upload zip, write description, add screenshots, submit for review (1–3 business days)

---

## Coding Conventions

These rules apply to every file in this project. Do not deviate from them.

**Java:**
- Java 17+ features are allowed: records, text blocks, `var`, sealed classes
- Use constructor injection for Spring beans — never `@Autowired` on a field
- Use Java records for `AnalyzeRequest` and `AnalyzeResponse` — do not convert them to classes
- All service classes are annotated with `@Service`
- All controller classes are annotated with `@RestController`
- Error handling: use Spring's `@ControllerAdvice` if a global exception handler is needed
- Logging: use `org.slf4j.Logger` — never `System.out.println` in production code
- No business logic in controllers — controllers only call services and return responses

**Naming:**
- Package: always `com.example.codeenhancer`
- Analyzer classes: `JavaAnalyzer`, `PythonAnalyzer`
- AI service class: `AiAnalysisService`
- Cache component (if extracted): `AnalysisCache`

**Tests:**
- Every new service class gets a corresponding unit test in `src/test/`
- Controller tests use `MockMvc` (already set up in `AnalyzeControllerTest`)
- Test method names follow the pattern: `methodName_condition_expectedResult`

**Chrome extension (JavaScript):**
- No frameworks (no React, Vue, etc.) — plain HTML/CSS/JS only
- No inline JavaScript in HTML files — all logic in `.js` files
- Use `async/await` for all async operations — no raw Promise chains

---

## Environment Variables

| Variable | Used in | Description |
|---|---|---|
| `ANTHROPIC_API_KEY` | Phase 3 — `AiAnalysisService` | API key for the Anthropic Claude API |

Never hardcode API keys. Never commit them to Git. Add `.env` to `.gitignore`.

---

## How to Run Locally (Phase 1)

**Prerequisites:**
- Java 17 or higher installed
- Maven installed (or use IntelliJ which bundles it)

**Steps:**
```bash
# From the project root
mvn spring-boot:run

# Or in IntelliJ: right-click CodeEnhancerApplication.java → Run
```

**Verify it works:**
```
GET  http://localhost:8080/api/health     → "Code Enhancer API is running!"
POST http://localhost:8080/api/analyze    → JSON with all 4 fields
```

**Run tests:**
```bash
mvn test
```

---

## Glossary

| Term | Meaning in this project |
|---|---|
| Static analysis | Detecting complexity by reading code structure (AST / regex), without running it or calling an AI |
| AST | Abstract Syntax Tree — a tree representation of source code structure, produced by JavaParser |
| AI fallback | Calling the Anthropic API only when static analysis cannot determine complexity |
| Content script | JavaScript file injected by the extension into the LeetCode page |
| MV3 | Manifest Version 3 — the current Chrome extension standard (replaces MV2) |
| Monaco editor | The code editor used by LeetCode (same engine as VS Code) |
| Side panel | Chrome's built-in slide-out panel, triggered by the extension toolbar button |

---


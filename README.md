# Harbour Park

A single-day Java console simulation for PROG2004 Assessment 2. A ride dispatches a batch when visitors are waiting. A staffed show can perform to an empty house. Both record each admission so the park can report occupied seats and distinct visitors separately.

## Run from the project directory

Use a JDK, with both `javac` and `java` on the path. The project uses only the Java standard library. In PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem src -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $sources
java -cp out AssignmentTwo
```

On macOS or Linux:

```sh
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -cp out AssignmentTwo
```

In Eclipse, import the unzipped folder via **File → Import → Existing Projects into Workspace**, then run `src/AssignmentTwo.java` as a Java application. The supplied project metadata uses the workspace JDK. Compilation was also checked against the Java 8 API.

## Follow the simulation

Each part builds its own example. A failed check stops the program with the observation that failed. A successful run ends with `All eight demonstrations passed.`

| Part | Code to inspect | Observation in the console |
| --- | --- | --- |
| 1. People | `Person`, `Staff`, `Visitor` | Age order is 17, 26, 31. Matching badge IDs identify one guest even when the Java objects differ. |
| 2. Inspections | `Inspectable`, `Staff.performInspection` | Staff can close a ride or a toilet, record the outcome and reopen it. |
| 3. Waiting line | `Attraction.joinQueue`, `serveNext` | Removing the head leaves the remaining visitors in arrival order. |
| 4. History | `Attraction.printHistoryByAge`, `Visitor.BY_NAME_AND_PASS` | A repeat visit occupies another seat. Sorting a copy leaves the admission order intact. |
| 5. Cycles | `Attraction.runCycle`, `Ride.refusalReason`, `Show.refusalReason` | Two seats and three waiting visitors produce batches of two and one. A staffed show can run empty. |
| 6. Registry | `Park.register`, `distinctVisitors` | Two seats on the ride and two at the show represent two distinct visitors. |
| 7. Restart | `ParkBackup.save`, `load` | A freshly loaded park retains queue positions, admissions, operators, cycles and the ride's inspection state. |
| 8. Concurrency | `Park.runConcurrently`, `ParkTally.add` | Worker messages may interleave. After both tasks finish the total is seven seats across four visitors. |

The backup demo uses a new temporary directory on each run. It tests a clean restore, a malformed row among valid rows, a missing file, and service after reopening a restored ride. It removes its temporary files when finished.

## Presentation

[Bilingual script and recording workflow](docs/Presentation-guide.docx). The screen cues refer to the source files above. The video and time-tracking evidence are supplied separately by the student.

## Development note

OpenAI Codex assisted with implementation, demonstrations, verification and the presentation draft. Git history records the development session. WakaTime activity and the student's recorded explanation are separate evidence.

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

The entry point groups the demonstration into eight parts. Read the console from the queue before a cycle through the admissions, remaining queue and final count.

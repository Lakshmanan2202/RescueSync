# Incident Response System (Java)

Needs JDK 11 or newer. Each phase folder is complete and runs on its own.

## Phases 1 to 5
    cd phase1
    javac *.java
    java Main

## Phase 6 (database: SQLite)
Put these two jar files inside phase6:
- sqlite-jdbc (github.com/xerial/sqlite-jdbc, Releases page)
- slf4j-api 1.7.x (search "slf4j-api jar" on Maven Central)

Windows:
    javac *.java
    java -cp ".;*" Main

Linux / Mac:
    javac *.java
    java -cp ".:*" Main

A warning about "StaticLoggerBinder" is harmless.
The database file is incidents.db. Delete it to start fresh.

## What each phase adds
| Phase | Adds | Main files |
|---|---|---|
| 1 | Store and display incidents | Incident, IncidentStore |
| 2 | Registration and exception handling | IncidentService, InvalidIncidentException |
| 3 | Tracking and team availability | ResponseTeam, TeamManager |
| 4 | FireRescue and Police threads | ResponderThread |
| 5 | Team allocation (member 2) and simultaneous test | AllocationService |
| 6 | Storage and retrieval (member 2) and database test | IncidentRepository |

Phases 1 to 3 are menu programs (2, 3) or a fixed demo (1).
Phases 4 to 6 are automatic demos, so the thread behaviour is visible.
The order of thread output changes from run to run. That is expected.

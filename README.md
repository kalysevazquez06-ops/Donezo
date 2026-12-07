# Donezo

**Student:** [YOUR NAME HERE]
**Course:** Java Programming, Final Project

## Project Description

Donezo is a simple desktop to-do list app written in Java. You can add tasks, see all of them in a table,
edit them, mark them as done, and delete them. Everything is saved in a local SQLite database file
(`donezo.db`), so your tasks are still there the next time you open the app.

## Features

- **Create:** add a new task with a title and a status (To Do, In Progress, Done)
- **Read:** view every saved task in a table (ID, task, status, created date)
- **Update:** click a task, change its title or status, and save it, or use **Mark as Done** for one click
- **Delete:** remove a task (with an "are you sure?" confirmation)
- **Validation:** empty task names (including only spaces) are rejected with a message
- **Error handling:** if the database has a problem, the app shows an error message instead of crashing
- **Automatic saving:** tasks are stored in SQLite and survive closing the app
- Finished tasks are shown in grey so they are easy to tell apart

## Technologies Used

- Java (JDK 11 or newer)
- Java Swing (the window and buttons)
- SQLite database
- JDBC with the `sqlite-jdbc` driver (how Java talks to SQLite)

## Project Structure

```
Donezo/
├── src/
│   ├── DonezoApp.java       <- the window, buttons, and the program's starting point (main)
│   ├── TaskDatabase.java    <- all database code (create, read, update, delete)
│   └── Task.java            <- one task (id, title, status, created date)
├── lib/
│   └── sqlite-jdbc-3.36.0.3.jar   <- the SQLite driver (you download this, see below)
├── run.bat                  <- compile + run on Windows
├── run.sh                   <- compile + run on Mac/Linux
├── .gitignore
└── README.md
```

## How to Compile and Run

### 1. Requirements

You need the **JDK** (not just the JRE) installed. Check by opening a terminal and typing:

```
javac -version
```

If you see a version number, you are good.

### 2. Get the SQLite driver

Java needs a small `.jar` file to talk to SQLite. Download this file:

https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar

and put it in the `lib` folder (create the folder if it is missing). The final path must be
`lib/sqlite-jdbc-3.36.0.3.jar`.

### 3. Run it

**Easiest way:**

- Windows: double-click `run.bat`
- Mac/Linux: open a terminal in the Donezo folder and run `chmod +x run.sh` once, then `./run.sh`

**Or type the commands yourself** from inside the Donezo folder:

Windows:
```
mkdir out
javac -d out src\*.java
java -cp "out;lib\sqlite-jdbc-3.36.0.3.jar" DonezoApp
```

Mac/Linux:
```
mkdir -p out
javac -d out src/*.java
java -cp "out:lib/sqlite-jdbc-3.36.0.3.jar" DonezoApp
```

The first run creates `donezo.db` in the folder you ran the command from. Always run from the Donezo
folder so the app finds the same database each time.

### Troubleshooting

| Problem | Fix |
|---|---|
| `javac` is not recognized | Install the JDK and restart your terminal |
| "No suitable driver" error window | The `.jar` is missing from `lib/` or its name does not match the command |
| Error mentions a missing native library on an Apple Silicon Mac | Use a newer `sqlite-jdbc` version plus `slf4j-api` on the classpath |

## How the Code Works (short version)

1. `DonezoApp.main()` opens the window.
2. The window's constructor asks `TaskDatabase` to create the `tasks` table if it does not exist.
3. `loadTasks()` reads every row from the database and puts it in the table on screen.
4. Each button calls one method (`addTask`, `updateSelectedTask`, `markSelectedDone`, `deleteSelectedTask`).
   Each of those checks the input, calls `TaskDatabase`, then reloads the table.
5. Any `SQLException` is caught and shown in a message window, so the app does not crash.

## Author

[YOUR NAME HERE]

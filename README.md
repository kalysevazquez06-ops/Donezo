Donezo
Kalyse Vazquez
Course: Java Programming, Final Project

Donezo is a simple desktop to-do list app written in Java. You can add tasks, see all of them in a table, edit them, mark them as done, and delete them. Everything is saved in a local SQLite database file ("donezo.db"), so your tasks are still there the next time you open the app.

Create: add a new task with a title and a status (To Do, In Progress, Done)
Read: view every saved task in a table (ID, task, status, created date)
Update: click a task, change its title or status, and save it, or use Mark as Done for one click
Delete: remove a task (with an "are you sure?" confirmation)
Validation: empty task names (including only spaces) are rejected with a message
Error handling: if the database has a problem, the app shows an error message instead of crashing
Automatic saving: tasks are stored in SQLite and survive closing the app
Finished tasks are shown in grey so they are easy to tell apart

Technologies Used
Java (JDK 11 or newer)
Java Swing (the window and buttons)
SQLite database
JDBC with the "sqlite-jdbc" driver 
Project Structure

Donezo/
      src/
          DonezoApp.java       <= the window, buttons, and the program's starting point (main)
          TaskDatabase.java    <= all database code (create, read, update, delete)
          Task.java            <= one task (id, title, status, created date)
      lib/
          sqlite-jdbc-3.36.0.3.jar   <= the SQLite driver 
  run.bat                  <= compile + run on Windows
  run.sh                   <= compile + run on Mac/Linux
  .gitignore
  README.md

How to Compile and Run
1. Requirements
You need the JDK (not just the JRE) installed. Check by opening a terminal and typing: 
"javac -version"
If you see a version number, you are good.

2. Get the SQLite driver
Java needs a small .jar to work. Download this file:
https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar
and put it in the "lib" folder inside the Donzeo folder. 

3. Run it
Double-click `run.bat`




~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

Troubleshooting

Bug: "javac" is not recognized
Fix: Install the JDK, close the black window, and run "run.bat" again.

Bug: "No suitable driver" error window
Fix: The .jar file is missing from the "lib" folder, or its name doesn't match the one in the command.

How the Code Works

"DonezoApp.main()" opens the window.
2. When the window starts, "TaskDatabase" creates the tasks table if it isn't there yet.
3. "loadTasks()" reads every row from the database and shows it in the table.
4. Each button runs one method: "addTask", "updateSelectedTask", "markSelectedDone", or "deleteSelectedTask". Each one checks the input, calls "TaskDatabase", then reloads the table.
5. Database errors are caught and shown in a message window so the app doesn't crash.

Kalyse Vazquez

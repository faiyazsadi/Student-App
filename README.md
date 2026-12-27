# Student App

A JavaFX desktop app where students can sign up, log in, and view a dashboard of
student information. Data is stored in a local SQLite database.

There are two ways to run it on another PC:

1. **Directly with Java** (recommended for development), or
2. **With Docker**, if you don't want to install Java.

---

## Option 1: Run directly with Java

### What you need

| Requirement | Version | Notes |
|---|---|---|
| JDK | **21 or newer** | e.g. [Eclipse Temurin 21](https://adoptium.net/) or the JDK IntelliJ can download for you. A plain JRE is not enough; you need the JDK. |
| Git | any | Only needed to clone the project. |

**Not needed:**
- **Maven.** The project includes the Maven Wrapper (`mvnw` / `mvnw.cmd`), which downloads the right Maven version on first run.
- **JavaFX SDK.** Maven downloads JavaFX automatically.
- **SQLite.** The `sqlite-jdbc` library already includes SQLite for Windows, macOS and Linux.

The first build needs an internet connection to download Maven and the dependencies (~60 MB). After that it works offline.

### Steps

```bash
git clone <repository-url>
cd Student-App
```

**Linux / macOS**

```bash
./mvnw clean javafx:run
```

**Windows (Command Prompt or PowerShell)**

```bat
mvnw.cmd clean javafx:run
```

If you have more than one JDK installed and the default is older than 21, point
`JAVA_HOME` at JDK 21 for that command:

```bash
# Linux / macOS
JAVA_HOME=/path/to/jdk-21 ./mvnw clean javafx:run
```

```powershell
# Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21"
.\mvnw.cmd clean javafx:run
```

### Running from IntelliJ IDEA

1. **File → Open** and choose the `Student-App` folder (the one with `pom.xml`).
2. **File → Project Structure → Project → SDK**: pick a JDK 21 (or use *Download JDK*).
3. Open the **Maven** tool window and click **Reload All Maven Projects**.
4. Run it with Maven: **Maven → Plugins → javafx → javafx:run**.
   Running `HelloApplication` directly also works, as long as the working directory is the project folder (see *The database* below).

---

## Option 2: Run with Docker

The image builds and runs the app inside a container. The app's window is shown on your
desktop through the X11 display protocol, so the setup depends on your OS.

### What you need

- Docker Engine with Docker Compose v2 (`docker compose`), or Docker Desktop.
- An X server for the window (built into Linux desktops; see below for Windows/macOS).

No Java, Maven or SQLite is needed on the host.

### Linux

```bash
xhost +local:docker          # allow containers to open windows (once per login)
docker compose up --build
```

- `compose.yaml` runs the container as user `1000:1000` so `students.db` is owned by you.
  If `id -u` / `id -g` print something else, run `HOST_UID=$(id -u) HOST_GID=$(id -g) docker compose up --build`
  or put `HOST_UID=...` and `HOST_GID=...` in a `.env` file next to `compose.yaml`.
- On Wayland desktops this works through XWayland, which most desktops (GNOME, KDE) enable by default.
- Docker Desktop for Linux runs containers inside a VM and cannot reach the host's X11 socket.
  Use the regular Docker Engine (`docker context use default`) instead.

When you're done, you can revoke the access again with `xhost -local:docker`.

### Windows 10/11

Use Docker Desktop with the WSL 2 backend. WSLg (built into current WSL) provides the X server.

1. Open your WSL distribution (e.g. Ubuntu) and clone the project there.
2. From the WSL terminal, in the project folder, run:
   ```bash
   docker compose up --build
   ```

### macOS

1. Install [XQuartz](https://www.xquartz.org/), open it, and in
   **Settings → Security** enable **Allow connections from network clients**. Then restart XQuartz.
2. In a terminal:
   ```bash
   xhost +localhost
   DISPLAY=host.docker.internal:0 docker compose up --build
   ```

### Docker commands

| Task | Command |
|---|---|
| Build and start | `docker compose up --build` |
| Start again (no rebuild) | `docker compose up` |
| Stop | close the app window, or `docker compose down` |
| Rebuild after code changes | `docker compose up --build` |

---

## The database

- The database is the file **`students.db` in the project folder**. It is created automatically on first start.
- The Docker setup mounts the project folder into the container, so **both ways of running share the same `students.db`**.
- The location comes from the working directory. If you run the app from a different folder,
  it creates a new, empty `students.db` there. To use another location, pass
  `-Dstudentapp.db=/path/to/file.db` to Java.
- **Moving data to another PC:** copy `students.db` into the project folder there.
  It is not in Git (see `.gitignore`) because it holds personal details and password hashes.
- **Reset all data:** close the app and delete `students.db`.
- To look inside it, use the `sqlite3` command-line tool or [DB Browser for SQLite](https://sqlitebrowser.org/).
  Neither is needed to run the app.

---

## Using the app

- The app starts **full screen**. Press **Esc** to leave full screen (the window stays maximized).
- **Sign up** with your name, student ID (digits only), email, department and a password (min. 6 characters).
- **Log in** with your student ID *or* email and password.
- The **dashboard** shows your profile, student counts, and a searchable table of all students.

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `invalid target release: 21` | Maven is using an older JDK. Install JDK 21 and set `JAVA_HOME` as shown above. |
| `JAVA_HOME not found` / `java: command not found` | Install a JDK and make sure `JAVA_HOME` points to it (or `java` is on your `PATH`). |
| `./mvnw: Permission denied` (Linux/macOS) | `chmod +x mvnw` |
| Docker: `Unable to open DISPLAY` or `Authorization required` | Run `xhost +local:docker` (Linux) or `xhost +localhost` (macOS), and check that `DISPLAY` is set. |
| Docker: `students.db` owned by root | You ran the container as root. Fix with `sudo chown $USER students.db` and use the `HOST_UID`/`HOST_GID` settings above. |
| Login fails after moving PCs | Make sure you copied `students.db` into the folder you run the app from. |

---

## Project structure

```
src/main/java/org/example/studentapp/
├── HelloApplication.java      # entry point: opens the database, starts full screen on the login page
├── SceneManager.java          # switches between pages inside one window
├── Session.java               # the currently logged-in student
├── controller/                # C: handles user actions on each page
│   ├── LoginController.java       # login page logic
│   ├── SignupController.java      # signup page logic and validation
│   └── DashboardController.java   # dashboard logic (profile, stats, table)
├── model/Student.java         # M: student data record
├── db/Database.java           # SQLite connection and table creation
├── db/StudentRepository.java  # all SQL queries
└── util/PasswordHasher.java   # PBKDF2 password hashing
src/main/resources/org/example/studentapp/
├── view/                      # V: page layouts (login-view, signup-view, dashboard-view .fxml)
└── styles.css                 # shared styling
Dockerfile, compose.yaml, .dockerignore                      # Docker setup
```

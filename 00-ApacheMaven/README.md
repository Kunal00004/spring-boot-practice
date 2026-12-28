mvn -v# Day 0: Apache Maven (Simple & Complete Notes)

> **Video Reference:** Coder Army — Spring Boot Full Course #3 (http://www.youtube.com/watch?v=N2EXGMJVwUU)

---

## 1. What is a JAR File? [00:00:41]

* When we compile a `.java` file, we get a `.class` file (bytecode) that runs on the JVM.
* A real project has hundreds of `.java` files, folders, and resources (images, properties files). Sharing them one by one or in a normal zip is messy.
* **JAR (Java Archive)** [00:03:37] is a single package file (like a special zip) that holds:
    * Compiled `.class` files
    * Packages / folders
    * Resources (images, `.properties` files)
* **2 Main Uses of JAR:**
    1. Share your own Java code easily with others.
    2. Use third-party libraries in your project (example: `mysql-connector-j.jar` to connect to MySQL).

### Library vs Application [00:05:02]
| Feature | Library | Application |
| :--- | :--- | :--- |
| **Has `main()` method?** | No (cannot run alone) | Yes (runs independently) |
| **Example** | `mysql-connector-j.jar`, calculator lib | Spring Boot project |
| **JAR Type** [00:08:20] | **Normal JAR** (only its own classes; lists needed JARs in `pom.xml`) | **Executable / Fat JAR** (includes your code + `main()` + all third-party JARs) |

* **Dependency:** When your application uses a library, that library is called a **dependency**.
* **Classpath** [00:12:13]: The place where JVM searches for classes at runtime—first in your own code, then inside external JAR files.

---

## 2. Why Do We Need Apache Maven? [00:13:13]

If you download JAR files manually from Google, you face 3 big problems:
1. **Manual work:** Downloading 50–100 JAR files one by one.
2. **Version mismatch:** Wrong versions break the app (example: Spring 6 does not work with Spring Boot 4).
3. **Transitive dependencies:** If Library A needs Library B, and Library B needs Library C, you have to find and download all of them yourself.

### What Maven Does [00:16:43]
**Apache Maven** is a **Project Management & Build Tool**. It does 4 main jobs automatically:
1. Gives a **standard folder structure** (same for every developer and IDE).
2. **Compiles** all your Java files in one command.
3. **Packages** your project into a `.jar` or `.war` file.
4. Automatically downloads **direct + transitive dependencies** with matching versions.

---

## 3. Standard Maven Folder Structure [00:22:14]

```text
my-project/
├── src/
│   ├── main/
│   │   ├── java/        --> Your main Java code (inside groupId packages)
│   │   └── resources/   --> Non-Java files (application.properties, images, templates)
│   └── test/
│       └── java/        --> Unit test files (JUnit / Mockito), same package structure as main
├── target/              --> Auto-created by Maven (stores compiled .class files & final .jar)
└── pom.xml              --> Main config file of Maven
```

---

## 4. What is `pom.xml`? [00:36:10]

**POM** stands for **Project Object Model**. It is an XML file that holds all information about your project (name, version, dependencies, plugins).

### Important Tags in `pom.xml`
* **`<project>` & Schema URLs:** Root tag and rules that tell which XML tags are allowed.
* **`<modelVersion>`:** Version of the POM format (always `4.0.0`).
* **GAV Coordinates (Unique ID of any project in the world)** [00:38:52]:
    * **`<groupId>`:** Company/domain name in reverse (example: `in.coderarmy`, `com.mysql`).
    * **`<artifactId>`:** Project name (example: `maven-demo`).
    * **`<version>`:** Project version (example: `1.0-SNAPSHOT`).
        * `-SNAPSHOT` means work is still in progress (not final). Remove it for a stable release.
    * **Final JAR Name Rule** [01:04:06]: `<artifactId>-<version>.jar` (example: `maven-demo-1.0-SNAPSHOT.jar`).
* **`<properties>`** [00:41:31]: Key-value pairs (like `<java.version>21</java.version>`). You can reuse them anywhere in `pom.xml` using `${java.version}`.
* **`<packaging>`:** Output type — `jar` (default) or `war`.
* **`<dependencies>`** [00:44:36]: List of external libraries you want Maven to download (copy XML from `mvnrepository.com`).
    * **`<scope>`:** Tells when the dependency is needed — default is `compile`, or `test` (for JUnit/Mockito).
    * **Transitive Dependency** [00:49:23]: Example — adding `mysql-connector-j` automatically downloads `protobuf-java` too.
* **`<build>` & `<plugins>`** [00:54:37]: Plugins are tools that do the actual work (compile code, create Fat JAR, check code quality).

### POM Inheritance: Super POM vs Effective POM [00:55:08]
Just like every Java class inherits from `Object`, every `pom.xml` inherits from a parent POM.
* **Super POM** [00:59:10]: The default base parent of all POMs. It holds default settings (like the Maven Central URL) so your `pom.xml` stays small and clean.
* **Effective POM** [00:59:10]: The final combined POM (`Your pom.xml` + `Parent POMs` + `Super POM`) that Maven actually uses.
    * In IntelliJ: **Right-click `pom.xml` → Maven → Show Effective POM**.
* **Spring Boot Parent Chain:** `Your pom.xml` → `spring-boot-starter-parent` → `spring-boot-dependencies` → `Super POM`.

---

## 5. Maven Repositories & Download Flow [01:01:48]

Maven uses **3 types of repositories** (places where JAR files are stored):
1. **Local Repository (`~/.m2/repository`):** Hidden folder on your laptop. Stores cached copies of downloaded JARs and your own installed JARs.
2. **Maven Central:** Default public online repository on the internet with thousands of open-source JARs.
3. **Remote / Private Repository:** A company's private server (set using `<repositories>` tag in `pom.xml`) for internal or security-checked JARs.

### How Maven Downloads a Dependency [01:08:52]
```text
1. Maven reads pom.xml
        │
        ▼
2. Checks Local Repo (~/.m2/repository)
   ├── Found     --> Uses it directly (Fast build)
   └── Not Found --> Downloads from Maven Central / Remote Repo
                           │
                           ▼
3. Saves a copy in ~/.m2/repository (cache) + adds to project
```

---

## 6. Maven Build Lifecycles & Phases [01:11:49]

Maven has **3 lifecycles**:
1. **Clean Lifecycle** (`clean`) [01:19:30]: Deletes the `target/` folder (old build files). Does **not** delete `~/.m2` cache.
2. **Site Lifecycle** (`site`) [01:19:30]: Generates HTML documentation reports (rarely used).
3. **Default Lifecycle** [01:13:16]: The main build pipeline with **7 sequential phases**:

| Order | Phase | Simple Meaning |
| :--- | :--- | :--- |
| 1 | `validate` | Checks if project structure and `pom.xml` are valid. |
| 2 | `compile` | Converts `.java` files into `.class` files inside `target/classes`. |
| 3 | `test` | Runs unit tests from `src/test/java`. |
| 4 | `package` | Creates the `.jar` / `.war` file inside `target/` (fails if tests fail). |
| 5 | `verify` | Runs integration tests and code quality checks (via plugins). |
| 6 | `install` | Copies the `.jar` into your **local** `~/.m2/repository`. |
| 7 | `deploy` | Uploads the `.jar` to a **remote** company repository for teammates. |

> **Important Rule [01:13:16]:** Phases run in strict order. If you run `mvn package`, Maven automatically runs `validate` → `compile` → `test` → `package`.

### Most Used Maven Commands [01:21:45]
* `mvn clean compile` — Deletes old `target/` and compiles fresh.
* `mvn clean install` — Most common command: cleans `target/`, compiles, tests, packages `.jar`, and saves it in local `~/.m2`.

---

## 7. Maven Archetypes [01:24:33]
* Ready-made project templates (like `maven-archetype-quickstart`) that give you basic folders, sample code, and default dependencies. For Spring Boot, we mostly use **Spring Initializr** instead.

---

## ⚠️ Quick Interview Questions (Must Remember)

1. **`mvn deploy` vs `git push`?** [01:18:14]
    * `git push` uploads **source code** to GitHub/GitLab. `mvn deploy` uploads the built **`.jar` file** to a remote Maven repo so other projects can use it as a dependency.
2. **Does `mvn clean` delete downloaded dependencies?** [01:19:30]
    * No. It only deletes the project's `target/` folder. Your `~/.m2` local cache stays safe.
3. **Why is the first Maven build slow and later builds fast?** [01:02:03]
    * First time Maven downloads all JARs from the internet and caches them in `~/.m2`. Later builds reuse that local cache.
4. **Difference between Super POM and Effective POM?** [00:59:10]
    * Super POM is the base default parent. Effective POM is the final merged POM (your POM + parent POMs + Super POM).
# Student Management (JSP, Servlets and SQLite)

[![build](https://github.com/sercankulcu/StudentManagement/actions/workflows/build.yml/badge.svg)](https://github.com/sercankulcu/StudentManagement/actions/workflows/build.yml)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20Servlet-6.0-orange)
![Tomcat](https://img.shields.io/badge/Tomcat-10.1-yellow)

A small web application that shows how a Java web application is put together: JSP pages for the views, one servlet for the actions, a filter for sign-in, and an
SQLite database through JDBC. Users sign up and sign in, then add, list, update and delete
students and see the ten highest scores.

## Features

- Sign up and sign in. Passwords are stored as salted PBKDF2 hashes, never as plain text.
- Every page except sign-in and sign-up requires a signed-in user (`AuthFilter`).
- Add, list, update and delete students; list the top 10 by score.
- Input is checked on the server: positive student number, score from 0 to 100, unique numbers.
- All output is escaped with JSTL (`<c:out>`, `fn:escapeXml`), and SQL uses prepared statements.
- UTF-8 throughout, so Turkish names such as Şükrü Öztürk are stored and shown correctly.

## Structure

```text
StudentManagement/
  src/main/java/
    StudentManagementServlet.java        all actions, selected by the "action" parameter
    com/example/model/Student.java       the student record
    com/example/web/AuthFilter.java      sign-in check, UTF-8 requests
    com/example/security/Passwords.java  PBKDF2 password hashing
  src/main/webapp/
    index.jsp, signUp.jsp                sign in, sign up
    dashboard.jsp                        menu after sign-in
    addStudent.jsp, updateStudent.jsp    student forms
    students.jsp, topStudents.jsp        student lists
    WEB-INF/web.xml                      database path, session settings
    WEB-INF/lib/                         JSTL 3 and the SQLite JDBC driver
```

| Action | Method | What it does |
|---|---|---|
| `signUp`, `signIn`, `logout` | POST | user accounts and the session |
| `addStudent`, `updateStudent`, `deleteStudent` | POST | change the student table |
| `listStudents`, `listTop10Students` | GET | show all students, or the ten best |

## Running

Requirements: JDK 17 or later and [Apache Tomcat 10.1](https://tomcat.apache.org/download-10.cgi)
(Tomcat 10 uses the `jakarta.*` packages; Tomcat 9 and earlier will not run this application).

**In Eclipse** (Eclipse IDE for Enterprise Java and Web Developers):

1. File → Import → Existing Projects into Workspace, and select the `StudentManagement` folder.
2. Window → Preferences → Server → Runtime Environments → Add → Apache Tomcat v10.1, and point it
   to your Tomcat folder.
3. Right-click the project → Run As → Run on Server.
4. Open <http://localhost:8080/StudentManagement/>, sign up, then sign in.

**Without Eclipse**, compile into the web folder and copy it to Tomcat:

```bash
cd StudentManagement
mkdir -p src/main/webapp/WEB-INF/classes
javac -encoding UTF-8 -cp "$CATALINA_HOME/lib/servlet-api.jar" \
      -d src/main/webapp/WEB-INF/classes $(find src/main/java -name "*.java")
cp -r src/main/webapp "$CATALINA_HOME/webapps/StudentManagement"
"$CATALINA_HOME/bin/catalina.sh" run
```

## Database

The application creates the SQLite file and its two tables (`users`, `students`) on first start.
By default the file is `student.db` in the home folder of the user running Tomcat. To use another
file, set the `db.path` parameter in `WEB-INF/web.xml`:

```xml
<context-param>
  <param-name>db.path</param-name>
  <param-value>/path/to/student.db</param-value>
</context-param>
```

Accounts created with the earlier version of the project stored passwords as plain
text and cannot sign in any more; sign up again, or delete the old `student.db`.

## Exercises

Ideas for students who want to extend the project:

1. Add a search box that lists students whose name or surname contains a given text.
2. Show the class average, the highest and the lowest score on the dashboard.
3. Add pagination to the student list (20 students per page).
4. Split the servlet into a `StudentDao` class for the SQL and a thin servlet for the HTTP part.
5. Allow only the user who added a student to change or delete that student.

## History

The first version was a course assignment during my bachelor's studies in Computer Engineering
at Hacettepe University. It now runs on current Java and Tomcat and is used as a teaching example.

## License

[MIT](LICENSE). The bundled JSTL and SQLite JDBC jars keep their own licenses (EPL 2.0 and
Apache 2.0).

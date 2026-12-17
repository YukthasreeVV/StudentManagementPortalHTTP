# Student Management Portal – HTTP Fundamentals

## Project Overview
A beginner-level web application demonstrating communication between a browser and a Java HTTP server.

## Technologies Used
- HTML5
- CSS3
- Java 21
- Java Built-in HTTP Server
- Chrome Developer Tools

## Features
- Semantic HTML page structure
- Student registration form
- GET request for student search
- POST request for student registration
- Server-side input validation
- HTTP response handling
- 404 error handling

## HTTP Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/student` | Search student using ID |
| POST | `/register` | Register student |

## Testing Results

| Test | Expected Status | Result |
|---|---|---|
| GET request | 200 OK | Passed |
| Valid POST | 201 Created | Passed |
| Invalid POST | 400 Bad Request | Passed |
| Unknown URL | 404 Not Found | Passed |

## How to Run

1. Install Java 21 or later.
2. Open the project directory in VS Code.
3. Compile the server:

   `javac Server.java`

4. Start the server:

   `java Server`

5. Open `http://localhost:8080/register.html` in your browser.


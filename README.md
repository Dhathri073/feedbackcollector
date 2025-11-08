# Course Feedback Collector with Pie Chart Visualization

A simple web-based course feedback system built with Java and HTML that collects student feedback and displays it in a beautiful pie chart.

## Features

- 📝 Interactive feedback form with name, email, course name, rating, and comments
- 📊 Real-time pie chart visualization of feedback distribution
- 🎨 Modern, responsive UI with gradient design
- ⚡ Lightweight Java HTTP server (no external dependencies)
- 📈 Live statistics dashboard

## Project Structure

```
oops miniproject/
├── Feedback.java              # Data model class
├── FeedbackServer.java        # HTTP server implementation
├── index.html                 # Feedback form page
├── results.html               # Results page with pie chart
└── README.md                  # This file
```

## Prerequisites

- Java JDK 8 or higher
- A modern web browser

## How to Run

### Step 1: Compile the Java Files

Open a terminal/command prompt in the project directory and run:

```bash
javac *.java
```

This will compile both `Feedback.java` and `FeedbackServer.java`.

### Step 2: Start the Server

Run the server:

```bash
java FeedbackServer
```

You should see output like:
```
============================================
Course Feedback Server is running!
Server started on http://localhost:8080
Open http://localhost:8080/index.html in your browser
============================================
```

### Step 3: Access the Application

Open your web browser and go to:
```
http://localhost:8080/index.html
```

## Usage

1. **Submit Feedback**: Fill out the feedback form on the home page
   - Enter your name and email
   - Select your course
   - Choose a rating (Excellent, Good, Average, or Poor)
   - Write your feedback comments
   - Click "Submit Feedback"

2. **View Results**: Click on "View Feedback Results" to see:
   - Total number of feedbacks received
   - Count for each rating category
   - Interactive pie chart visualization

## Features Explained

### HTML Files
- **index.html**: Beautiful, responsive feedback form with radio button ratings
- **results.html**: Results page displaying pie chart and statistics using Chart.js

### Java Files
- **Feedback.java**: Simple POJO (Plain Old Java Object) to store feedback data
- **FeedbackServer.java**: HTTP server that:
  - Handles POST requests to `/submit` for accepting feedback
  - Handles GET requests to `/results` for retrieving statistics
  - Stores data in memory (ConcurrentHashMap for thread safety)
  - Serves HTML files
  - Implements CORS headers for web access

## Technologies Used

- **Backend**: Java 8+ with built-in `com.sun.net.httpserver`
- **Frontend**: HTML5, CSS3, JavaScript
- **Chart Library**: Chart.js (loaded from CDN)
- **No external Java dependencies required!**

## Rating System

The feedback is categorized into four ratings:
- 🟢 **Excellent**
- 🔵 **Good**
- 🟡 **Average**
- 🔴 **Poor**

The pie chart uses different colors for each category and shows both count and percentage.

## Run with Docker

You can build and run this project in a Docker container (no Java install needed locally).

### Build image
```bash
docker build -t oops-feedback:latest .
```

### Run container
```bash
docker run --rm -p 8080:8080 --name oops-feedback oops-feedback:latest
```

Then open:
```
http://localhost:8080/index.html
```

To stop the container, press Ctrl+C in the terminal (it is run in the foreground), or run:
```bash
docker stop oops-feedback
```

### Rebuild after code changes
```bash
docker build -t oops-feedback:latest .
docker run --rm -p 8080:8080 oops-feedback:latest
```

## Notes

- Data is stored in memory, so it will be lost when the server restarts
- The server runs on port 8080 by default
- All feedback submissions are logged to the console
- The system is designed for simplicity and educational purposes

## Troubleshooting

**Port 8080 already in use?**
- Change the PORT constant in FeedbackServer.java (line 15)

**Compilation errors?**
- Make sure you have Java JDK installed
- Check that all files are in the same directory
- Try deleting old .class files: `del *.class` (Windows) or `rm *.class` (Linux/Mac)

**Cannot access from browser?**
- Ensure the server is running
- Check firewall settings
- Try accessing via http://127.0.0.1:8080/index.html

## Future Enhancements (Not Implemented)

- Database persistence
- User authentication
- Export data to CSV/Excel
- Advanced analytics
- Email notifications
- Multiple course management

## License

This project is provided as-is for educational purposes.













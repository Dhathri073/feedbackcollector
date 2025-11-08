#!/bin/bash

echo "============================================"
echo "Course Feedback Collector - Quick Start"
echo "============================================"
echo ""

echo "[1/2] Compiling Java files..."
javac *.java
if [ $? -ne 0 ]; then
    echo ""
    echo "Error: Compilation failed!"
    echo "Please make sure Java JDK is installed."
    exit 1
fi

echo ""
echo "[2/2] Starting server..."
echo ""
echo "============================================"
echo "Server is starting..."
echo "============================================"
echo ""
echo "Open your browser and go to: http://localhost:8080/index.html"
echo ""
echo "Press Ctrl+C to stop the server"
echo ""

java FeedbackServer















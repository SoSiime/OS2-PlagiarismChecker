#!/bin/sh
# Compile and run the Plagiarism Checker (needs JDK 17+)
mkdir -p out && javac -d out src/*.java && java -cp out Main "${1:-TestSubmissions}"

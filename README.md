# Bajaj Finserv Quiz Leaderboard System

Assignment for Bajaj Finserv (Salesforce Role)

## Overview

This project consumes quiz data from an external API, processes it, removes duplicate entries, and generates a leaderboard.

## Features

* Polls API 10 times with delay
* Handles duplicate entries using (roundId + participant)
* Aggregates scores correctly
* Generates sorted leaderboard
* Submits results via POST API
* Retry logic for unstable APIs

## Tech Stack

* Java
* Maven
* Jackson

## How to Run

1. Open project in IntelliJ
2. Replace REG_NO in QuizService.java
3. Run Main.java

## Output

Leaderboard:
Bob : 295
Alice : 280
Charlie : 260

Total Score: 835

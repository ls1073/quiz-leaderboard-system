# Quiz Leaderboard System

## Objective
Build a backend system that processes quiz API data, removes duplicates, and generates a leaderboard.

## Approach
- Called API 10 times (poll 0–9)
- Maintained 5-second delay
- Used Set to remove duplicates:
  roundId + participant
- Used Map to calculate total scores
- Sorted leaderboard in descending order
- Submitted result via POST API

## Deduplication Logic
Each event is uniquely identified by:
roundId + participant

Duplicate events are ignored to avoid incorrect scoring.

## Tech Stack
- Java
- Maven
- Jackson (JSON parsing)

## How to Run

mvn compile  
mvn exec:java -Dexec.mainClass="com.bajaj.App"

## Sample Output

Leaderboard:
Diana : 470  
Ethan : 455  
Fiona : 440  

Total Score: 1365

Submission Response:
{
  "isCorrect": true,
  "message": "Correct!"
}

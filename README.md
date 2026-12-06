# Flight Booking System

A refactored Java 17 flight seat reservation system built with Maven and tested with JUnit 5. It manages cabin layouts, date-specific seat availability, booking and cancellation workflows, and passenger reservation histories through a decoupled console interface.

## Project Structure

```text
├── .github/
│   └── workflows/
│       └── maven.yml          # Automated build & test pipeline (GitHub Actions)
├── src/
│   ├── main/java/RefactoredVersion/
│   │   ├── model/             # Domain entities, SeatType, SeatFactory subclasses, BookingSystem
│   │   └── ui/                # ConsoleView and Main entry point
│   └── test/java/RefactoredVersion/
│       └── FlightBookingSystemTest.java
└── pom.xml
```

## Prerequisites

- **Java 17** (JDK 17)
- **Apache Maven** (or Maven via your IDE)

## Setup

1. Clone the repository:
   ```bash
   git clone <your-repository-url>
   cd <repository-folder>
   ```

2. Build the project and run the JUnit 5 test suite (37 tests):
   ```bash
   mvn test
   ```

## Usage

Run the console application using Maven:

```bash
mvn compile exec:java -Dexec.mainClass="RefactoredVersion.ui.Main"
```

*(Alternatively, run `RefactoredVersion.ui.Main` directly from your IDE.)*

### Available Operations

- View available seats by cabin class (`FIRST_CLASS`, `BUSINESS_CLASS`, `ECONOMY_CLASS`) and travel date
- Book a seat for a passenger on a specific date
- Cancel an existing active booking (freeing the seat for rebooking while preserving history)
- Inspect passenger booking histories
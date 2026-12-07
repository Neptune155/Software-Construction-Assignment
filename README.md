# 🚆 Smart Public Transport Journey Planner

A Java-based public transport journey planning application developed as part of the Software Construction assignment.

The system helps users explore public transport journey options, compare routes based on different preferences, locate nearby starting stations and view reported service disruptions.

**GitHub Repository:** https://github.com/Neptune155/Software-Construction-Assignment

---

## 📌 Project Overview

The Smart Public Transport Journey Planner is designed to support more convenient and accessible public transportation planning.

The application uses a sample Kuala Lumpur transport network to demonstrate journey planning, route ranking, geocoding and service disruption management.

The project is developed with consideration for **United Nations Sustainable Development Goal 11 (SDG 11): Sustainable Cities and Communities**, particularly Target 11.2, which focuses on accessible and sustainable transport systems.

## ✨ Key Features

### 1. Journey Planning
- Select starting and destination stations.
- Search for available public transport journeys.
- View journey details, departure and arrival times.
- Compare different journey alternatives.

### 2. Four Journey Ranking Strategies

Users can select their preferred journey ranking method:

| Strategy | Description |
|---|---|
| Fastest Journey | Prioritises shorter total journey duration. |
| Cheapest Journey | Prioritises lower estimated fares. |
| Fewest Transfers | Minimises changes between transport routes. |
| Step-Free Access | Prioritises journeys with step-free accessibility. |

### 3. Location and Geocoding
- Accepts an optional address or landmark.
- Uses the OpenStreetMap Nominatim service for location searches.
- Retrieves location coordinates.
- Identifies the nearest available sample station based on straight-line distance.

### 4. Service Disruption Management
- Report transport service disruptions.
- Select the affected transport route.
- Enter disruption descriptions and estimated delays.
- View disruption records and their statuses.
- Store disruption records locally using CSV persistence.

## 🖥️ Application Screenshots

### 1. Journey Search Interface

The main interface allows users to select their starting station, destination and preferred journey ranking strategy.

![Journey Search](screenshots/Screenshot%202026-12-06%20232041.png)

### 2. Journey Results

Displays available journey options with estimated travel time, sample fare, transfers and journey timelines.

![Journey Results](screenshots/Screenshot%202026-12-06%20232055.png)

### 3. Service Disruption Management

Allows users to report transport service disruptions and view existing disruption records.

![Service Disruptions](screenshots/Screenshot%202026-12-06%20232102.png)

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| Apache Maven | Project build and dependency management |
| JUnit 5 | Automated unit testing |
| JaCoCo | Code coverage measurement |
| Gson | JSON parsing |
| OpenStreetMap Nominatim | External geocoding service |
| CSV | Local disruption record storage |

## 🏗️ Project Architecture

The application is organised into several packages to separate responsibilities and improve maintainability.

| Package | Responsibility |
|---|---|
| `model` | Core transport entities and data models |
| `repository` | Transport data storage and retrieval |
| `service` | Journey planning and supporting services |
| `strategy` | Journey ranking strategies |
| `api` | External API integration |
| `controller` | Application interaction and control |
| `view` | User interface |
| `disruption` | Service disruption management |
| `util` | Validation and utility functions |
| `cli` | Command-line interface components |

The project applies object-oriented programming principles and design patterns, including the Strategy Pattern for flexible journey ranking.

## 🧪 Testing and Code Coverage

Automated testing was performed using JUnit 5 and Maven Surefire.

### Final Test Results

| Metric | Result |
|---|---:|
| Total test executions | 164 |
| Passed | 163 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 1 |

### JaCoCo Code Coverage

| Coverage Metric | Result |
|---|---:|
| Instruction Coverage | 90% |
| Branch Coverage | 71% |
| Line Coverage | 87.72% |

The test suite evaluates different application components, including journey planning, transport repositories, ranking strategies, input validation, geocoding and graphical user interface interactions.

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK) compatible with the project configuration.
- Apache Maven.
- Git.
- An IDE such as Visual Studio Code or IntelliJ IDEA.

### 1. Clone the Repository

```bash
git clone https://github.com/Neptune155/Software-Construction-Assignment.git
```

### 2. Open the Project

```bash
cd Software-Construction-Assignment
```

Open the project as a Maven project in your preferred IDE.

### 3. Build the Project

```bash
mvn clean package
```

### 4. Run the Tests

```bash
mvn test
```

### 5. Launch the Application

Open the project in your IDE, locate the configured application entry point under `src/main/java` and run it.

## ⚠️ Current Limitations

- The application uses sample public transport stations, schedules and fares rather than a live public transport feed.
- Geocoding depends on the availability of the external Nominatim service.
- Journey planning currently has a known limitation when handling journeys that arrive on the following day.
- Service disruption records are stored locally and do not automatically modify journey calculations.
- The application is a demonstration prototype and has not been validated for real-world transport operations or large-scale concurrent usage.

## 🌱 Sustainable Development Goal

This project supports the concept of SDG 11.2 by demonstrating how digital journey planning can help users compare public transportation alternatives and consider accessibility when selecting journeys.

## 📚 Project Information

**Project:** Smart Public Transport Journey Planner

**Course:** Software Construction

**Development Language:** Java

**Build Tool:** Apache Maven

**Testing Framework:** JUnit 5

**Repository:** Neptune155 / Software-Construction-Assignment

---

*Developed as an academic group project for the Software Construction assignment.*

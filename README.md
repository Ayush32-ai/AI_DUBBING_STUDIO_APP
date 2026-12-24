# AI Dubbing Studio

AI Dubbing Studio is an Android application developed using Kotlin, with a Python FastAPI backend and Vercel API integration. The project focuses on providing an AI-powered dubbing experience through a mobile application.

The application connects the Android frontend with backend services through API communication, allowing the different components to work together as a single system.

## Overview

AI Dubbing Studio is built with a combination of Android development technologies and backend services.

The project consists of the following components:

- **Android Application:** Developed using Kotlin to provide the mobile interface and handle user interactions.
- **Backend:** Developed using Python and FastAPI to manage backend operations and API requests.
- **Vercel Integration:** Used as part of the project's API infrastructure and deployed service integration.

The main objective is to combine mobile application development with backend technologies to build an AI-powered dubbing solution.

## Technology Stack

### Android Development
- Kotlin
- Android SDK
- Android Studio
- Gradle

### Backend Development
- Python
- FastAPI
- REST API

### API and Deployment
- Vercel API

### Build System
- Gradle Kotlin DSL
- Gradle Wrapper

## Project Structure

The repository is organized into the following structure:

```text
AI-Dubbing-Studio/
│
├── .idea/
│
├── app/
│   └── Android application source code
│
├── backend/
│   └── Python FastAPI backend
│
├── gradle/
│   └── Gradle configuration files
│
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## Requirements

Make sure the following tools are installed before setting up the project:

- Android Studio
- JDK compatible with the project's Gradle configuration
- Python 3
- Git
- Internet connection

## Installation and Setup

### 1. Clone the Repository

Clone the repository to your local machine:

```bash
git clone <YOUR_REPOSITORY_URL>
```

Navigate to the project directory:

```bash
cd AI-Dubbing-Studio
```

### 2. Set Up the Android Application

1. Open Android Studio.
2. Select **Open Project**.
3. Navigate to the cloned repository.
4. Wait for Gradle to sync and download the required dependencies.
5. Connect an Android device or start an emulator.
6. Build and run the application.

### 3. Set Up the Python Backend

Navigate to the backend directory:

```bash
cd backend
```

Create a Python virtual environment:

```bash
python -m venv venv
```

Activate the virtual environment.

**Windows:**

```bash
venv\Scripts\activate
```

**Linux and macOS:**

```bash
source venv/bin/activate
```

Install the required dependencies if a `requirements.txt` file is available:

```bash
pip install -r requirements.txt
```

### 4. Run the Backend

Start the FastAPI development server using the appropriate application entry point.

For example, if the backend entry point is `main.py`:

```bash
uvicorn main:app --reload
```

The FastAPI interactive documentation is generally available at:

```text
http://127.0.0.1:8000/docs
```

The actual startup command may vary depending on the backend configuration.

## Vercel API Integration

Vercel is used as part of the project's API infrastructure.

The application communicates with backend services through API requests. Vercel integration supports the configured API endpoints and deployed services used by the project.

The API configuration allows the application to communicate with the appropriate backend environment.

For deployment and API configuration, the required environment variables and endpoint URLs should be configured according to the project's setup.

## Application Architecture

AI Dubbing Studio follows a client-server architecture that connects the Android application with backend services.

The general communication flow is:

1. The user interacts with the Android application.
2. The Android application sends requests to the configured API endpoints.
3. The backend receives and processes the requests.
4. The configured Vercel API infrastructure handles the relevant deployed service communication.
5. The backend returns the appropriate response.
6. The Android application processes and displays the response.

This structure separates the mobile application from backend operations and makes the application easier to maintain.

## API Documentation

The backend uses FastAPI, which provides interactive API documentation.

When running the backend locally, the documentation can generally be accessed at:

```text
http://127.0.0.1:8000/docs
```

This interface can be used to inspect and test the available API endpoints.

## Development Environment

The Android application can be managed using Android Studio, while the backend can be developed independently using Python.

Gradle handles Android project builds and dependency management.

For local development, ensure that the Android application is configured with the correct backend API URL.

When testing through an Android emulator, remember that `127.0.0.1` refers to the emulator itself. Use the appropriate host address when connecting to a backend running on your development computer.

For deployed services, configure the application to use the correct API endpoint.

## Configuration

Before running the application, verify the following:

- The Android project dependencies are synchronized.
- The Python backend dependencies are installed.
- The backend API is accessible.
- The correct API endpoint is configured in the Android application.
- Required environment variables are configured for deployed services.

Do not commit private API keys, access tokens, passwords, or other sensitive configuration values to the repository.

## Project Information

| Detail | Description |
|---|---|
| Project Name | AI Dubbing Studio |
| Platform | Android |
| Primary Language | Kotlin |
| Backend Language | Python |
| Backend Framework | FastAPI |
| API Infrastructure | Vercel |
| Build System | Gradle |

## Author

**Ayush**

AI Dubbing Studio is a project focused on Android application development, backend integration, and AI-powered dubbing technologies.

## License

No license has currently been specified for this repository. All rights to the source code remain with the project owner unless otherwise stated.

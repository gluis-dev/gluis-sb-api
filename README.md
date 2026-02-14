# Productivity Pulse API

This API is designed to help users improve their productivity and mindfulness by managing tasks, pomodoro sessions, and meditation practices. Users can create, update, and delete tasks, pomodoro sessions, and meditation practices.

It provides a structured approach to task management through the Pomodoro Technique, a time-management method developed by Francesco Cirillo in the late 1980s. The technique involves breaking down work into intervals, commonly 25 minutes, separated by short breaks, in order to increase focus and productivity.

The API also includes mindfulness practices in the form of meditations, which can be performed during Pomodoro session breaks in order to promote relaxation and mental clarity. By incorporating these practices into their workday, users can remind themselves to relax and have a break after a long focused work in order to avoid stress and burnout.

This API provides endpoints for each of the resources, making it easy to manage them through standard HTTP methods.
In addition, the API provides comprehensive error handling to ensure that users are informed of any issues that arise during use. For example, if a task or meditation is not found, the API returns a 404 response with an error message detailing the issue.

Overall, the Productivity Pulse API is an invaluable tool for users looking to improve their time management and productivity while also promoting a healthy balance with work and relaxation. With its simple, intuitive interface and comprehensive error handling, the API is designed to make task management and mindfulness practices more accessible and effective than ever before.

## Functional Requirements

The Productivity Pulse API provides several key features that facilitate task management and productivity enhancement. These features can be categorized into four main areas: Users, Tasks, Pomodoros, and Meditations.

**1. User Management**

- **User Registration:** New users can register for an account by providing their name and email address. This creates a new User record in the database.
  
- **User Retrieval:** Users can be retrieved individually by ID or in a list. Users can also be filtered by name using a query parameter.

- **User Modification:** Existing users can update their information.
  
- **User Deletion:** Users can delete their account. This also deletes all associated tasks, pomodoros, and meditations.

**2. Task Management**

- **Task Creation:** Registered users can create new tasks by providing a title and optional estimated duration.

- **Task Retrieval:** Tasks can be retrieved individually by ID, or all tasks can be retrieved in a list. Tasks can also be filtered by userId using a query parameter.

- **Task Modification:** Users can modify their tasks, changing the title or duration.

- **Task Deletion:** Users can delete their tasks.

**3. Pomodoro Management**

- **Pomodoro Creation:** Users can create new pomodoro sessions associated with tasks, providing a duration for focused work and break time.

- **Pomodoro Retrieval:** Pomodoros can be retrieved individually by ID, or all pomodoros can be retrieved in a list. Pomodoros can also be filtered by taskId using a query parameter.

- **Pomodoro Modification:** Users can modify their pomodoro sessions, changing the duration or break duration.

- **Pomodoro Deletion:** Users can delete their pomodoro sessions.

**4. Meditation Management**

- **Meditation Creation:** Users can create new meditation practices to be performed during pomodoro breaks, specifying a type and duration.

- **Meditation Retrieval:** Meditations can be retrieved individually by ID, or all meditations can be retrieved in a list. Meditations can also be filtered by pomodoroId using a query parameter.

- **Meditation Modification:** Users can modify their meditations, changing the type or duration.

- **Meditation Deletion:** Users can delete their meditations.

In addition to the above, all `getAll` methods support pagination through `page` and `pageSize` query parameters, allowing users to retrieve data in pages.

## Technologies Used
The following list contains the major technologies, frameworks, and tools that have been used in building and testing the Productivity Pulse API.

### Programming Language
- Java 11 (Docker image based on OpenJDK 17)

### Frameworks and Libraries
- Spring Boot 3.0.6
    - Spring Boot Starter Data JDBC
    - Spring Boot Starter Data JPA
    - Spring Boot Starter Web
    - Spring Boot Starter Test
- Hibernate Validator 7.0.1.Final
- Jakarta Validation API 3.0.0
- Javax.el 3.0.0 (El API) and 2.2.6 (Glassfish)
- MySQL Connector Java (runtime)

### Database Technology
- MySQL 8.0 (Docker Image)

### Testing Tools and Libraries
- JUnit
- Mockito
- Jacoco (for code coverage)
- Postman and Newman (for integration tests)
- JMeter (for performance tests)

### Containerization
- Docker

### Project Management and Build Tool
- Maven

The dependencies and their versions can be further explored in the project's `pom.xml` file.

## Database

The Productivity Pulse API utilizes a MySQL 8.0 database for its persistent data storage needs. This database is containerized using Docker and is deployed as part of the application's overall Docker setup.

The database, named `productivity_pulse_db`, is accessed from the application using Spring's Data JDBC and JPA libraries, allowing for object-relational mapping and simplified database access and manipulation. The `docker-compose.yml` file defines the MySQL database's setup and configuration.

## Local Setup

### Software Requirements

The Productivity Pulse API is built with several technologies, frameworks, and tools. To set up the API locally, ensure the following software is installed on your machine:

- Docker: We use Docker for containerization. You should have Docker installed and running on your machine.
- Maven: We use Maven as our build and project management tool.

### Initial Configuration

1. Clone the repository: 
    ```shell
    git clone https://bitbucket.org/shoshkey/gluis-sb-api.git
    ```
2. Switch to the appropriate branch: 
    ```shell
    git checkout feature/springBoot
    ```
3. Navigate to the project directory: 
    ```shell
    cd gluis-sb-api
    ```

### How to Build and Run

The application is containerized using Docker and uses docker-compose for service orchestration. Here's how to build and run the application:

1. Build the application with Maven: 
    ```shell
    mvn clean install
    ```
2. Build and start the Docker services: 
    ```shell
    docker-compose up
    ```

After running the `docker-compose up` command, Docker will start four services:

- `db`: The MySQL database service.
- `adminer`: A simple database administration interface.
- `app`: The Productivity Pulse API.
- `keycloak`: The service used for securing Productivity Pulse API.

You should be able to access the API at `http://localhost:8081`, keycloak at `http://localhost:8082` and Adminer interface at `http://localhost:8080`.

### Post-Installation Steps

Once the Docker services are up and running, there are no further setup steps required.

### Troubleshooting

As of now, no common issues are identified that may arise during setup. However, in case you encounter any problems, here are a few general steps you can take:

1. Ensure all required software (especially Docker and Maven) is installed and up-to-date.
2. If the Docker services don't start correctly, check the Docker service logs for clues about what went wrong.
3. If you make changes to the application code and your changes don't seem to be taking effect, you may need to rebuild the Docker images (`docker-compose build`) before running `docker-compose up`.

## Docker and Docker Compose

Before you proceed, ensure that you have Docker and Docker Compose installed on your system.

1. Pull the Docker image from the Docker registry:

    ```shell
    docker pull docker-public.digital.argano.com/spring-boot-demo:latest
    ```

2. Navigate to the directory where the `docker-compose.yml` file is located and start the application:

    ```shell
    cd <directory-containing-docker-compose.yml>
    docker-compose up
    ```

    Replace `<directory-containing-docker-compose.yml>` with the actual directory.

Your application should now be running at `http://localhost:8081`.


## API Security using JWT and Keycloak

The Productivity Pulse API uses Keycloak, an open-source Identity and Access Management (IAM) tool, for handling its authentication and authorization requirements. Keycloak issues JWT (JSON Web Token) tokens to the API clients after they successfully authenticate.

To interact with the API endpoints that require authentication, clients must obtain an access token from Keycloak and then include this token in the Authorization header of their requests. Here is a general way to get the token:

1. Send a POST request to Keycloak's token endpoint (`http://localhost:8082/auth/realms/ProductivityPulseAPI/protocol/openid-connect/token`) with the following parameters in the form data:

   - `client_id`: `<your_client_id>`
   - `username`: `<your_username>`
   - `password`: `<your_password>`
   - `grant_type`: `password`

   You should replace `<your_client_id>`, `<your_username>`, and `<your_password>` with your actual Keycloak client ID and credentials.

2. Keycloak will respond with an access token. Extract the `access_token` value from the response.

3. Include this access token in the Authorization header of your requests to the Productivity Pulse API, prefixed with "Bearer ".

For Postman:

- Go to the "Authorization" tab.
- Select "Bearer Token" from the "Type" dropdown menu.
- Paste the token into the "Token" field.

For JMeter:

- Add an "HTTP Header Manager" to your HTTP request sampler.
- Add a new header with "Name" as `Authorization` and "Value" as `Bearer <your_token>`.

Please replace `<your_token>` with the actual token you receive from Keycloak.

## CI/CD Pipeline Using Jenkins

We use Jenkins for our Continuous Integration/Continuous Delivery (CI/CD) pipeline. Jenkins automatically builds the project, runs unit and integration tests, conducts load testing, and stages the Dockerized API application in our Nexus repository upon every code push.

To use Jenkins:

1. Make sure you have Jenkins running. If you're running Jenkins from a `war` file, use this command: `java -jar jenkins.war`.

2. Access Jenkins in your web browser at `http://localhost:8080`.

3. If this is your first time running Jenkins, you'll be prompted to unlock Jenkins using an initial admin password, which you can find in the Jenkins home directory.

4. Create a new "Pipeline" job and configure it:

   - In the "Pipeline" section, choose "Pipeline script from SCM".
   - Set "SCM" to "Git".
   - Set the "Repository URL" to the URL of your Git repository.
   - Under "Script Path", enter the path to your Jenkinsfile if it's not at the root of your repository.

5. Save your job.

6. Click "Build Now" to run your job manually, or push new changes to your Git repository to trigger it automatically.

7. Click on the build number under "Build History" and then "Console Output" to view the logs.

## Dependencies

The application is built with the following dependencies:

- **Java**: The project is written in Java 11, and it's based on the OpenJDK 17 Docker image.
- **Spring Boot**: Version 3.0.6 is used for this project. The following starters are included:
  - `spring-boot-starter-data-jdbc`
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-web`
  - `spring-boot-starter-test` for testing
- **Hibernate Validator**: Version 7.0.1.Final is used for validation.
- **Jakarta Validation API**: Version 3.0.0 is used for validation.
- **Javax.el**: Version 3.0.0 (El API) and 2.2.6 (Glassfish) are used for the EL API.
- **MySQL Connector Java**: This is included as a runtime dependency.
- **H2 Database**: This is included as a runtime dependency for testing purposes.
- **Testing Tools and Libraries**: 
  - JUnit
  - Mockito
  - Jacoco (for code coverage)

For building the project, we use **Maven** as our project management and build tool.

The project is also set up for **Docker** containerization, with a Dockerfile included for building a Docker image of the application.

For detailed versions and more information, refer to the [pom.xml](./pom.xml) file.

<!-- ## Kubernetes Deployment
[Instructions to deploy on Kubernetes] -->

## Table of Contents

- [Overview](#overview)
- [Resources](#resources)
- [Endpoints](#endpoints)
- [Schemas](#schemas)
- [Errors](#errors)

## Overview

The API is organized around the following resources:

- **Users**: Represents the users of the API who can create, update, and delete tasks, pomodoro sessions, and meditations.
- **Tasks**: Represents tasks created by users. Tasks can be associated with pomodoro sessions.
- **Pomodoros**: Represents pomodoro sessions with working minute intervals and break minutes. Users can perform meditations during break minutes.
- **Meditations**: Represents meditation practices that users can perform during break minutes of a pomodoro session.

The API provides various endpoints for CRUD operations on these resources.

## Resources

- Users
- Tasks
- Pomodoros
- Meditations

## Endpoints

### Users

- `POST /users`: Create a new user
- `GET /users`: Retrieve a list of users
- `GET /users/{id}`: Retrieve a user by ID
- `PATCH /users/{id}`: Update a user by ID
- `DELETE /users/{id}`: Delete a user by ID

### Tasks

- `POST /tasks`: Create a new task
- `GET /tasks`: Retrieve a list of tasks
- `GET /tasks/{id}`: Retrieve a task by ID
- `PATCH /tasks/{id}`: Update a task by ID
- `DELETE /tasks/{id}`: Delete a task by ID

### Pomodoros

- `POST /pomodoros`: Create a new pomodoro
- `GET /pomodoros`: Retrieve a list of pomodoros
- `GET /pomodoros/{id}`: Retrieve a pomodoro by ID
- `PATCH /pomodoros/{id}`: Update a pomodoro by ID
- `DELETE /pomodoros/{id}`: Delete a pomodoro by ID

### Meditations

- `POST /meditations`: Create a new meditation
- `GET /meditations`: Retrieve a list of meditations
- `GET /meditations/{id}`: Retrieve a meditation by ID
- `PATCH /meditations/{id}`: Update a meditation by ID
- `DELETE /meditations/{id}`: Delete a meditation by ID

## Schemas

### User

A User represents an individual user of the API, capable of creating, updating, and deleting tasks, pomodoro sessions, and meditations.

Attributes:
- id: Unique identifier for the user.
- name: The user's name.
- email: The user's email address.
- tasks: Array of Task objects associated with the user, each containing the user_id attribute.

Key:
- Each User has a one-to-many relationship with Tasks through the user_id attribute.

```json
{
  "id": "integer, required",
  "name": "string, required",
  "email": "string, required",
  "tasks": "array of Task objects"
}
```

### Task

A Task represents an individual task created by a user. Each task has a title and an optional duration. Tasks can be associated with multiple pomodoro sessions.

Attributes:
- id: Unique identifier for the task.
- title: The title of the task.
- duration: The estimated duration of the task in minutes (optional).
- pomodoros: Array of Pomodoro IDs associated with the task, each containing the task_id attribute.
- user_id: The ID of the User who created the task.

Keys:
- Each Task is associated with one User through the user_id attribute.
- Each Task has a one-to-many relationship with Pomodoros through the task_id attribute.

```json
{
  "id": "integer, required",
  "title": "string, required",
  "duration": "integer, optional",
  "pomodoros": "array of integer, optional",
  "user_id": "integer, required"
}
```

### Pomodoro

A Pomodoro represents a pomodoro session with a specified duration for focused work and break time. A pomodoro session can be associated with a specific task and may contain multiple meditation sessions performed during the break intervals.

Attributes:
- id: Unique identifier for the pomodoro.
- duration: The duration of the pomodoro in minutes.
- break_duration: The duration of the break in minutes between pomodoros.
- meditations: Array of Meditation IDs performed during the break, each containing the pomodoro_id attribute.
- task_id: The ID of the Task that this pomodoro is associated with.

Keys:
- Each Pomodoro is associated with one Task through the task_id attribute.
- Each Pomodoro has a one-to-many relationship with Meditations through the pomodoro_id attribute.

```json
{
  "id": "integer, required",
  "duration": "integer, required",
  "break_duration": "integer, required",
  "meditations": "array of integer, optional",
  "task_id": "integer, required"
}
```

### Meditation

A Meditation represents a meditation practice performed by a user during the break intervals of a pomodoro session. Each meditation has a specific type and duration and is associated with a particular pomodoro session.

Attributes:
- id: Unique identifier for the meditation.
- type: The type of meditation (e.g., mindfulness, guided, etc.).
- duration: The duration of the meditation in minutes.
- pomodoro_id: The ID of the Pomodoro during which this meditation was performed.

Key:
- Each Meditation is associated with one Pomodoro through the pomodoro_id attribute.

```json
{
  "id": "integer, required",
  "type": "string, required",
  "duration": "integer, required",
  "pomodoro_id": "integer, required"
}
```

### UserCreate
A schema for creating a new User.

Attributes:

- name: The user's name.
- email: The user's email address.

```json
{
  "name": "string, required",
  "email": "string, required"
}
```

### TaskCreate
A schema for creating a new Task.

Attributes:

- title: The title of the task.
- duration: The estimated duration of the task in minutes.
- userId: The ID of the user who created the task.

```json
{
  "title": "string, required",
  "duration": "integer, required",
  "userId": "integer, required"
}
```

### PomodoroCreate
A schema for creating a new Pomodoro.

Attributes:

- duration: The duration of the pomodoro in minutes.
- breakDuration: The duration of the break in minutes between pomodoros.
- taskId: The ID of the task that this pomodoro is associated with.

```json
{
  "duration": "integer, required",
  "breakDuration": "integer, required",
  "taskId": "integer, required"
}
```

### MeditationCreate
A schema for creating a new Meditation.

Attributes:

- type: The type of meditation (e.g., mindfulness, guided, etc.).
- duration: The duration of the meditation in minutes.
- pomodoroId: The ID of the pomodoro during which this meditation was performed.

```json
{
  "type": "string, required",
  "duration": "integer, required",
  "pomodoroId": "integer, required"
}
```

### UserUpdate
A schema for updating an existing User.

Attributes:

- name: The user's name.
- email: The user's email address.

```json
{
  "name": "string, optional",
  "email": "string, optional"
}
```

### TaskUpdate
A schema for updating an existing Task.

Attributes:

- title: The title of the task.
- duration: The estimated duration of the task in minutes.

```json
{
  "title": "string, optional",
  "duration": "integer, optional"
}
```

### PomodoroUpdate
A schema for updating an existing Pomodoro.

Attributes:

- duration: The duration of the pomodoro in minutes.
- breakDuration: The duration of the break in minutes between pomodoros.

```json
{
  "duration": "integer, optional",
  "breakDuration": "integer, optional"
}
```

### MeditationUpdate
A schema for updating an existing Meditation.

Attributes:

- type: The type of meditation (e.g., mindfulness, guided, etc.).
- duration: The duration of the meditation in minutes.

```json
{
  "type": "string, optional",
  "duration": "integer, optional"
}
```

### Errors

Errors are returned in the following format, providing the timestamp, error message, and additional error details:

```json
{
  "timestamp": "timestamp",
  "message": "error message",
  "details": "additional error details"
}
```

Common errors include:

- 400 Bad Request: Returned when required fields are missing or input data is invalid.
- 404 Not Found: Returned when a resource is not found.
- 500 Internal Server Error: Returned when an error occurs on the server side.


### Conclusion

This README file provides a detailed overview of the Productivity Pulse API, explaining its objectives, resources, endpoints, schemas, and errors.

# Hostfully Booking API

REST API for managing **property bookings and blocks**, built as part of
the Hostfully Backend Technical Test.

The system allows guests to create reservations for properties while
enabling owners to block date ranges when the property is unavailable.

------------------------------------------------------------------------

# Project Overview

A **booking** occurs when a guest reserves a property for a specific
date range.

A **block** occurs when the property owner reserves a date range where
no guest bookings are allowed (for example maintenance, personal usage,
etc).

The API ensures:

-   Bookings do not overlap with other bookings
-   Bookings do not overlap with blocks
-   Only authorized users can modify resources
-   Business rules are enforced consistently

------------------------------------------------------------------------

# Tech Stack

-   Java 21
-   Spring Boot
-   H2 Database
-   Swagger / OpenAPI
-   JUnit 5
-   Mockito
-   Lombok
-   SLF4J Logging
-   Docker & Docker Compose

------------------------------------------------------------------------


# Architecture

The project is structured in layered modules separating responsibilities across the API, application, domain, and infrastructure layers.

The **API layer** handles HTTP requests and responses, exposing the REST endpoints and mapping external models into application DTOs. The **application layer** contains the use cases responsible for orchestrating the business operations and enforcing the main workflows of the system.

The **domain layer** contains the core entities, value objects, and business rules, independent from frameworks or external technologies.

Finally, the **infrastructure layer** provides the technical implementations such as persistence adapters, JPA repositories, and exception handling.

This separation helps keep business logic isolated, improves testability, and keeps the codebase easier to maintain.

------------------------------------------------------------------------

# Authentication Approach


Since no complex authentication or authorization mechanism was required for this test, requests identify the user using HTTP headers:

X-User-Type: OWNER \| GUEST\
X-User-Id: 123

This allows the API to enforce authorization rules without introducing
unnecessary authentication complexity.

------------------------------------------------------------------------

# Business Rules

## Date Overlap Rule

Booking date ranges are treated as **inclusive on both start and end
dates**.

This means:

A booking **cannot start on the same day another booking ends**.

Example:

Booking A\
Start: 2026-05-01\
End: 2026-05-10

Booking B **cannot start on 2026-05-10**.

This assumes the checkout day may still require operational time
(cleaning, preparation, etc).

The same rule applies to **blocks vs bookings**.

------------------------------------------------------------------------

# Pre-Populated Data

Entities **Guest**, **Property**, and **Owner** are **pre-populated in
the database**.

This was done because the test specification did not require CRUD
endpoints for them.

You can inspect this data in:

-   `data.sql`
-   H2 database console

------------------------------------------------------------------------

# Running the Project

## Option 1 --- Quick Start (Docker)

The fastest way to run the project.

Requirements:

-   Docker
-   Docker Compose

Run:

docker compose up --build

The API will start on:

http://localhost:8080

Swagger documentation:

http://localhost:8080/swagger-ui/index.html

H2 Console:

http://localhost:8080/h2-console/login.do

------------------------------------------------------------------------

## Option 2 --- Run in IDE

### Install JDK 21

Make sure Java 21 is installed.

### Install Lombok

Download Lombok:

https://projectlombok.org/download

Run the Lombok jar and install it in your IDE.

### Import Project

Supported IDEs:

-   IntelliJ IDEA
-   Spring Tool Suite (STS)

For STS users, version **5.0.1.RELEASE** is recommended.

Import the project as a **Maven project**.

Then run:

HostfullyBookingApiApplication

------------------------------------------------------------------------

# API Documentation

Once the application is running, access:

http://localhost:8080/swagger-ui/index.html

Swagger provides interactive documentation where you can test all
endpoints.

------------------------------------------------------------------------


# Request Workflow Example

Typical booking flow:

1. Guest creates a booking
2. Owner can view bookings related to their properties
3. Guest or owner may update booking dates
4. Owners may also change the guest associated with a booking if necessary
5. Guest or owner may cancel a booking
6. Cancelled bookings may be rebooked

Block flow:

1.  Owner creates block
2.  Owner may update block
3.  Owner may delete block

All operations validate:

-   ownership
-   authorization
-   overlapping date ranges

------------------------------------------------------------------------

# Endpoints Overview

Booking

POST /bookings\
PUT /bookings/{id}\
POST /bookings/{id}/cancel\
POST /bookings/{id}/rebook\
DELETE /bookings/{id}\
GET /bookings/{id}\
GET /bookings

Block

POST /blocks\
PUT /blocks/{id}\
DELETE /blocks/{id}

------------------------------------------------------------------------

# Testing

Unit tests were implemented for:

-   Use cases
-   Mappers
-   Repository adapters
-   Exception handlers

Technologies used:

-   JUnit 5
-   Mockito

Tests validate:

-   business rules
-   authorization logic
-   edge cases
-   error handling

------------------------------------------------------------------------

# Logging

SLF4J logging is used to trace important operations.

Each use case logs:

-   start of operation
-   end of operation
-   key identifiers (bookingId, propertyId, etc)

This helps trace execution during debugging or production monitoring.

------------------------------------------------------------------------

# Database

The project uses an **H2 in-memory database**.

Console access:

http://localhost:8080/h2-console/login.do

Default credentials:

JDBC URL: jdbc:h2:mem:hostfully-db\
User: sa\
Password: (empty)


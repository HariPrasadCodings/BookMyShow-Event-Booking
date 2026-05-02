# BookMyShow - Event Booking Platform

A full-stack **Microservices-based Event Booking Platform** built with **Spring Boot**, **MongoDB**, **Apache Kafka**, and **React**. This project demonstrates real-world microservices architecture, event-driven communication, and modern Java 8+ features.

---

## What This Project Solves

BookMyShow is an online event ticket booking system where users can:
- **Browse events** (movies, concerts, comedy shows, sports, theatre)
- **Search and filter** events by category, venue, or keyword
- **Select seats** and book tickets in real-time
- **Receive notifications** when bookings are created, confirmed, or cancelled
- **View booking history** and cancel bookings

This project simulates the core booking flow of platforms like BookMyShow/Ticketmaster with a focus on clean architecture and scalability.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Backend** | Java 21, Spring Boot 3.4.5 |
| **Microservices** | Spring Cloud (Eureka, API Gateway) |
| **Database** | MongoDB (NoSQL) |
| **Messaging** | Apache Kafka |
| **Frontend** | React 18, Axios, React Router |
| **Build Tool** | Maven (Multi-module) |
| **Inter-Service Comm** | WebClient (Spring WebFlux) |

---

## Architecture Overview

```
                          ┌──────────────────┐
                          │   React Frontend  │
                          │    (Port 3000)    │
                          └────────┬─────────┘
                                   │
                          ┌────────▼─────────┐
                          │   API Gateway     │
                          │    (Port 8080)    │
                          └────────┬─────────┘
                                   │
                    ┌──────────────┼──────────────┐
                    │              │              │
           ┌────────▼──────┐ ┌────▼────────┐ ┌───▼──────────────┐
           │ Event Service  │ │  Booking    │ │ Notification     │
           │  (Port 8081)  │ │  Service    │ │ Service          │
           │               │ │ (Port 8082) │ │ (Port 8083)      │
           │  MongoDB:     │ │  MongoDB:   │ │  MongoDB:        │
           │  events       │ │  bookings   │ │  notifications   │
           └───────────────┘ └──────┬──────┘ └───────▲──────────┘
                                    │                │
                                    │    ┌───────────┘
                                    ▼    │
                              ┌──────────┴───────┐
                              │   Apache Kafka    │
                              │  Topic:           │
                              │  booking-events   │
                              └──────────────────┘

                          ┌──────────────────┐
                          │ Service Registry  │
                          │ Eureka (8761)     │
                          └──────────────────┘
```

---

## Microservices Breakdown

### 1. Service Registry (Port 8761)
- **Netflix Eureka Server** for service discovery
- All microservices register here automatically
- Enables load balancing and dynamic routing

### 2. API Gateway (Port 8080)
- **Spring Cloud Gateway** — single entry point for all client requests
- Routes requests to appropriate microservices
- Handles CORS configuration for React frontend
- Service discovery via Eureka for load-balanced routing

### 3. Event Service (Port 8081)
- CRUD operations for events (movies, concerts, shows)
- Search events by keyword across title, venue, and category
- Filter by category, sort by date or price
- Get available events (future events with seats > 0)
- **MongoDB Collection:** `events`

### 4. Booking Service (Port 8082)
- Create, confirm, and cancel bookings
- Validates seat availability via inter-service call to Event Service
- Calculates total amount based on selected seats
- **Publishes Kafka events** on booking lifecycle changes
- Uses **WebClient** for inter-service communication
- **MongoDB Collection:** `bookings`

### 5. Notification Service (Port 8083)
- **Kafka Consumer** — listens to `booking-events` topic
- Generates contextual notification messages using Strategy Pattern
- Stores notifications in MongoDB
- Logs notifications to console (simulates email/SMS)
- **MongoDB Collection:** `notifications`

---

## Kafka Event Flow

```
User Creates Booking
        │
        ▼
  BookingService
  saves booking (PENDING)
        │
        ▼
  Kafka Producer publishes ──────► Topic: "booking-events"
  "BOOKING_CREATED"                       │
        │                                 ▼
        ▼                        NotificationService
  BookingService                 (Kafka Consumer)
  confirms booking                        │
        │                                 ▼
        ▼                        Saves notification
  Kafka Producer publishes       to MongoDB + logs
  "BOOKING_CONFIRMED"           notification message
```

### Kafka Message Format
```json
{
  "bookingId": "665a2b3c4d5e6f7a8b9c0d1e",
  "eventId": "665a1b2c3d4e5f6a7b8c9d0e",
  "userId": "user123",
  "eventTitle": "Avengers: Secret Wars",
  "numberOfSeats": 3,
  "totalAmount": 1050.0,
  "status": "BOOKING_CONFIRMED",
  "timestamp": "2026-05-02T14:30:00"
}
```

---

## Java 8 Features Demonstrated

| Feature | Where Used | Purpose |
|---------|-----------|---------|
| **Stream API** | `EventServiceImpl` | Filter, sort, and transform event collections |
| **Lambda Expressions** | Throughout services | Concise function definitions |
| **Optional** | `EventServiceImpl`, `BookingServiceImpl` | Null-safe entity retrieval with `.orElseThrow()` |
| **Function\<T,R\>** | `EventServiceImpl`, `BookingServiceImpl` | Entity-to-DTO converters as functional interfaces |
| **Predicate** | `EventServiceImpl.searchEvents()` | `Predicate.or()` chaining for multi-field search |
| **CompletableFuture** | `BookingServiceImpl` | Async booking creation with `supplyAsync()` |
| **Method References** | `Event::getEventDate` | Clean comparator definitions |
| **Map.of() + Function** | `NotificationServiceImpl` | Strategy pattern for message generation |
| **Comparator.comparing()** | Sorting operations | Type-safe sorting with `.reversed()` |

---

## REST API Endpoints

### Event Service

| Method | Endpoint | Description |
|--------|---------|-------------|
| POST | `/api/v1/events/create` | Create a new event |
| GET | `/api/v1/events/getAllEvents` | List all events |
| GET | `/api/v1/events/getEventById/{id}` | Get event by ID |
| GET | `/api/v1/events/getEventsByCategory/{category}` | Filter by category |
| GET | `/api/v1/events/searchEvents?keyword=xxx` | Search events |
| GET | `/api/v1/events/getEventsSortedByDate` | Sort by date |
| GET | `/api/v1/events/getEventsSortedByPrice?order=asc` | Sort by price |
| GET | `/api/v1/events/getAvailableEvents` | Available events only |
| PUT | `/api/v1/events/updateEvent/{id}` | Update event |
| PUT | `/api/v1/events/updateSeats/{id}?seatsBooked=N` | Update seat count |
| DELETE | `/api/v1/events/deleteEvent/{id}` | Delete event |

### Booking Service

| Method | Endpoint | Description |
|--------|---------|-------------|
| POST | `/api/v1/bookings/create` | Create booking (async) |
| GET | `/api/v1/bookings/getBookingById/{id}` | Get booking by ID |
| GET | `/api/v1/bookings/getBookingsByUserId/{userId}` | Get user's bookings |
| PUT | `/api/v1/bookings/confirmBooking/{id}` | Confirm a booking |
| PUT | `/api/v1/bookings/cancelBooking/{id}` | Cancel a booking |
| GET | `/api/v1/bookings/getAllBookings` | List all bookings |

### Notification Service

| Method | Endpoint | Description |
|--------|---------|-------------|
| GET | `/api/v1/notifications/getNotificationsByUserId/{userId}` | Get user notifications |
| GET | `/api/v1/notifications/getAllNotifications` | List all notifications |

---

## Prerequisites

Make sure you have the following installed:

- **Java 21** (JDK)
- **Maven 3.8+**
- **MongoDB** (running on port 27017)
- **Apache Kafka** (running on port 9092)
- **Node.js 18+** and npm

---

## How to Run

### 1. Start MongoDB
```bash
mongod --dbpath /path/to/data
```

### 2. Start Kafka
```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka Broker
bin/kafka-server-start.sh config/server.properties
```

### 3. Start Microservices (in order)
```bash
# Terminal 1: Service Registry
cd service-registry && mvn spring-boot:run

# Terminal 2: API Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 3: Event Service
cd event-service && mvn spring-boot:run

# Terminal 4: Booking Service
cd booking-service && mvn spring-boot:run

# Terminal 5: Notification Service
cd notification-service && mvn spring-boot:run
```

### 4. Start React Frontend
```bash
cd frontend
npm install
npm start
```

### 5. Access the Application
- **Frontend:** http://localhost:3000
- **Eureka Dashboard:** http://localhost:8761
- **API Gateway:** http://localhost:8080

---

## Sample Test Data

Create events using POST to `http://localhost:8080/api/v1/events/create`:

```json
{
  "title": "Avengers: Secret Wars",
  "description": "The ultimate Marvel showdown bringing heroes from across the multiverse",
  "venue": "PVR IMAX, Hyderabad",
  "eventDate": "2026-06-15T18:30:00",
  "category": "MOVIE",
  "price": 350.0,
  "totalSeats": 200,
  "imageUrl": "https://via.placeholder.com/300x400?text=Avengers"
}
```

```json
{
  "title": "Arijit Singh Live Concert",
  "description": "An unforgettable evening of soulful melodies",
  "venue": "Gachibowli Stadium, Hyderabad",
  "eventDate": "2026-07-20T19:00:00",
  "category": "CONCERT",
  "price": 1500.0,
  "totalSeats": 5000,
  "imageUrl": "https://via.placeholder.com/300x400?text=ArijitSingh"
}
```

```json
{
  "title": "Zakir Khan Comedy Night",
  "description": "Stand-up comedy show featuring Zakir Khan's latest material",
  "venue": "Shilpakala Vedika, Hyderabad",
  "eventDate": "2026-08-10T20:00:00",
  "category": "COMEDY",
  "price": 800.0,
  "totalSeats": 500,
  "imageUrl": "https://via.placeholder.com/300x400?text=ZakirKhan"
}
```

---

## Project Structure

```
BookMyShow/
├── pom.xml                         # Parent POM (multi-module)
├── service-registry/               # Eureka Server
├── api-gateway/                    # Spring Cloud Gateway
├── event-service/                  # Event CRUD + Search
│   └── src/main/java/.../
│       ├── controller/EventController.java
│       ├── service/impl/EventServiceImpl.java    ← Java 8 showcase
│       ├── repository/EventRepository.java
│       ├── model/Event.java
│       └── dto/
├── booking-service/                # Booking + Kafka Producer
│   └── src/main/java/.../
│       ├── controller/BookingController.java
│       ├── service/impl/BookingServiceImpl.java  ← CompletableFuture
│       ├── kafka/BookingEventProducer.java
│       ├── config/KafkaProducerConfig.java
│       └── model/Booking.java
├── notification-service/           # Kafka Consumer + Notifications
│   └── src/main/java/.../
│       ├── kafka/BookingEventConsumer.java
│       ├── service/impl/NotificationServiceImpl.java ← Strategy Pattern
│       └── config/KafkaConsumerConfig.java
├── frontend/                       # React Application
│   └── src/
│       ├── pages/                  # HomePage, BookingPage, etc.
│       ├── components/             # EventCard, SeatSelector, etc.
│       └── services/api.js
└── README.md
```

---

## Key Design Decisions

1. **MongoDB over MySQL** — Schema flexibility for events with varying attributes; natural fit for document-based booking records
2. **Kafka over REST for notifications** — Decoupled, async communication; Booking Service doesn't wait for notification delivery
3. **CompletableFuture for bookings** — Non-blocking booking creation with async event publishing
4. **WebClient over RestTemplate** — Modern, non-blocking HTTP client for inter-service calls (RestTemplate is deprecated)
5. **API Gateway pattern** — Single entry point simplifies CORS, routing, and future auth integration
6. **Strategy Pattern via Map\<String, Function\>** — Clean notification message generation without if-else chains

---

## Author

**Hari Prasad** — Backend Developer | Java | Spring Boot | Microservices

---

# Smart Campus REST API

## Overview

This project implements a RESTful API for managing Rooms, Sensors, and Sensor Readings in a Smart Campus environment using JAX-RS (Jersey). The system simulates how devices are linked to rooms and how sensor data is recorded and retrieved.

The API follows REST principles, including proper use of HTTP methods, structured JSON responses, resource-based design, and centralized error handling.

---

## Technologies Used

| Technology | Purpose |
|----------|--------|
| Java | Backend development |
| JAX-RS (Jersey) | REST API framework |
| Maven | Dependency management |
| Grizzly Server | Embedded HTTP server |
| Postman | API testing |

---

## How to Run the Project

1. Clone the repository:
   git clone <your-repository-link> eg. git clone https://github.com/rochita04/SmartCampus_Client-Server.git

2. Open the project in IntelliJ IDEA

3. Ensure Maven dependencies are installed

4. Run the Main.java class

5. The server will start at: http://localhost:8080/api/v1

---

## API Endpoints

### Room Management

| Operation | Endpoint | Method |
|----------|----------|--------|
| Create Room | `/rooms` | POST |
| Get All Rooms | `/rooms` | GET |
| Get Room by ID | `/rooms/{id}` | GET |
| Delete Room | `/rooms/{id}` | DELETE |

---

#### Create Room

```bash
curl -X POST http://localhost:8080/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{
  "id": "R1",
  "name": "Library",
  "capacity": 100
}'
```

#### Response
```
{
  "message": "Room created successfully",
  "status": 201
}
```

---

#### Fetch All Rooms
curl -X GET http://localhost:8080/api/v1/rooms

#### Response
```
{
    "data": [
        {
            "id": "R1",
            "name": "Library",
            "capacity": 100,
            "sensorIds": []
        }
    ],
    "count": 1,
    "status": 200
}
```

---

#### Fetch Room by ID
curl -X GET http://localhost:8080/api/v1/rooms/R1

#### Response
```
{
    "id": "R1",
    "name": "Library",
    "capacity": 100,
    "sensorIds": []
}
```

---

#### Delete Room
curl -X DELETE http://localhost:8080/api/v1/rooms/R1

#### Response
```
{
    "message": "Room deleted successfully",
    "status": 200
}
```
---

### Sensor Management

| Operation       | Endpoint        | Method |
| --------------- | --------------- | ------ |
| Create Sensor   | `/sensors`      | POST   |
| Get All Sensors | `/sensors`      | GET    |
| Delete Sensor   | `/sensors/{id}` | DELETE |

---

#### Create Sensor
```
curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{
  "id": "S1",
  "type": "Temperature",
  "status": "ACTIVE",
  "currentValue": 25.5,
  "roomId": "R1"
}'
```
#### Response
```
{
  "message": "Sensor created successfully",
  "status": 201
}
```
---

#### Sensor Filtering

| Filter Type | Example                            |
| ----------- | ---------------------------------- |
| By ID       | `/sensors?id=S1`                   |
| By Type     | `/sensors?type=CO2`                |
| By Status   | `/sensors?status=ACTIVE`           |
| By Value    | `/sensors?currentValue=26`         |
| Range       | `/sensors?minValue=25&maxValue=26` |
| By Room     | `/sensors?roomId=R1`               |

#### Example
`curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2`

#### Response
````
{
    "data": [
        {
            "id": "S2",
            "type": "CO2",
            "status": "MAINTENANCE",
            "currentValue": 300.0,
            "roomId": "R10"
        }
    ],
    "count": 1,
    "status": 200
}
````
---

## Sensor Readings (Sub-Resource)

| Operation    | Endpoint                 | Method |
| ------------ | ------------------------ | ------ |
| Add Reading  | `/sensors/{id}/readings` | POST   |
| Get Readings | `/sensors/{id}/readings` | GET    |

---

#### Add Reading
```
curl -X POST http://localhost:8080/api/v1/sensors/S1/readings \
-H "Content-Type: application/json" \
-d '{
  "id": "READ1",
  "timestamp": 1710000000000,
  "value": 26.5
}'
```
#### Response
````
{
  "message": "Reading added successfully",
  "status": 201
}
````

---

#### Fetch Reading History
`curl -X GET http://localhost:8080/api/v1/sensors/S1/readings`

#### Response
```
[
    {
        "id": "RE1",
        "timestamp": 1775853573,
        "value": 20.0
    },
    {
        "id": "RE1",
        "timestamp": 1775853580,
        "value": 15.0
    },
    {
        "id": "RE1",
        "timestamp": 1775853587,
        "value": 15.6
    }
]
```

---

## Response Structure

#### Collection Response
```
{
  "data": [],
  "count": 0,
  "status": 200
}
```
#### Success Response
```
{
  "message": "Operation successful",
  "status": 200
}
```

---

#### Error Response
```
{
  "message": "Error description",
  "status": 4xx or 5xx
}
```

---

## Error Handling

The API uses structured exception handling with appropriate HTTP status codes:
| Status Code | Description                             |
| ----------- | --------------------------------------- |
| 404         | Resource not found                      |
| 409         | Conflict (Room has sensors)             |
| 422         | Invalid reference (Room does not exist) |
| 403         | Sensor inactive or under maintenance    |
| 500         | Internal server error                   |


All errors are returned in JSON format using ExceptionMapper.

#### Example
```
{
  "message": "Room has active sensors",
  "status": 409
}
```

---

## Logging

A logging filter is implemented using JAX-RS filters to track API activity:

- Logs incoming request method and URI
- Logs outgoing response status code
- Helps in debugging and monitoring API behavior

#### Log Example
```
REQUEST  : GET /api/v1/sensors
RESPONSE : 200 OK
```
---
## Design Decisions

- In-memory storage using HashMap for simplicity
- Separation of concerns using multiple resource classes
- Sub-resource locator pattern for sensor readings
- Consistent response format for collections
- Centralized exception handling for clean error responses

---

## Conclusion

This project demonstrates the implementation of a RESTful API using JAX-RS with proper architecture, validation, filtering, nested resources, and error handling. The system follows best practices and provides a scalable foundation for future enhancements.

---

## Conceptual Answers (Report)
### Part 1: Service Architecture & Setup

JAX-RS resources are request-scoped by default, meaning a new instance is created for each request. This ensures thread safety but requires careful management of shared data structures such as HashMaps.

Hypermedia (HATEOAS) allows APIs to include links in responses, enabling dynamic navigation. This reduces dependency on static documentation and improves client usability.

---

### Part 2: Room Management

Returning full objects increases payload size but reduces the number of API calls required by the client. Returning only IDs reduces bandwidth but increases client complexity.

The DELETE operation is idempotent because repeated deletion requests produce the same result after the resource is removed.

---

### Part 3: Sensor Operations

If a client sends data in an unsupported format, JAX-RS returns HTTP 415 Unsupported Media Type.

Query parameters are preferred over path parameters for filtering because they support optional and flexible queries.

---

### Part 4: Sub-Resources

The Sub-Resource Locator pattern improves modularity by delegating logic to separate classes, reducing complexity in large APIs.

Updating the sensor's current value after adding a reading ensures consistency across the system.

---

### Part 5: Error Handling & Logging

HTTP 422 is more appropriate than 404 when the request is valid but contains incorrect references.

Exposing stack traces can reveal internal system details, making the API vulnerable to attacks.

JAX-RS filters are used for logging because they centralize cross-cutting concerns and avoid duplication.

---

### Conclusion

This project demonstrates the implementation of a RESTful API using JAX-RS with proper architecture, validation, filtering, error handling, and logging. The system follows industry standards and provides a scalable backend solution.

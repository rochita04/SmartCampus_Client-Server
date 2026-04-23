# Smart Campus REST API

### Overview

This project implements a RESTful API for managing Rooms, Sensors, and Sensor Readings in a Smart Campus environment using JAX-RS (Jersey). The system simulates how devices are linked to rooms and how sensor data is recorded and retrieved.

The API follows REST principles, including proper use of HTTP methods, structured JSON responses, resource-based design, and centralized error handling.

---

### Technologies Used

| Technology | Purpose |
|----------|--------|
| Java | Backend development |
| JAX-RS (Jersey) | REST API framework |
| Maven | Dependency management |
| Grizzly Server | Embedded HTTP server |
| Postman | API testing |

---

### How to Run the Project

1. Clone the repository:
   git clone https://github.com/rochita04/SmartCampus_Client-Server.git
2. Open the project in IntelliJ IDEA
3. Ensure Maven dependencies are installed
4. Run the Main.java class
5. The server will start at: http://localhost:8080/api/v1

---

### API Endpoints

#### Room Management

| Operation | Endpoint | Method |
|----------|----------|--------|
| Create Room | `/rooms` | POST |
| Get All Rooms | `/rooms` | GET |
| Get Room by ID | `/rooms/{id}` | GET |
| Delete Room | `/rooms/{id}` | DELETE |

---

#### Create Room
```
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

#### Sensor Management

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

#### Sensor Readings (Sub-Resource)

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

### Fetch Reading History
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

### Response Structure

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

#### Error Response
```
{
  "message": "Error description",
  "status": 4xx or 5xx
}
```

---

### Error Handling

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

### Logging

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

### Design Decisions

- In-memory storage using HashMap for simplicity
- Separation of concerns using multiple resource classes
- Sub-resource locator pattern for sensor readings
- Consistent response format for collections
- Centralized exception handling for clean error responses


---

### Part 1: Service Architecture & Setup

#### 1. Project & Application Configuration

In JAX-RS, the default lifecycle of a Resource class is **per-request**. This means a **new instance of the resource class is created for every incoming HTTP request**, rather than using a single shared instance (singleton).

This design helps improve thread safety because each request is handled independently. However, in this project, shared data such as rooms and sensors are stored in **static in-memory data structures (HashMap)**. Since these are shared across requests, multiple users accessing or modifying the data at the same time can lead to issues like race conditions.

To manage this, the project ensures:
- Shared data is stored in static collections
- Operations are kept simple and controlled
- Proper validation is used before modifying data

In a real-world system, this would be handled using thread-safe collections or database transactions.

#### Example

In this project, rooms are stored in a shared map:

```
public static Map<String, Room> rooms = new HashMap<>();
```

Even though each request creates a new instance of RoomResource, all instances access the same shared rooms map. This ensures data persistence but requires careful handling to avoid inconsistent updates.

JAX-RS uses a per-request lifecycle for resources, which improves safety. However, when using shared in-memory data, developers must carefully manage access to prevent data inconsistency.

---

#### 2. Discovery Endpoint & HATEOAS

The Discovery endpoint (GET /api/v1) provides basic information about the API, such as version details, contact information, and available resources. This helps clients understand how to interact with the API without external documentation.

Hypermedia (HATEOAS) is considered an advanced RESTful concept because it allows clients to navigate the API dynamically using links provided in responses, rather than relying on fixed URLs.

This approach benefits developers because:

- Clients do not need to hardcode endpoints
-  APIs become easier to explore and maintain
-  Changes in endpoints do not break client applications

#### Example
The Discovery endpoint in this project returns:
```
{
  "version": "v1",
  "contact": "admin@smartcampus.com",
  "endpoints": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

A client can use this response to discover available resources instead of manually referring to documentation.

The Discovery endpoint improves usability, and HATEOAS enhances flexibility by allowing clients to dynamically interact with the API through provided links rather than relying on static documentation.

---

### Part 2: Room Management
#### 1. Room Resource Implementation

When designing a REST API, one important decision is whether to return **only IDs** or **full objects** when retrieving a list of resources such as rooms.

Returning only IDs reduces the amount of data sent over the network, which improves performance, especially when dealing with large datasets. However, it increases the workload on the client side because the client must make additional API calls to retrieve full details for each room.

On the other hand, returning full room objects provides all the required information in a single response. This reduces the number of API calls needed by the client and simplifies client-side processing, but it increases the size of the response payload.

In this project, full room objects are returned because the number of rooms is relatively small, and it makes the API easier to use and understand.

#### Example, When calling:
```
curl -X GET http://localhost:8080/api/v1/rooms
```

The API returns full room details:
```
{
  "data": [
    {
      "id": "R1",
      "name": "Library",
      "capacity": 100,
      "sensorIds": ["S1", "S2"]
    }
  ],
  "count": 1,
  "status": 200
}
```

If only IDs were returned, the response would look like:
```
{
  "data": ["R1"],
  "count": 1,
  "status": 200
}
```

In this case, the client would need to make another request such as:
```
GET /api/v1/rooms/R1
```

Returning full objects improves usability and reduces client-side complexity, while returning only IDs is more efficient in terms of bandwidth. In this project, returning full room objects is more suitable due to simplicity and better user experience.


#### 2. Room Deletion & Safety Logic

In REST APIs, the DELETE operation is generally expected to be **idempotent**, meaning that performing the same DELETE request multiple times should result in the same final state of the system.

In this project, the DELETE operation for rooms is implemented with a safety constraint: a room cannot be deleted if it still has sensors assigned to it. This prevents data inconsistency and avoids creating orphan sensor records.

If a client attempts to delete a room that has active sensors, the request is blocked and a **409 Conflict** error is returned. If the room exists and has no sensors, it is successfully deleted.

After a room is deleted, any further DELETE request for the same room will result in a **404 Not Found** response because the resource no longer exists. Even though the response changes, the system state remains the same (the room is still deleted), which satisfies the definition of idempotency.

#### Example
First DELETE request (successful):
```
curl -X DELETE http://localhost:8080/api/v1/rooms/R1
```

#### Response:
```
{
  "message": "Room deleted successfully",
  "status": 200
}
```

Second DELETE request (same request again):
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/R1
```

#### Response:
```
{
  "message": "Room not found",
  "status": 404
}
```

Attempt to delete a room with sensors:
```
curl -X DELETE http://localhost:8080/api/v1/rooms/R2
```

#### Response:
```{
  "message": "Room has active sensors",
  "status": 409
}
```

The DELETE operation in this implementation is idempotent because repeated requests do not change the final system state. The use of validation and proper HTTP status codes ensures safe and predictable behaviour.

---

### Part 3: Sensor Operations & Linking

#### 1. Sensor Resource & Integrity

In this project, the `@Consumes(MediaType.APPLICATION_JSON)` annotation is used in the POST method to specify that the API only accepts requests in JSON format. This ensures that the server can correctly parse and process the incoming request body.

If a client sends data in a different format such as `text/plain` or `application/xml`, JAX-RS will not be able to match the request with the method that expects JSON. As a result, the server will automatically return an HTTP **415 Unsupported Media Type** response. This prevents invalid or incompatible data from being processed by the API.

This behavior improves the reliability and robustness of the API by enforcing a consistent data format.

#### Example
#### Correct request (JSON format):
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

#### Response:
```
{
  "message": "Sensor created successfully",
  "status": 201
}
```

### Incorrect request (wrong format):
```
curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: text/plain" \
-d 'S1, Temperature, ACTIVE'
```

#### Response:
```
{
  "message": "Unsupported Media Type",
  "status": 415
}
```

### Additional Integrity Validation

In addition to format validation, the API also checks whether the roomId provided in the request exists in the system. If the room does not exist, the sensor creation is rejected to maintain data integrity.

#### Example:
```
curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{
  "id": "S2",
  "type": "CO2",
  "status": "ACTIVE",
  "currentValue": 300,
  "roomId": "R99"
}'
```

#### Response:
```
{
  "message": "Room does not exist",
  "status": 422
}
```

The @Consumes(MediaType.APPLICATION_JSON) annotation ensures that only valid JSON requests are processed, while JAX-RS automatically rejects unsupported formats with a 415 error. Combined with additional validation such as checking for valid room references, this ensures strong data integrity and reliability in the API.

---

#### 2. Filtered Retrieval & Search

In this project, filtering of sensors is implemented using `@QueryParam`, which allows clients to pass optional parameters in the URL to refine the results. This approach is flexible because users can choose to apply one or multiple filters without changing the structure of the endpoint.

For example, a client can request all sensors or filter by type, status, or roomId by simply adding query parameters. This makes the API more user-friendly and scalable.

An alternative approach would be to include the filter value in the URL path, such as `/api/v1/sensors/type/CO2`. While this works for fixed queries, it becomes difficult to manage when multiple filters are needed. It would require defining many different endpoints, making the API complex and harder to maintain.

Using query parameters is generally preferred for filtering and searching because:
- It supports optional and multiple filters
- It keeps the API design clean and consistent
- It avoids creating unnecessary endpoints

#### Example
####Using query parameter (recommended approach):
```
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"
```

#### Response:
```
{
  "data": [
    {
      "id": "S2",
      "type": "CO2",
      "status": "ACTIVE",
      "currentValue": 300,
      "roomId": "R1"
    }
  ],
  "count": 1,
  "status": 200
}
```

#### Using multiple filters:
```
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature&status=ACTIVE"
```
This allows combining filters easily without creating new endpoints.

#### Alternative path-based design (less flexible):
```
GET /api/v1/sensors/type/CO2
```

This approach would require additional endpoints for each filter combination, making it less scalable. Using @QueryParam is more suitable for filtering because it provides flexibility, supports multiple conditions, and keeps the API simple and maintainable compared to path-based filtering.

---

### Part 4: Deep Nesting with Sub-Resources
#### 1. The Sub-Resource Locator Pattern

The Sub-Resource Locator pattern is used in JAX-RS to handle nested resources by delegating requests to another class. Instead of handling all endpoints in a single resource class, this pattern allows a parent resource to return a child resource that manages related functionality.

In this project, the `SensorResource` class uses a sub-resource locator to handle sensor readings. When a request is made to `/api/v1/sensors/{id}/readings`, the control is passed to a separate `ReadingResource` class. This keeps the code modular and easier to maintain.

The main advantage of this approach is that it reduces complexity. If all nested endpoints such as `/sensors/{id}/readings/{readingId}` were handled inside one large class, the code would become difficult to manage and understand. By separating concerns into different classes, each resource focuses only on its own responsibility.

#### Example
#### Sub-resource locator in `SensorResource`:

```
@Path("/{id}/readings")
public ReadingResource getReadingResource(@PathParam("id") String id) {
    return new ReadingResource(id);
}
```

This method does not process the request directly. Instead, it returns a new instance of ReadingResource, which handles all operations related to sensor readings.

#### Calling the endpoint:
```
curl -X GET http://localhost:8080/api/v1/sensors/S1/readings
```

This request is handled by the ReadingResource class instead of SensorResource.

#### Comparison with Single Large Controller
#### If all endpoints were defined in one class:
```
@GET
@Path("/sensors/{id}/readings")
public List<SensorReading> getReadings(...) {
    // logic
}
```

Over time, this approach would lead to a very large and complex class with multiple responsibilities, making it harder to debug and maintain.

The Sub-Resource Locator pattern improves code organization by separating responsibilities into smaller classes. It makes the API easier to maintain, scalable, and more aligned with real-world REST API design practices.

---

### 2. Historical Data Management

In this project, historical sensor data is managed using a dedicated `ReadingResource` class. This class handles all operations related to sensor readings for a specific sensor, including retrieving past readings and adding new ones.

#### The API provides:
- `GET /api/v1/sensors/{id}/readings` to fetch the history of readings
- `POST /api/v1/sensors/{id}/readings` to add a new reading

When a new reading is added, it is stored in an in-memory list associated with that sensor. In addition to storing the reading, the API also updates the `currentValue` field of the parent `Sensor` object. This ensures that the latest reading is always reflected in the sensor’s current state.

This side effect is important because it keeps the data consistent. Clients can either fetch the latest value directly from the sensor or view the full history from the readings endpoint.

#### Example
#### Add a new reading:
```
curl -X POST http://localhost:8080/api/v1/sensors/S1/readings \
-H "Content-Type: application/json" \
-d '{
  "id": "READ1",
  "timestamp": 1710000000000,
  "value": 26.5
}'
```

#### Response:
```
{
  "message": "Reading added successfully",
  "status": 201
}
```

#### After this request:
- The reading is added to the history list
- The sensor’s currentValue is updated to 26.5

#### Fetch reading history:
```
curl -X GET http://localhost:8080/api/v1/sensors/S1/readings
```

#### Response:
```
[
  {
    "id": "READ1",
    "timestamp": 1710000000000,
    "value": 26.5
  }
]
```

#### Fetch sensor details:
```
curl -X GET http://localhost:8080/api/v1/sensors?id=S1
```

#### Response (simplified):
```
{
  "data": [
    {
      "id": "S1",
      "type": "Temperature",
      "status": "ACTIVE",
      "currentValue": 26.5,
      "roomId": "R1"
    }
  ],
  "count": 1,
  "status": 200
}
```

The API maintains historical readings while also updating the sensor’s current value after each new reading. This ensures data consistency and allows clients to access both real-time and historical information efficiently.

---

### Part 5: Advanced Error Handling, Exception Mapping & Logging

#### 1. Resource Conflict (409 Conflict)

In this project, a **409 Conflict** status code is used when a client attempts to delete a room that still has sensors assigned to it. This situation represents a conflict with the current state of the system because deleting the room would leave sensors without a valid reference. To handle this, a custom exception called `RoomNotEmptyException` is created. This exception is thrown when the system detects that the room contains active sensors. An Exception Mapper is then used to convert this exception into a structured HTTP response with status code 409. This approach ensures that the API enforces business rules while providing clear feedback to the client.

#### Example
#### Attempt to delete a room with sensors:
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/R1
```

#### Response:
```
{
  "message": "Room has active sensors",
  "status": 409
}
```

#### Implementation (Simplified)
#### Exception thrown in RoomResource:
````
if (!room.getSensorIds().isEmpty()) {
    throw new RoomNotEmptyException("Room has active sensors");
}
````

#### Exception Mapper:
```
@Provider
public class RoomNotEmptyExceptionMapper implements ExceptionMapper<RoomNotEmptyException> {
    @Override
    public Response toResponse(RoomNotEmptyException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 409);
        return Response.status(409).entity(error).build();
    }
}
```

#### Why 409 Conflict?

HTTP 409 is used when the request is valid, but it cannot be completed due to a conflict with the current state of the resource. In this case, the room exists, but it cannot be deleted because sensors are still linked to it. Using a 409 Conflict response ensures that business rules are enforced while providing clear and meaningful feedback to the client. This prevents invalid operations and maintains data integrity in the system.

---

#### 2. Dependency Validation (422 Unprocessable Entity)

In this project, HTTP **422 Unprocessable Entity** is used when a client sends a valid JSON request, but the data inside the request is logically incorrect. A common scenario is when a client tries to create a new sensor with a `roomId` that does not exist in the system. To handle this, a custom exception called `LinkedResourceNotFoundException` is created. This exception is thrown when the API detects that the referenced room is missing. An Exception Mapper then converts this exception into a structured response with status code 422.

This ensures that the API validates dependencies between resources and prevents invalid data from being stored.

#### Example
#### Attempt to create a sensor with a non-existing room:
```
curl -X POST http://localhost:8080/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{
  "id": "S2",
  "type": "CO2",
  "status": "ACTIVE",
  "currentValue": 300,
  "roomId": "R99"
}'
```

#### Response:
```
{
  "message": "Room does not exist",
  "status": 422
}
```

#### Implementation (Simplified)
#### Validation in SensorResource:
```
Room room = RoomResource.rooms.get(sensor.getRoomId());

if (room == null) {
    throw new LinkedResourceNotFoundException("Room does not exist");
}
```

#### Exception Mapper:
```
@Provider
public class LinkedResourceExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 422);
        return Response.status(422).entity(error).build();
    }
}
```

#### Why 422 Instead of 404?

HTTP 404 Not Found is used when the requested resource itself does not exist (for example, requesting /rooms/R99).

However, in this case:
- The request endpoint /sensors is valid
- The JSON body is syntactically correct
- The error is inside the payload (invalid roomId reference)

Therefore, HTTP 422 Unprocessable Entity is more appropriate because the server understands the request but cannot process it due to invalid data. Using HTTP 422 improves the accuracy of error handling by distinguishing between missing resources and invalid data within a request. This makes the API more precise and easier for clients to debug.

---

#### 3. State Constraint (403 Forbidden)

In this project, HTTP **403 Forbidden** is used when a client attempts to perform an operation that is not allowed due to the current state of a resource. Specifically, when a sensor is marked as **MAINTENANCE** or **INACTIVE**, it should not accept new readings. To enforce this rule, a custom exception called `SensorUnavailableException` is created. This exception is thrown when a client tries to add a new reading to a sensor that is not in an active state. An Exception Mapper then converts this exception into a structured response with status code 403. This ensures that the system respects real-world constraints, such as a sensor being temporarily unavailable or disconnected.

#### Example
#### Attempt to add a reading to a sensor in maintenance state:
```
curl -X POST http://localhost:8080/api/v1/sensors/S1/readings \
-H "Content-Type: application/json" \
-d '{
  "id": "READ2",
  "timestamp": 1710000000000,
  "value": 28.0
}'
```

#### Response:
```
{
  "message": "Sensor is under maintenance",
  "status": 403
}
```

#### Validation in ReadingResource:
```
Sensor sensor = SensorResource.sensors.get(sensorId);

if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
    throw new SensorUnavailableException("Sensor is under maintenance");
}

if ("INACTIVE".equalsIgnoreCase(sensor.getStatus())) {
    throw new SensorUnavailableException("Sensor is inactive");
}
```

#### Exception Mapper:
```
@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {
    @Override
    public Response toResponse(SensorUnavailableException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), 403);
        return Response.status(403).entity(error).build();
    }
}
```

#### Why 403 Forbidden?

HTTP 403 is used when:
- The request is valid
- The resource exists
- But the action is not allowed due to current conditions

In this case, the sensor exists, but it cannot accept readings due to its state. Therefore, 403 Forbidden is the most appropriate response. Using HTTP 403 ensures that operations are restricted based on resource state. This helps enforce business rules and provides clear feedback to the client about why the request was denied.

---

#### 4. The Global Safety Net (500 Internal Server Error)

In this project, a global exception handler is implemented using `ExceptionMapper<Throwable>`. This acts as a safety net to catch any unexpected runtime errors such as `NullPointerException` or `IndexOutOfBoundsException`. Instead of allowing the server to return a raw stack trace or a default error page, the global exception mapper intercepts the error and returns a clean and structured JSON response with HTTP status code **500 Internal Server Error**. This ensures that the API remains secure and consistent, even when unexpected errors occur.

#### Example
#### Unexpected error scenario:
```
GET /api/v1/sensors/invalid-id/readings
```

#### Response:
```
{
  "message": "Internal Server Error",
  "status": 500
}
```

#### Global Exception Mapper:
```
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable ex) {
        ErrorResponse error = new ErrorResponse("Internal Server Error", 500);
        return Response.status(500).entity(error).build();
    }
}
````

#### Cybersecurity Risk of Stack Traces
#### Exposing raw Java stack traces to API users is a major security risk. A stack trace can reveal:
- Internal class names (e.g., SensorResource, ReadingResource)
- File paths and package structure
- Method names and application logic
- Server framework details

An attacker can use this information to understand how the system works and identify potential vulnerabilities to exploit. By hiding stack traces and returning a generic message, the API prevents leakage of sensitive internal details. The global exception handler ensures that all unexpected errors are handled safely and consistently. It improves API reliability and protects the system from exposing sensitive internal information.

---

### 5. API Request & Response Logging Filters

In this project, logging is implemented using JAX-RS filters by creating a custom class that implements both `ContainerRequestFilter` and `ContainerResponseFilter`. These filters allow the API to log information about every incoming request and outgoing response in a centralized way. The request filter captures details such as the HTTP method and the requested URI, while the response filter logs the final HTTP status code returned to the client. This helps in monitoring API activity and debugging issues. Using filters ensures that logging is applied to all endpoints automatically without modifying individual resource methods.

#### Example
#### Sample log output:
```
========================================
REQUEST
Method : GET
URI : /api/v1/sensors
Time : 2026-04-10 21:49:37
========================================
RESPONSE
Status : 200 OK
Time : 2026-04-10 21:49:37
```
---

#### Implementation (Simplified)
```
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger logger = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) {
        logger.info("REQUEST: " + requestContext.getMethod() + " " +
                    requestContext.getUriInfo().getPath());
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) {
        logger.info("RESPONSE: " + responseContext.getStatus());
    }
}
```

#### Why Use Filters Instead of Logger in Each Method?

Using JAX-RS filters for logging is more efficient and maintainable compared to adding Logger.info() statements inside every resource method.

#### Advantages of using filters:
- Centralized logging logic in one place
- Automatically applies to all API endpoints
- Reduces code duplication
- Keeps resource classes clean and focused on business logic

If logging was added manually in each method, it would lead to repetitive code and increase maintenance effort. Logging filters provide a clean and centralized way to monitor API activity. They improve maintainability, reduce duplication, and ensure consistent logging across all endpoints.

---

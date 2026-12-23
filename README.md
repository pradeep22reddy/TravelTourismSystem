# Travel & Tourism Management System

## Project Overview

The **Travel & Tourism Management System** is a Java-based desktop application developed using Java Swing and SQLite database. It is designed to simplify the management of travel destinations, hotel accommodations, tour packages, and customer bookings.

The application provides a user-friendly graphical interface that allows travel agencies to organize travel information, manage reservations, maintain customer records, and calculate booking costs efficiently.

## Project Level

**Medium**

## Technologies Used

- **Programming Language:** Java
- **GUI Framework:** Java Swing
- **Database:** SQLite
- **Database Connectivity:** JDBC
- **IDE:** IntelliJ IDEA
- **Build Tool:** Maven
- **JDK Version:** Java 17 or later

## Features

### 1. Dashboard
- Centralized application dashboard.
- Easy navigation between different management modules.
- Separate windows for destinations, hotels, tour packages, and bookings.

### 2. Destination Management
- Add new travel destinations.
- View available destinations.
- Update destination information.
- Delete destination records.
- Store destination names, countries, and descriptions.

### 3. Hotel Management
- Add and manage hotel information.
- Associate hotels with destinations.
- Maintain hotel categories.
- Store hotel prices per night.
- Update and delete hotel records.

### 4. Tour Package Management
- Create customizable tour packages.
- Associate packages with destinations.
- Specify tour duration.
- Set package prices per person.
- Update and delete package information.

### 5. Customer Booking Management
- Register customer booking details.
- Store customer names, phone numbers, and email addresses.
- Select available tour packages.
- Specify the number of travelers.
- Enter travel start dates.
- Automatically calculate total booking costs.
- Confirm and cancel bookings.

### 6. Database Management
- SQLite database integration.
- Automatic database and table creation.
- Persistent storage of application records.
- JDBC-based database operations.

## Project Structure

```text
TravelTourismSystem/
│
├── pom.xml
├── README.md
│
└── src/
    └── main/
        └── java/
            └── com/
                └── travelagency/
                    ├── Main.java
                    ├── Database.java
                    ├── DataWindow.java
                    └── BookingWindow.java
```

## Database Tables

The application uses four SQLite tables:

| Table | Description |
|---|---|
| destinations | Stores destination details |
| hotels | Stores hotel information |
| packages | Stores tour package details |
| bookings | Stores customer reservations |

The database file `travel_agency.db` is automatically created when the application starts.

## Installation and Setup

### Prerequisites

- Java Development Kit (JDK 17 or later).
- IntelliJ IDEA.
- Maven support.
- Basic knowledge of Java and SQL.

### Steps to Run the Project

1. Clone or download the project repository.
2. Extract the project files.
3. Open IntelliJ IDEA.
4. Select **File → Open**.
5. Choose the `TravelTourismSystem` project folder.
6. Wait for Maven to download the required dependencies.
7. Navigate to `Main.java`.
8. Run the application.

### Maven Dependency

The project uses SQLite JDBC:

```xml
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.47.2.0</version>
</dependency>
```

## Application Workflow

1. Launch the application.
2. Access the main dashboard.
3. Manage travel destinations.
4. Add and maintain hotel information.
5. Create and manage tour packages.
6. Register customer bookings.
7. Calculate the total booking amount automatically.
8. View or cancel existing bookings.

## Sample Data

The application automatically inserts sample records when the database is empty.

Example destinations:
- Goa
- Mysuru
- Jaipur

Example tour packages:
- Goa Beach Escape
- Mysuru Heritage Tour
- Jaipur Royal Experience

## Advantages

- Simple and user-friendly graphical interface.
- Centralized travel information management.
- Efficient customer booking management.
- Automatic booking cost calculation.
- Persistent database storage.
- Separate windows for different management operations.
- Reduces manual travel agency record-keeping.

## Future Enhancements

- Hotel room reservation functionality.
- Online payment integration.
- Customer login and administrator authentication.
- Travel itinerary generation.
- Booking invoice generation.
- Destination images and interactive maps.
- Search and filter functionality.
- Booking reports and analytics.

## Conclusion

The Travel & Tourism Management System provides a simple and efficient solution for managing travel agency operations. By integrating Java Swing with SQLite, the application demonstrates desktop GUI development, database connectivity, CRUD operations, and reservation management.

This project is useful for understanding Java application development and practical database integration.

---

**Project Name:** Travel & Tourism Management System

**Developed Using:** Java Swing, JDBC and SQLite

**Project Level:** Medium

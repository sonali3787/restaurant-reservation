# Restaurant Table Reservation System API

## Compatible local setup
- Java 17
- Spring Boot 3.5.5
- Gradle 8.10
- STS / Eclipse Spring Tool Suite
- MySQL 8.x / MySQL Workbench (optional; H2 is the default for immediate run)

## Import into STS
1. Extract the ZIP.
2. STS -> File -> Import -> Gradle -> Existing Gradle Project.
3. Select the `restaurant-reservation` folder.
4. In Gradle settings, use your installed Gradle 8.10 if STS asks.
5. Set the project JDK/compiler to Java 17.
6. Run `RestaurantReservationApplication` as Spring Boot App.

## Run with H2 (no database setup)
The default profile uses an in-memory H2 database, so the application starts without MySQL.

## Run with MySQL Workbench
Create the database once:

```sql
CREATE DATABASE restaurantdb;
```

Edit `src/main/resources/application-mysql.yml` if your MySQL username/password differs.
Then run with profile `mysql`:

```text
spring.profiles.active=mysql
```

In STS: Run As -> Run Configurations -> Spring Boot App -> Arguments -> VM arguments or Program arguments, and add the Spring profile as appropriate. Alternatively set `SPRING_PROFILES_ACTIVE=mysql`.

## APIs
- POST `/api/tables` - create table
- GET `/api/tables` - list tables
- GET `/api/reservations/available-slots?date=2026-08-15` - view available slots
- POST `/api/reservations` - book a table / smart assignment
- GET `/api/reservations/{id}` - view reservation
- DELETE `/api/reservations/{id}` - cancel reservation

## Example: create table
```json
{
  "tableNumber": 1,
  "seatingCapacity": 4,
  "location": "INDOOR"
}
```

## Example: smart booking
If `tableId` is omitted, the service selects the smallest available table whose capacity is at least the guest count.

```json
{
  "date": "2026-08-15",
  "startTime": "19:00",
  "guestCount": 3,
  "customerName": "Rahul",
  "customerPhone": "9876543210",
  "specialRequest": "Window seat"
}
```

## Important assumptions
- Reservation slots are fixed and configured in `application.yml`.
- Each reservation occupies one configured slot (60 minutes).
- A table cannot be double-booked for overlapping reservations.
- Guest count cannot exceed table capacity.
- Cancellation is allowed only before the configured cancellation window (default 120 minutes).
- Smart assignment chooses the smallest suitable available table.

## Project structure
Controller -> Service -> Repository -> JPA Entity

DTOs are used for API contracts, and a global exception handler provides consistent error responses.

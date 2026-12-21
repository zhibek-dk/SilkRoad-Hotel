# SilkRoad Hotel

[GitHub repository](https://github.com/zhibek-dk/SilkRoad-Hotel)

SilkRoad Hotel is a Spring Boot reservation system for hotel guests and reception staff. A guest can search by date, party size and room type, add services and receive a confirmation number. The total is in USD and payable at reception. The system records pending and cancelled payments. It does not collect card details.

The homepage opens in guest mode. **Admin login** in the upper-right corner opens a protected reception dashboard. Staff can search reservations, filter arrivals, cancel stays, add and edit rooms, update housekeeping and remove rooms without reservation history.

## Build and run

Install JDK 25, Maven 3.9.9 or later and PostgreSQL 16. Check that `mvn -v` reports Java 25. Clone the repository and open its root folder.

```sh
git clone https://github.com/zhibek-dk/SilkRoad-Hotel.git
cd SilkRoad-Hotel
```

Create a database once in pgAdmin or psql using a PostgreSQL role with database creation privileges.

```sql
CREATE DATABASE hotel_db;
```

The application role needs permission to create a schema and tables in this database. Set the following environment variables in your terminal or in IntelliJ under Run → Edit Configurations → DemoApplication. Keep passwords out of Git.

| Variable | Value |
|---|---|
| DB_PASSWORD | Required password for your PostgreSQL role |
| HOTEL_ADMIN_PASSWORD | Required password you choose for the admin account |
| DB_USER | PostgreSQL role, defaults to postgres |
| DB_URL | Defaults to jdbc:postgresql://localhost:5432/hotel_db |
| TEST_DB_URL | Separate test database, defaults to jdbc:postgresql://localhost:5432/hotel_test |

For example, in Windows PowerShell use the following commands with your own values.

```powershell
$env:DB_PASSWORD = "your-local-database-password"
$env:HOTEL_ADMIN_PASSWORD = "choose-a-private-admin-password"
mvn spring-boot:run
```

Open [SilkRoad Hotel](http://localhost:8082/) on the same computer. Sign in as **admin** with the password you chose. The app listens on loopback for local demonstrations. Stop it with Ctrl+C.

Spring reads [application.properties](src/main/resources/application.properties) and runs [schema.sql](src/main/resources/schema.sql) followed by [data.sql](src/main/resources/data.sql). The application uses the PostgreSQL schema `silkroad`. A fresh inventory starts with six rooms. The setup marker prevents subsequent restarts from recreating rooms that staff have deleted. The seed script also provides airport pickup, late checkout and a welcome basket.

## Project structure

- `model` contains HotelRoom, StandartRoom, DeluxeRoom, SuiteRoom, Guest, Reservation, Payment, Extra and Receptionist. HotelRoom implements Bookable and Cleanable.
- `service` contains the RoomCrud interface, HotelRoomService, HotelService and ReservationService. Services use constructor injection and JdbcTemplate with parameterized SQL. HotelException carries validation errors.
- `controller` contains HotelRoomController for REST requests and SecurityConfig for form login and staff authorization.
- `src/main/resources/static` contains separate HTML, CSS, JavaScript and image files. The browser calls the API with fetch.

A room can have many reservations. Reservations and extras are linked through the reservation_extras table. A booking transaction locks the room, checks dates and capacity, calculates the total and writes the guest, reservation, payment and selected extras together. Checkout day is available for another arrival. Marking a room dirty or closing it blocks new bookings without cancelling existing reservations.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| GET | / or /index.html | Guest homepage |
| GET | /booking.html | Availability and reservation form |
| GET | /reservations or /reservations.html | Redirect to booking |
| GET | /login or /login.html | Staff sign-in |
| POST | /login | Submit username, password and CSRF token |
| POST | /logout | End the session |
| GET | /api/token | CSRF token for current session |
| GET | /api/rooms?arrival=2030-05-10&departure=2030-05-12&party=2 | Available rooms for the requested stay |
| GET | /api/extras | Optional services and prices |
| POST | /api/bookings | Create a reservation |

### Admin only

| Method | Path | Purpose |
|---|---|---|
| GET | /admin.html | Reception dashboard |
| GET | /api/admin/bookings | Guest and reservation details |
| PUT | /api/admin/bookings/{id}/cancel | Cancel a reservation |
| GET | /rooms | List rooms |
| GET | /rooms/{roomNumber} | Find a room |
| POST | /rooms | Create a room |
| PUT | /rooms/{roomNumber} | Update floor, capacity, rate and availability |
| PUT | /rooms/{roomNumber}/clean?clean=true | Mark clean or use false for dirty |
| DELETE | /rooms/{roomNumber} | Remove a room without reservations |

For JSON writes, obtain /api/token and send it as X-CSRF-TOKEN with the same session cookie. Refresh the token after login. The website handles these steps automatically.

Example booking for a future date

```json
{"name":"Alex Kim","phone":"5551234567","number":101,"party":2,"arrival":"2030-05-10","departure":"2030-05-12","extras":[]}
```

## Verification

Create a separate empty database called hotel_test for tests. Run `mvn test` or `mvn package` with the database credentials set. Tests insert their own room fixtures and roll back each transaction. Keep TEST_DB_URL separate from the application database.

For a manual check, reserve room 101 for two nights with airport pickup. With the initial rates the total is $285. Search again for the same dates, cancel the booking from reception, then repeat the search. Mark the room dirty and clean to see how housekeeping affects availability.
## Website assets

The homepage is index.html. The desktop homepage, booking and admin pages share style.css. Copy the complete static folder including images to src/main/resources. All photographs are local illustrations from Unsplash. They do not represent verified facilities or specific rooms. Update the photographs and descriptions before publishing for a real property.

- https://images.unsplash.com/photo-1611892440504-42a792e24d32
- https://images.unsplash.com/photo-1564501049412-61c2a3083791
- https://images.unsplash.com/photo-1578683010236-d716f9a3f461
- https://images.unsplash.com/photo-1566665797739-1674de7a421a

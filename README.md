Private Bus Tracker

About the Project

Private Bus Tracker is a web-based application developed to make private bus information easily accessible to passengers.

Passengers can search for buses, view their routes, check bus stops and see the scheduled arrival time at each stop. They can also check whether a bus is running on a particular day.

The application has three main modules: Admin, Bus and Passenger.

Main Features

1. Admin
- Add and manage buses.
- Create and manage routes.
- Add bus stops to routes.
- Set scheduled arrival times for each stop.
- Create and manage bus schedules.
- Create bus login accounts.

2. Bus
- Login using the bus account.
- View the bus's own schedules.
- Update daily bus availability.
- Set the status as RUNNING or NOT_RUNNING.

3. Passenger
- Search for buses by route.
- View bus details.
- View all stops along the route.
- Check scheduled arrival times.
- Check the daily bus running status.

Technologies Used

- Java
- Spring Boot
- Spring Data JPA
- Spring Security
- JWT Authentication
- MySQL
- HTML
- CSS
- JavaScript
- Maven
- Eclipse IDE

How It Works?

1. The Admin adds buses, routes, stops and schedules.
2. Each bus has its own login account.
3. The Bus account updates its daily availability.
4. Passengers search for buses and view their route details and scheduled timings.

Note: This application displays scheduled bus timings and does not use GPS-based live tracking.

How to Run the Project?

1. Clone or download this repository.
2. Import the project into Eclipse as an Existing Maven Project.
3. Create a MySQL database named `private_bus_tracker`.
4. Configure the database details in `application.properties`.
5. Update the Maven project.
6. Run `PrivateBusTrackerApplication.java`.
7. Open the frontend page in your browser.

Project Details

Project Name: Private Bus Tracker

Project Type: Java Full-Stack Web Application

Developed Using: Spring Boot and MySQL

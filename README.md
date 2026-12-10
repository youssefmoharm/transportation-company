# Transportation Company System

[![CI](https://github.com/youssefmoharm/transportation-company/actions/workflows/ci.yml/badge.svg)](https://github.com/youssefmoharm/transportation-company/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17%2B-orange)

A Java console application for a small bus and limousine company with three kinds of users. Passengers book seats, managers create and remove trips and assign drivers, and drivers see the trips assigned to them. Data is kept in plain text files, so the project shows file I/O, inheritance (`User` to `Passenger`, `Employee` to `Manager` and `Driver`) and enums (`Vehicle`).

The full write-up is in [`Transportation Company report1.pdf`](Transportation%20Company%20report1.pdf).

## Features

| Role | Can do |
|---|---|
| Passenger | Register, browse trips, book a seat (available seats go down), view and delete bookings |
| Manager | Add trips (source, destination, type, price, stops, vehicle, seats, driver), delete trips, view reports |
| Driver | See assigned trips |

Security and robustness:

- New passwords are stored as a **salted SHA-256 hash** (`sha256$salt$hash`), never as plain text.
- Usernames are unique across all roles, and IDs (`P0042`, `E0911`) are checked for uniqueness.
- Fields are validated so a `:` can't corrupt the data files, and bad numeric input asks again instead of crashing.

## Getting started

Requires Java 17 or newer. Run from the repository folder, because the data files are read from the current directory.

```bash
git clone https://github.com/youssefmoharm/transportation-company.git
cd transportation-company
javac -d out *.java
java -cp out TransportationCompanySystem
```

**Demo accounts** (password `1234`): driver `ahmed`, manager `adel`, passenger `Youssef`. They are sample data only.

## Running the tests

The tests write data files, so run them from an empty folder:

```bash
javac -d out *.java test/*.java
cd "$(mktemp -d)" && java -ea -cp /path/to/transportation-company/out TransportationSystemTest
```

The 26 checks cover hashing, registration (duplicates, short passwords, bad input), logins for each role, unique IDs, and saving and booking trips. GitHub Actions runs them on Java 17 and 21.

## Data files

All files are colon-separated, one record per line.

| File | Format |
|---|---|
| `passenger_credentials.txt` | `username:password:id` |
| `manager.txt`, `Driver.txt` | `username:password:id:role` |
| `trip details.txt` | `tripId:source:destination:type:price:stops:vehicle:seats:driver:driverId` |
| `passtrips.txt` | `username:tripId:date:source:destination:type` |

## Project structure

| File | Purpose |
|---|---|
| `TransportationCompanySystem.java` | Main program: menus, registration, login, booking, trip management |
| `User.java`, `Passenger.java`, `Employee.java`, `Manager.java`, `Driver.java` | User hierarchy |
| `Trip.java`, `Vehicle.java` | Trip model and vehicle types (Limousine, Bus, Minibus) |
| `Credentials.java` | Password hashing, field validation, uniqueness checks |
| `ConsoleInput.java` | Validated console input |
| `LoginPage.java`, `registration.java`, `MainFrame.java`, `WelcomePage.java` | Early Swing prototypes (not wired into the main program) |
| `test/TransportationSystemTest.java` | Unit checks |

## Limitations

- Text files are not safe for several users at once. A real system would use a database.
- The sample accounts are still stored in plain text so the demo works.

## Author

Youssef Moharm, [GitHub](https://github.com/youssefmoharm)

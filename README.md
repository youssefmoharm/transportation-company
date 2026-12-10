# transportation-company
A reliable transportation company offering efficient and safe travel solutions. We provide a range of services including local and long-distance transportation, logistics, and delivery. Our fleet is equipped with modern vehicles and driven by experienced professionals, ensuring timely and secure transportation for both individuals and businesses.

[![CI](https://github.com/youssefmoharm/transportation-company/actions/workflows/ci.yml/badge.svg)](https://github.com/youssefmoharm/transportation-company/actions/workflows/ci.yml)

## Run it

Requires Java 17 or newer. Run from the repository folder, because the data files (`*.txt`) are read from the current directory.

```bash
javac -d out *.java
java -cp out TransportationCompanySystem
```

Demo accounts from the sample data (password `1234`): driver `ahmed`, manager `adel`, passenger `Youssef`.

## Roles

| Role | Can do |
|---|---|
| Passenger | Book a seat on a trip, view bookings, delete a booking |
| Manager | Add trips (with a registered driver), delete trips, view reports |
| Driver | See assigned trips |

## Data files

Colon-separated text files: `passenger_credentials.txt`, `manager.txt`, `Driver.txt`, `trip details.txt` and `passtrips.txt`. New accounts store a **salted SHA-256 hash** (`sha256$salt$hash`), never the plain password. The sample accounts above are still plain text so the demo works; they are not real credentials.

## Test it

```bash
javac -d out *.java test/*.java
cd "$(mktemp -d)" && java -ea -cp /path/to/repo/out TransportationSystemTest
```

The 26 checks cover hashing, registration (duplicates, short passwords, bad input), logins for each role, unique IDs, and saving and booking trips. CI runs them on Java 17 and 21.

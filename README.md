# parking-management

A console application that runs a single parking lot with a fixed number of
slots. Cars are parked in the nearest free slot, leave by registration
number, and can be looked up by registration or by colour. It is a take on
the classic "parking lot" design kata, written in plain Java with no runtime
dependencies.

## The problem

A parking lot has `n` slots numbered `1..n`, with slot 1 nearest the entrance.

- When a car arrives, it gets the **lowest-numbered free slot**. If every
  slot is taken, the car is turned away.
- When a car leaves, its slot becomes free and is handed to the next arrival
  ahead of any higher-numbered slot.
- The attendant can list the lot, find which slot a car is in, and list the
  cars (or slots) holding cars of a given colour.

Registration numbers and colours are case-insensitive: input is stored in
lower case.

## Commands

On start-up the program asks for the number of slots, then shows a numbered
menu and reads one choice at a time:

| Choice | Action | Further input | Output |
|---|---|---|---|
| `1` | Park a car | registration, colour | The car and its assigned slot, or `Sorry, parking lot is full` (in which case no registration is asked for) |
| `2` | Car leaves | registration | `Leave <slot>`, or an error if the car is not found or the lot is empty |
| `3` | Lot status | none | Every parked car by slot, then each empty slot |
| `4` | Find a car's slot | registration | `Car is parked in slot number <slot>` |
| `5` | Registrations by colour | colour | Every parked car of that colour |
| `6` | Slots by colour | colour | Every slot holding a car of that colour |
| `7` | Exit | none | none |

Each value is read as a single whitespace-separated token, so registrations
and colours cannot contain spaces. A non-numeric menu choice ends the
program; an out-of-range number prints `Please enter a valid number` and
shows the menu again. The program also exits cleanly when its input ends.

## Example session

Input (`session.txt`), one value per line: a 3-slot lot, three cars park, a
fourth is turned away, one car leaves, then each query runs once.

```
3
1
KA-01-HH-1234
White
1
KA-01-BB-0001
Black
1
KA-01-HH-9999
White
1
2
KA-01-BB-0001
3
4
KA-01-HH-9999
5
white
6
white
4
MH-04-AY-1111
7
```

Output of `java -jar target/parking-management-1.0.0.jar < session.txt`.
The seven-line menu (`Enter 1 to park your car` ... `Enter 7 to Exit`) is
printed after every `....` separator; it is left out here for brevity.

```
Enter the number of parking lots
Successfully created 3 parking lots
.................................
Enter car number:
Enter car colour:
ParkedCar:
Car Number=ka-01-hh-1234
Car Colour=white
Slot Number=1
.................................
Enter car number:
Enter car colour:
ParkedCar:
Car Number=ka-01-bb-0001
Car Colour=black
Slot Number=2
.................................
Enter car number:
Enter car colour:
ParkedCar:
Car Number=ka-01-hh-9999
Car Colour=white
Slot Number=3
.................................
Sorry, parking lot is full
.................................
Enter the car Number:
Leave 2
.................................
Parking lot status..............................
Slot No. Car Number    Colour
1        ka-01-hh-1234    white
3        ka-01-hh-9999    white
Slot number 2 is empty
.................................
Enter car number
Car is parked in slot number 3
.................................
Enter car colour
Cars with colour white are 
ka-01-hh-1234
ka-01-hh-9999
.................................
Enter car colour
Slots with Cars colour white are 
1
3
.................................
Enter car number
No Car with this number was found in parking lot
.................................
```

## Design

| Class | Responsibility |
|---|---|
| `ParkingManagement` | Entry point. Reads the lot size, shows the menu, reads choices from a single shared `Scanner`, dispatches to the service and prints any error messages. |
| `service.ParkingManagementService` | The parking lot itself. Keeps the parked cars in a list plus a `boolean[]` of occupied slots, picks the lowest free slot, and implements park, leave, status and the lookups by registration and colour. |
| `model.ParkedCars` | A parked car: registration, colour and slot number. |
| `exception.ParkingSlotFullException` | Thrown when a car arrives at a full lot. |
| `exception.ParkingLotEmptyException` | Thrown when a car leaves an empty lot. |
| `exception.CarNotFoundException` | Thrown when a registration or colour matches no parked car. |

Finding a free slot is a linear scan of the occupancy array, which is fine
for a lot of this size. The service writes its results to standard output
rather than returning them, which is why most tests assert on state or on
which exception is thrown.

## Build, test and run

Requires JDK 17 or newer and Maven 3.6.3 or newer.

```bash
mvn verify                                          # compile, run the JUnit 5 tests, build the jar
java -jar target/parking-management-1.0.0.jar       # interactive
java -jar target/parking-management-1.0.0.jar < session.txt   # scripted, input from a file
```

The program reads from standard input only; it takes no command-line
arguments.

## Project layout

```
.
├── pom.xml
├── LICENSE
└── src
    ├── main/java/com/parkingmanagement
    │   ├── ParkingManagement.java            console entry point and menu loop
    │   ├── exception/                        the three domain exceptions
    │   ├── model/ParkedCars.java             parked-car value object
    │   └── service/ParkingManagementService.java   slot allocation and queries
    └── test/java/com/parkingmanagement
        ├── ParkingManagementTest.java        lot sizing and a full piped session
        └── service
            ├── ParkingManagementServiceTest.java   service operations and error cases
            └── RegistrationTest.java               parking via input, full lot, slot reuse
```

## License

[MIT](LICENSE)

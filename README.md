# parking-management

<picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg"><img src=".github/assets/banner-light.svg" width="100%" alt="A parking lot with eight numbered slots. Slots 1, 3, 4 and 5 are taken, so the arriving car is sent to slot 2, the lowest free one."></picture>

A console parking-lot manager in plain Java: cars take the nearest free slot, leave by registration number, and can be looked up by registration or colour.

Java 17 · Maven · JUnit 5 · MIT license

I wrote this in 2020 as my take on the classic "parking lot" design kata, the kind of exercise that shows up as a take-home or a first-round coding task. In 2026 I came back to it: moved it to a standard Maven layout on Java 17, fixed how it reads piped input, documented every class and gave each test a name that says what it proves. The overall shape is still the 2020 one, but each lot now keeps its own state instead of sharing static fields, and duplicate registrations are turned away. The "Known limitations" section below is where I'd take it next.

## The problem

A lot has `n` slots numbered `1..n`, with slot 1 nearest the entrance.

- An arriving car gets the **lowest-numbered free slot**. If every slot is taken, the car is turned away.
- When a car leaves, its slot is free again and goes to the next arrival ahead of any higher-numbered slot.
- The attendant can list the lot, find which slot a car is in, and list the cars (or the slots) holding cars of a given colour.

Registration numbers and colours are case-insensitive, since input is stored in lower case.

## Commands

On start-up the program asks for the number of slots, then shows a numbered menu and reads one choice at a time:

| Choice | Action | Asks for | Prints |
| --- | --- | --- | --- |
| `1` | Park a car | registration, colour | The car and its slot, or `Sorry, parking lot is full` (and then doesn't ask for a registration). A registration that is already in the lot gets `Car with this number is already parked`, before the colour is asked for |
| `2` | Car leaves | registration | `Leave <slot>`, or an error if the car isn't there or the lot is empty |
| `3` | Lot status | nothing | Every parked car by slot number, then each empty slot |
| `4` | Find a car's slot | registration | `Car is parked in slot number <slot>` |
| `5` | Registrations by colour | colour | Every parked car of that colour |
| `6` | Slots by colour | colour | Every slot holding a car of that colour |
| `7` | Exit | nothing | nothing |

Each value is read as one whitespace-separated token, so registrations and colours can't contain spaces. A non-numeric or out-of-range menu choice prints an error and shows the menu again. The program exits cleanly when its input runs out.

## Example session

A 3-slot lot: three cars park (one of them tries to park twice), a fourth is turned away, one car leaves, then each query runs, and a mistyped menu choice is asked for again. Save this as `session.txt`, one value per line:

```text
3
1
KA-01-HH-1234
White
1
KA-01-HH-1234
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
exit
7
```

Then run `java -jar target/parking-management-1.0.0.jar < session.txt`. The seven-line menu (`Enter 1 to park your car` ... `Enter 7 to Exit`) prints after every `....` separator, so I've cut it from the output below:

```text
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
Car with this number is already parked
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
Please Enter a valid number
.................................
```

## How it works

```mermaid
classDiagram
    class ParkingManagement {
        +main(args)
        -run(Scanner, ParkingManagementService)
    }
    class ParkingManagementService {
        ~List~ParkedCars~ parkingList
        ~boolean[] parkingStatus
        +registration()
        +getSlot() int
        +pickUp(String carNum)
        +parkingStatus()
        +getSlotByCarNumber(String)
        +getCarsByColour(String)
        +getSlotsByCarColour(String)
    }
    class ParkedCars {
        -String numberPlate
        -String carColour
        -int slotNumber
    }
    class ParkingSlotFullException
    class DuplicateCarException
    class ParkingLotEmptyException
    class CarNotFoundException
    ParkingManagement --> ParkingManagementService : one shared Scanner
    ParkingManagementService "1" o-- "0..n" ParkedCars
    ParkingManagementService ..> ParkingSlotFullException : throws
    ParkingManagementService ..> DuplicateCarException : throws
    ParkingManagementService ..> ParkingLotEmptyException : throws
    ParkingManagementService ..> CarNotFoundException : throws
```

`ParkingManagement` is the console front end. It reads the lot size, runs the menu loop and catches the service's checked exceptions, printing their message so one failed command never ends the session.

`ParkingManagementService` is the lot itself. Each instance is its own lot. It keeps the parked cars in a list and a `boolean[]` of which slots are taken. Parking scans that array from slot 1 and takes the first free index, which is what makes "lowest free slot first" fall out naturally, and is plenty fast for a lot this size. Leaving a car removes it from the list and clears its flag, so that slot is the first one the next scan finds.

`ParkedCars` is a plain value object (registration, colour, slot), and the four exceptions cover a full lot, a car that is already parked, an empty lot and a registration or colour that matches nothing.

### Design notes

- **One `Scanner` for everything.** The entry point creates a single `Scanner` over `System.in` and passes it to the service. Two readers on the same stream each buffer ahead, which silently swallowed input when it was piped. Sharing one fixed that.
- **Errors as checked exceptions.** The service throws, the front end decides how to show it. That keeps the wording of user-facing messages in one place.
- **Output goes straight to stdout.** The service prints results instead of returning them. It's simple for a console app, but it's also why most tests assert on state or on which exception was thrown, not on what was printed.

## Getting started

You need JDK 17+ and Maven 3.6.3+.

1. Build the jar and run the tests:

   ```bash
   mvn verify
   ```

2. Run it interactively:

   ```bash
   java -jar target/parking-management-1.0.0.jar
   ```

3. Or script a whole session from a file (like the one above):

   ```bash
   java -jar target/parking-management-1.0.0.jar < session.txt
   ```

The program reads from standard input only and takes no command-line arguments.

## Testing

There are 28 JUnit 5 tests across three classes, and each one has a `@DisplayName` that reads as a sentence, so the test report doubles as a spec.

| Test class | Tests | What it covers |
| --- | ---: | --- |
| `ParkingManagementTest` | 5 | Lot size validation (non-numeric, negative, zero), end of input at the prompt, a full piped session from start to finish, and sessions that carry on after a duplicate car or a mistyped menu choice |
| `service.ParkingManagementServiceTest` | 16 | Each service operation and its error cases: full lot, empty lot, unknown registration, unknown colour, slot bookkeeping, status order, and that two lots share nothing |
| `service.RegistrationTest` | 7 | Parking through real input: lowest-slot order and lower-casing, a full lot, a duplicate registration, a car coming back, reuse of a freed slot, input ending mid-registration, the last car leaving |

```bash
mvn test
```

## Project structure

```text
.
├── pom.xml
└── src
    ├── main/java/com/parkingmanagement
    │   ├── ParkingManagement.java          # console entry point and menu loop
    │   ├── exception/                      # the four domain exceptions
    │   ├── model/ParkedCars.java           # parked-car value object
    │   └── service/ParkingManagementService.java   # slot allocation and queries
    └── test/java/com/parkingmanagement
        ├── ParkingManagementTest.java
        └── service/                        # service and registration tests
```

## Known limitations

- The service prints its results instead of returning them. Splitting the two is where I'd take it next.
- The colour queries list cars in the order they arrived, not by slot number.
- Nothing is saved. The lot is gone when the program exits.
- It isn't thread-safe, which is fine for a single attendant at a console.

## License

[MIT](LICENSE)

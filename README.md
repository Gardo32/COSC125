# COSC125 - AUBH Movie Night Management System

A bilingual (English/Arabic) Java console application for managing movies, theaters, screening sessions, attendees, and ticket bookings. It demonstrates object-oriented programming and data structures including hash maps, linked lists, priority queues, and tree sets. Application data is stored as UTF-8 text files in `data/`.

## Project team

| Name | Student ID |
| --- | --- |
| Mohammed Aldaqaq | F2500361 |
| Ahmed Hasan | F2500162 |
| Ali Alekri | F2500048 |
| Muhana Aldoseri | F2400168 |

## Requirements

- JDK 11 or later (a JDK is required to compile the source files).
- A terminal or command prompt. Use a UTF-8-capable terminal for Arabic text.

Check that Java is installed:

```sh
java -version
javac -version
```

## Build and launch

Run these commands from the project root, where the `.java` files are located:

```sh
mkdir -p bin
javac -encoding UTF-8 -d bin *.java
java -cp bin Main
```

On Windows Command Prompt, create the output folder with `mkdir bin` instead of `mkdir -p bin`. Run the compile and launch commands from the same project root so the application can find the `data/` folder.

On startup, the application loads the saved dataset when all five data files are present. Otherwise, it initializes the bilingual sample dataset and saves it under `data/`:

- `movies.txt`
- `theaters.txt`
- `attendees.txt`
- `sessions.txt`
- `bookings.txt`

Keep these files together and make a backup before manually editing or removing them.

## Using the application

The main menu is available in English and Arabic. Enter the number for the action you want:

1. **Help** — display usage notes and booking rules.
2. **Manage movies** — list, add, edit, or delete movies, including English and Arabic titles.
3. **Manage theaters** — list and maintain theater rooms and capacities.
4. **Manage screening sessions** — create and maintain sessions using existing movie and theater IDs.
5. **Manage attendees** — maintain regular or VIP attendees.
6. **Create a booking** — select an attendee and screening session. A booking is confirmed with a seat when available; otherwise it is placed on the waitlist.
7. **Edit or cancel a booking** — list bookings, change a confirmed seat, transfer a booking, or cancel it. A freed seat is offered to the highest-priority waitlisted booking.
8. **Search** — find movies by English or Arabic title, or bookings by ID.
9. **Reports** — view system totals and ticket revenue.
10. **Save, reload, or exit** — manage persistence and choose how to leave the application.

A useful setup order is to add or review movies, theaters, and attendees before creating screening sessions and bookings. Sessions require existing movie and theater IDs, and bookings require existing attendee and session IDs.

### Booking and waitlist rules

- Regular attendees pay the base ticket price. VIP attendees receive a snack combo and pay the VIP surcharge.
- When a session is full, bookings are waitlisted in this order: VIP first, then earlier booking time, then FIFO for equal times.
- Cancelling a confirmed booking frees its seat and automatically promotes the next eligible waitlisted booking.

### Saving and exiting

From the main menu, choose **10**:

- **1 — Save Data Now** to write the current data to `data/`.
- **2 — Reload Data from Disk** to discard unsaved in-memory changes and load the saved files.
- **3 — Save & Exit** to save changes and quit.
- **4 — Exit Without Saving** to quit without writing current changes.

## Project files

Java source files are in the repository root. `Main.java` starts the application, `MenuUI.java` provides the console menus, `CinemaSystem.java` manages application operations, and `FileManager.java` loads and saves the data files. See [`Implementation_and_Testing.md`](Implementation_and_Testing.md) for implementation and testing details.
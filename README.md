# COSC125 - AUBH Movie Night Management System

Console application (Java) for managing movies, theaters, screening sessions, attendees and bookings, with English and Arabic support. Data is saved in the `data/` folder as UTF-8 text files.

Run `Main.java` to start the program.

## Code Explanation

### Main

Entry point for the AUBH Movie Night Management System (COSC 125). Run directly from Main.java with UTF-8 enabled for Arabic and English support.


### MenuUI

Bilingual (English / Arabic) console menu interface using UTF-8 input and output streams. Validates all user inputs with try-catch so invalid input never crashes the program.

- `public void start()`: Starts the main menu loop.

### CinemaSystem

Core management class storing all 5 entity collections in HashMaps for O(1) average lookup. Handles CRUD, referential integrity, theater capacity rules, bookings, waitlist promotion, bilingual movie search, and reporting.

- `public void clearAll()`: Clears all data structures before reloading from files.
- `public String generateNextBookingId()`: Generates the next available booking ID (e.g., BKG-008).
- `public void addMovie(Movie movie)`: Adds a movie if its ID is unique. Time Complexity: O(1) HashMap lookup and put.
- `public void editMovie(String movieId, String titleEn, String titleAr, String genre, int duration)`: Edits an existing movie. Time Complexity: O(1) HashMap lookup.
- `public void deleteMovie(String movieId)`: Deletes a movie only if no screening session uses it. Time Complexity: O(S) dependency check + O(1) removal.
- `public void addTheater(Theater theater)`: Adds a theater if its ID is unique. Time Complexity: O(1) HashMap lookup and put.
- `public List<Booking> editTheater(String theaterId, String newName, int newCapacity)`: Edits a theater while ensuring capacity never drops below confirmed bookings in any session. Returns any waitlisted bookings promoted if capacity increased. Time Complexity: O(S + C log C)
- `public void deleteTheater(String theaterId)`: Deletes a theater only if no screening session uses it. Time Complexity: O(S) dependency check + O(1) removal.
- `public ScreeningSession addSession(String sessionId, String movieId, String theaterId, String dateTime)`: Adds a screening session linking an existing movie and theater. Time Complexity: O(1) HashMap lookups + O(C log C) seat initialization.
- `public List<Booking> editSession(String sessionId, String newMovieId, String newTheaterId, String newDateTime)`: Edits a session's movie, theater, and date/time. Checks that the new theater can fit existing confirmed bookings.
- `public void deleteSession(String sessionId)`: Deletes a session if it has no active (CONFIRMED or WAITLISTED) bookings. Time Complexity: O(B)
- `public void addAttendee(Attendee attendee)`: Adds a Regular or VIP attendee if the ID is unique. Time Complexity: O(1) HashMap lookup and put.
- `public Attendee editAttendee(String attendeeId, String nameEn, String nameAr, ...)`: Edits an attendee's details (and supports switching between Regular and VIP). If VIP status changes, any waitlisted bookings are re-inserted to update heap priority.
- `public void deleteAttendee(String attendeeId)`: Deletes an attendee if they have no active (CONFIRMED or WAITLISTED) bookings. Time Complexity: O(B)
- `public Booking createBooking(String bookingId, String attendeeId, String sessionId)`: Creates a booking using the current system time. - If seats remain: CONFIRMED, lowest seat assigned, appended to LinkedList in O(1). - If full: WAITLISTED, offered to PriorityQueue in O(log w).
- `public Booking createBooking(String bookingId, String attendeeId, String sessionId, long timestamp)`: Creates a booking with a specific timestamp (helpful for seed data and testing).
- `public Booking cancelBooking(String bookingId)`: Cancels a booking in O(1) HashMap lookup. - If CONFIRMED: frees seat, removes from LinkedList O(n), polls highest-priority waitlisted booking O(log w), and promotes it into the freed seat. - If WAITLISTED: removes from waitlist and marks CANCELLED. @return the promoted Booking if someone was promoted from the waitlist, or null otherwise.
- `public void changeBookingSeat(String bookingId, String newSeat)`: Changes the seat of a CONFIRMED booking to another available seat in the same session. Time Complexity: O(1) HashMap lookup + O(log C) TreeSet operations.
- `public Booking transferBookingSession(String bookingId, String newSessionId)`: Transfers an active booking to another screening session. If it held a confirmed seat in the old session, promotes the next waitlisted booking there. @return the booking promoted in the old session, or null if none.
- `public void restoreBooking(String bookingId, String attendeeId, String sessionId, ...)`: Restores a saved booking during file loading without changing its original fields.
- `public List<Movie> searchMoviesByTitle(String query)`: Searches movies by English or Arabic title substring (case-insensitive). Time Complexity: O(M * L) where M is number of movies and L is title length.
- `public Booking searchBookingById(String bookingId)`: Searches for a booking by its ID. Time Complexity: O(1) average-case HashMap lookup.
- `public int getTotalConfirmedBookings()`: Counts all CONFIRMED bookings across the system. Time Complexity: O(B)
- `public int getTotalWaitlistSize()`: Counts all WAITLISTED bookings across the system. Time Complexity: O(B)
- `public int getTotalCancelledBookings()`: Counts all CANCELLED bookings across the system. Time Complexity: O(B)
- `public int getTotalSeatsRemaining()`: Sums remaining seats across all screening sessions. Time Complexity: O(S)
- `public int getTotalCapacity()`: Sums total seating capacity across all screening sessions. Time Complexity: O(S)
- `public double getTotalTicketRevenue()`: Computes total ticket revenue from all CONFIRMED bookings. Time Complexity: O(B)
- `public double getSessionRevenue(ScreeningSession session)`: Computes confirmed ticket revenue for a single session. Time Complexity: O(n) where n is confirmed bookings in the session.

### FileManager

Handles UTF-8 file saving and dependency-ordered loading in the "data/" folder. Uses pipe (|) delimiters with simple % escaping so Arabic text and "|" never corrupt files.

- `public boolean loadOrSeed(CinemaSystem system) throws IOException`: Loads data from disk if all 5 files exist; otherwise loads sample seed data and saves it. @return true if loaded from existing files, false if initialized with seed data
- `public boolean allFilesExist()`: Checks if all 5 persistence files exist.
- `public void saveAll(CinemaSystem system) throws IOException`: Saves all 5 collections to UTF-8 text files inside data/.
- `public void loadAll(CinemaSystem system) throws IOException`: Loads all 5 collections in strict dependency order: 1. Movies, Theaters, Attendees 2. Screening Sessions (links Movie and Theater by ID) 3. Bookings (links Attendee and Session by ID and restores seats/waitlists)
- `public void loadSeedData(CinemaSystem system)`: Populates realistic English & Arabic seed data so the program runs immediately out of the box. SES-01 (capacity 3) is full with 2 waitlisted bookings: - BKG-004 (Regular, earlier timestamp) - BKG-005 (VIP, later timestamp -> sits FIRST in priority queue)
- `private String encode(String text)`: Escapes '%' and '|' and removes line breaks so pipe-delimited files stay valid.
- `private String decode(String text)`: Restores escaped '|' and '%' characters when reading from disk.

### Movie

Represents a movie with bilingual English and Arabic titles.

- `public boolean matchesTitle(String query)`: Checks case-insensitively if either the English or Arabic title contains the query. Time Complexity: O(L) where L is the combined title length.

### Theater

Represents a theater room with a validated positive seating capacity.


### ScreeningSession

Represents a movie screening session in a theater at a specific date and time. Uses: - LinkedList for confirmedBookings (O(1) tail insertion) - PriorityQueue for waitlist with BookingPriorityComparator (O(log n) offer/poll) - TreeSet for availableSeats (O(log C) lowest seat allocation and release) Capacity is always derived dynamically from theater.getCapacity().

- `public ScreeningSession(String sessionId, Movie movie, Theater theater, String dateTime)`: Constructs a ScreeningSession and fills availableSeats from S-01 to theater capacity. Time Complexity: O(C log C) where C is theater capacity.
- `public static String formatSeat(int number)`: Formats seat numbers such as S-01, S-02, ..., S-10. Time Complexity: O(1)
- `public int getCapacity()`: Dynamically gets capacity from the assigned Theater. Time Complexity: O(1)
- `public int getSeatsRemaining()`: Returns how many seats are still available in this session. Time Complexity: O(1)
- `public int getConfirmedCount()`: Returns the number of confirmed bookings. Time Complexity: O(1)
- `public int getWaitlistCount()`: Counts valid WAITLISTED bookings in the priority queue. Time Complexity: O(w) where w is waitlist size.
- `public String allocateNextSeat()`: Allocates and removes the lowest available seat (e.g., S-01). Time Complexity: O(log C) using TreeSet.pollFirst().
- `public boolean allocateSpecificSeat(String seatNumber)`: Allocates a specific seat if it is currently free. Time Complexity: O(log C) using TreeSet.remove().
- `public void releaseSeat(String seatNumber)`: Returns a freed seat back to availableSeats. Time Complexity: O(log C) using TreeSet.add().
- `public void addConfirmedBooking(Booking booking)`: Appends a confirmed booking to the end of confirmedBookings. Time Complexity: O(1) LinkedList tail insertion.
- `public boolean removeConfirmedBooking(Booking booking)`: Removes a booking from confirmedBookings. Time Complexity: O(n) LinkedList search and removal.
- `public void addToWaitlist(Booking booking)`: Adds a booking to the PriorityQueue waitlist. Time Complexity: O(log w) binary heap insertion.
- `public boolean removeFromWaitlist(Booking booking)`: Removes a booking from the PriorityQueue waitlist. Time Complexity: O(w) linear search + O(log w) heap adjustment.
- `public Booking pollNextWaitlisted()`: Polls the highest-priority valid WAITLISTED booking, skipping any cancelled entries. Time Complexity: O(log w) per poll from the binary heap.
- `public boolean hasActiveBooking(String attendeeId)`: Checks if an attendee already has a CONFIRMED or WAITLISTED booking in this session. Time Complexity: O(n + w)
- `public List<Booking> refreshSeatsAfterCapacityChange()`: Rebuilds availableSeats when the theater or theater capacity changes. Promotes waitlisted bookings if new seats become available. Time Complexity: O(C log C + w log w)
- `public List<Booking> getSortedWaitlist()`: Returns a sorted list of currently waitlisted bookings (for display without changing the heap). Time Complexity: O(w log w)

### Attendee

Represents a regular movie night attendee with English and Arabic names.

- `public double getFinalPrice()`: Returns the final ticket price for a regular attendee. Time Complexity: O(1)
- `public boolean isVip()`: Returns false for regular attendees. Time Complexity: O(1)
- `public String getDetails()`: Returns formatted details for this attendee. Time Complexity: O(1)

### VipAttendee

Represents a VIP attendee with priority waitlist access and a free snack combo.


### Booking

Represents a ticket booking for an Attendee in a ScreeningSession. Uses a static sequence counter for deterministic FIFO tie-breaking when timestamps are equal.

- `public Booking(String bookingId, Attendee attendee, ScreeningSession session, ...)`: Creates a new booking with the current timestamp and next sequence number. Time Complexity: O(1)
- `public Booking(String bookingId, Attendee attendee, ScreeningSession session, ...)`: Creates a booking with a custom timestamp and next sequence number. Time Complexity: O(1)
- `public Booking(String bookingId, Attendee attendee, ScreeningSession session, ...)`: Full constructor used when loading saved bookings from disk. Time Complexity: O(1)
- `public void confirm(String seatNumber)`: Marks this booking as CONFIRMED and assigns the given seat number. Time Complexity: O(1)
- `public void waitlist()`: Marks this booking as WAITLISTED with no seat assigned. Time Complexity: O(1)
- `public void cancel()`: Marks this booking as CANCELLED and clears the seat number. Time Complexity: O(1)
- `public double getPrice()`: Delegates price calculation to the Attendee (supports VIP polymorphism). Time Complexity: O(1)

### BookingStatus

Possible states of a booking in the system.


### BookingPriorityComparator

Comparator for the PriorityQueue waitlist in ScreeningSession. 1. VIP attendees come before Regular attendees. 2. Earlier timestamp comes before later timestamp. 3. If timestamps are equal, lower sequenceNumber comes first (FIFO).


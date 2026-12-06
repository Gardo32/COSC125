import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/**
 * Core management class storing all 5 entity collections in HashMaps for O(1) average lookup.
 * Handles CRUD, referential integrity, theater capacity rules, bookings, waitlist promotion,
 * bilingual movie search, and reporting.
 */
public class CinemaSystem {
    private HashMap<String, Movie> movies = new HashMap<String, Movie>();
    private HashMap<String, Theater> theaters = new HashMap<String, Theater>();
    private HashMap<String, Attendee> attendees = new HashMap<String, Attendee>();
    private HashMap<String, ScreeningSession> sessions = new HashMap<String, ScreeningSession>();
    private HashMap<String, Booking> bookings = new HashMap<String, Booking>();

    /**
     * Clears all data structures before reloading from files.
     */
    public void clearAll() {
        bookings.clear();
        sessions.clear();
        attendees.clear();
        theaters.clear();
        movies.clear();
    }

    /**
     * Generates the next available booking ID (e.g., BKG-008).
     */
    public String generateNextBookingId() {
        int num = bookings.size() + 1;
        while (bookings.containsKey(String.format("BKG-%03d", num))) {
            num++;
        }
        return String.format("BKG-%03d", num);
    }

    // ==================== MOVIES CRUD ====================

    /**
     * Adds a movie if its ID is unique.
     * Time Complexity: O(1) HashMap lookup and put.
     */
    public void addMovie(Movie movie) {
        if (movies.containsKey(movie.getMovieId())) {
            throw new IllegalArgumentException("Movie ID already exists: " + movie.getMovieId());
        }
        movies.put(movie.getMovieId(), movie);
    }

    /**
     * Edits an existing movie.
     * Time Complexity: O(1) HashMap lookup.
     */
    public void editMovie(String movieId, String titleEn, String titleAr, String genre, int duration) {
        Movie m = movies.get(movieId);
        if (m == null) {
            throw new IllegalArgumentException("Movie not found: " + movieId);
        }
        m.setTitleEn(titleEn);
        m.setTitleAr(titleAr);
        m.setGenre(genre);
        m.setDurationMinutes(duration);
    }

    /**
     * Deletes a movie only if no screening session uses it.
     * Time Complexity: O(S) dependency check + O(1) removal.
     */
    public void deleteMovie(String movieId) {
        if (!movies.containsKey(movieId)) {
            throw new IllegalArgumentException("Movie not found: " + movieId);
        }
        for (ScreeningSession s : sessions.values()) {
            if (s.getMovie().getMovieId().equals(movieId)) {
                throw new IllegalStateException("Cannot delete movie " + movieId
                        + ": it is used by session " + s.getSessionId() + ".");
            }
        }
        movies.remove(movieId);
    }

    public Movie getMovie(String movieId) {
        return movies.get(movieId);
    }

    public List<Movie> getAllMovies() {
        ArrayList<Movie> list = new ArrayList<Movie>(movies.values());
        Collections.sort(list, new Comparator<Movie>() {
            @Override
            public int compare(Movie a, Movie b) {
                return a.getMovieId().compareTo(b.getMovieId());
            }
        });
        return list;
    }

    // ==================== THEATERS CRUD ====================

    /**
     * Adds a theater if its ID is unique.
     * Time Complexity: O(1) HashMap lookup and put.
     */
    public void addTheater(Theater theater) {
        if (theaters.containsKey(theater.getTheaterId())) {
            throw new IllegalArgumentException("Theater ID already exists: " + theater.getTheaterId());
        }
        theaters.put(theater.getTheaterId(), theater);
    }

    /**
     * Edits a theater while ensuring capacity never drops below confirmed bookings in any session.
     * Returns any waitlisted bookings promoted if capacity increased.
     * Time Complexity: O(S + C log C)
     */
    public List<Booking> editTheater(String theaterId, String newName, int newCapacity) {
        Theater t = theaters.get(theaterId);
        if (t == null) {
            throw new IllegalArgumentException("Theater not found: " + theaterId);
        }
        if (newCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }

        // Check every session using this theater before changing capacity
        ArrayList<ScreeningSession> affected = new ArrayList<ScreeningSession>();
        for (ScreeningSession s : sessions.values()) {
            if (s.getTheater().getTheaterId().equals(theaterId)) {
                if (newCapacity < s.getConfirmedCount()) {
                    throw new IllegalStateException("Cannot reduce capacity to " + newCapacity
                            + ": session " + s.getSessionId() + " already has "
                            + s.getConfirmedCount() + " confirmed bookings.");
                }
                affected.add(s);
            }
        }

        t.setName(newName);
        t.setCapacity(newCapacity);

        ArrayList<Booking> promoted = new ArrayList<Booking>();
        for (ScreeningSession s : affected) {
            promoted.addAll(s.refreshSeatsAfterCapacityChange());
        }
        return promoted;
    }

    /**
     * Deletes a theater only if no screening session uses it.
     * Time Complexity: O(S) dependency check + O(1) removal.
     */
    public void deleteTheater(String theaterId) {
        if (!theaters.containsKey(theaterId)) {
            throw new IllegalArgumentException("Theater not found: " + theaterId);
        }
        for (ScreeningSession s : sessions.values()) {
            if (s.getTheater().getTheaterId().equals(theaterId)) {
                throw new IllegalStateException("Cannot delete theater " + theaterId
                        + ": it is used by session " + s.getSessionId() + ".");
            }
        }
        theaters.remove(theaterId);
    }

    public Theater getTheater(String theaterId) {
        return theaters.get(theaterId);
    }

    public List<Theater> getAllTheaters() {
        ArrayList<Theater> list = new ArrayList<Theater>(theaters.values());
        Collections.sort(list, new Comparator<Theater>() {
            @Override
            public int compare(Theater a, Theater b) {
                return a.getTheaterId().compareTo(b.getTheaterId());
            }
        });
        return list;
    }

    // ==================== SCREENING SESSIONS CRUD ====================

    /**
     * Adds a screening session linking an existing movie and theater.
     * Time Complexity: O(1) HashMap lookups + O(C log C) seat initialization.
     */
    public ScreeningSession addSession(String sessionId, String movieId, String theaterId, String dateTime) {
        if (sessions.containsKey(sessionId)) {
            throw new IllegalArgumentException("Session ID already exists: " + sessionId);
        }
        Movie m = movies.get(movieId);
        if (m == null) {
            throw new IllegalArgumentException("Movie not found: " + movieId);
        }
        Theater t = theaters.get(theaterId);
        if (t == null) {
            throw new IllegalArgumentException("Theater not found: " + theaterId);
        }
        ScreeningSession session = new ScreeningSession(sessionId, m, t, dateTime);
        sessions.put(session.getSessionId(), session);
        return session;
    }

    /**
     * Edits a session's movie, theater, and date/time.
     * Checks that the new theater can fit existing confirmed bookings.
     */
    public List<Booking> editSession(String sessionId, String newMovieId, String newTheaterId, String newDateTime) {
        ScreeningSession s = sessions.get(sessionId);
        if (s == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        Movie m = movies.get(newMovieId);
        if (m == null) {
            throw new IllegalArgumentException("Movie not found: " + newMovieId);
        }
        Theater t = theaters.get(newTheaterId);
        if (t == null) {
            throw new IllegalArgumentException("Theater not found: " + newTheaterId);
        }
        if (t.getCapacity() < s.getConfirmedCount()) {
            throw new IllegalStateException("Theater " + newTheaterId + " (capacity " + t.getCapacity()
                    + ") cannot hold " + s.getConfirmedCount() + " confirmed bookings.");
        }

        boolean theaterChanged = !s.getTheater().getTheaterId().equals(newTheaterId);
        s.setMovie(m);
        s.setTheater(t);
        s.setDateTime(newDateTime);

        if (theaterChanged) {
            return s.refreshSeatsAfterCapacityChange();
        }
        return new ArrayList<Booking>();
    }

    /**
     * Deletes a session if it has no active (CONFIRMED or WAITLISTED) bookings.
     * Time Complexity: O(B)
     */
    public void deleteSession(String sessionId) {
        ScreeningSession s = sessions.get(sessionId);
        if (s == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        if (s.getConfirmedCount() > 0 || s.getWaitlistCount() > 0) {
            throw new IllegalStateException("Cannot delete session " + sessionId
                    + ": it still has active bookings.");
        }

        // Remove any old cancelled bookings linked to this session
        ArrayList<String> toRemove = new ArrayList<String>();
        for (Booking b : bookings.values()) {
            if (b.getSession().getSessionId().equals(sessionId)) {
                toRemove.add(b.getBookingId());
            }
        }
        for (String id : toRemove) {
            bookings.remove(id);
        }
        sessions.remove(sessionId);
    }

    public ScreeningSession getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public List<ScreeningSession> getAllSessions() {
        ArrayList<ScreeningSession> list = new ArrayList<ScreeningSession>(sessions.values());
        Collections.sort(list, new Comparator<ScreeningSession>() {
            @Override
            public int compare(ScreeningSession a, ScreeningSession b) {
                return a.getSessionId().compareTo(b.getSessionId());
            }
        });
        return list;
    }

    // ==================== ATTENDEES CRUD ====================

    /**
     * Adds a Regular or VIP attendee if the ID is unique.
     * Time Complexity: O(1) HashMap lookup and put.
     */
    public void addAttendee(Attendee attendee) {
        if (attendees.containsKey(attendee.getId())) {
            throw new IllegalArgumentException("Attendee ID already exists: " + attendee.getId());
        }
        attendees.put(attendee.getId(), attendee);
    }

    /**
     * Edits an attendee's details (and supports switching between Regular and VIP).
     * If VIP status changes, any waitlisted bookings are re-inserted to update heap priority.
     */
    public Attendee editAttendee(String attendeeId, String nameEn, String nameAr,
                                 double ticketPrice, boolean isVip, String freeSnackCombo) {
        Attendee old = attendees.get(attendeeId);
        if (old == null) {
            throw new IllegalArgumentException("Attendee not found: " + attendeeId);
        }

        Attendee updated;
        if (isVip) {
            updated = new VipAttendee(attendeeId, nameEn, nameAr, ticketPrice, freeSnackCombo);
        } else {
            updated = new Attendee(attendeeId, nameEn, nameAr, ticketPrice);
        }

        attendees.put(attendeeId, updated);

        // Update existing bookings that point to this attendee
        for (Booking b : bookings.values()) {
            if (b.getAttendee().getId().equals(attendeeId)) {
                b.setAttendee(updated);
                if (b.getStatus() == BookingStatus.WAITLISTED) {
                    // Remove and re-add so PriorityQueue recalculates VIP priority
                    b.getSession().removeFromWaitlist(b);
                    b.getSession().addToWaitlist(b);
                }
            }
        }
        return updated;
    }

    /**
     * Deletes an attendee if they have no active (CONFIRMED or WAITLISTED) bookings.
     * Time Complexity: O(B)
     */
    public void deleteAttendee(String attendeeId) {
        if (!attendees.containsKey(attendeeId)) {
            throw new IllegalArgumentException("Attendee not found: " + attendeeId);
        }
        for (Booking b : bookings.values()) {
            if (b.getAttendee().getId().equals(attendeeId)
                    && b.getStatus() != BookingStatus.CANCELLED) {
                throw new IllegalStateException("Cannot delete attendee " + attendeeId
                        + ": active booking " + b.getBookingId() + " exists.");
            }
        }

        ArrayList<String> toRemove = new ArrayList<String>();
        for (Booking b : bookings.values()) {
            if (b.getAttendee().getId().equals(attendeeId)) {
                toRemove.add(b.getBookingId());
            }
        }
        for (String id : toRemove) {
            bookings.remove(id);
        }
        attendees.remove(attendeeId);
    }

    public Attendee getAttendee(String attendeeId) {
        return attendees.get(attendeeId);
    }

    public List<Attendee> getAllAttendees() {
        ArrayList<Attendee> list = new ArrayList<Attendee>(attendees.values());
        Collections.sort(list, new Comparator<Attendee>() {
            @Override
            public int compare(Attendee a, Attendee b) {
                return a.getId().compareTo(b.getId());
            }
        });
        return list;
    }

    // ==================== BOOKING LIFECYCLE ====================

    /**
     * Creates a booking using the current system time.
     * - If seats remain: CONFIRMED, lowest seat assigned, appended to LinkedList in O(1).
     * - If full: WAITLISTED, offered to PriorityQueue in O(log w).
     */
    public Booking createBooking(String bookingId, String attendeeId, String sessionId) {
        return createBooking(bookingId, attendeeId, sessionId, System.currentTimeMillis());
    }

    /**
     * Creates a booking with a specific timestamp (helpful for seed data and testing).
     */
    public Booking createBooking(String bookingId, String attendeeId, String sessionId, long timestamp) {
        if (bookings.containsKey(bookingId)) {
            throw new IllegalArgumentException("Booking ID already exists: " + bookingId);
        }
        Attendee attendee = attendees.get(attendeeId);
        if (attendee == null) {
            throw new IllegalArgumentException("Attendee not found: " + attendeeId);
        }
        ScreeningSession session = sessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        if (session.hasActiveBooking(attendeeId)) {
            throw new IllegalStateException("Attendee " + attendeeId
                    + " already has an active booking in session " + sessionId + ".");
        }

        Booking booking;
        if (session.getSeatsRemaining() > 0) {
            String seat = session.allocateNextSeat();
            booking = new Booking(bookingId, attendee, session, BookingStatus.CONFIRMED, timestamp, seat);
            session.addConfirmedBooking(booking); // O(1) LinkedList tail insertion
        } else {
            booking = new Booking(bookingId, attendee, session, BookingStatus.WAITLISTED, timestamp, null);
            session.addToWaitlist(booking); // O(log w) PriorityQueue offer
        }

        bookings.put(booking.getBookingId(), booking); // O(1) HashMap put
        return booking;
    }

    /**
     * Cancels a booking in O(1) HashMap lookup.
     * - If CONFIRMED: frees seat, removes from LinkedList O(n), polls highest-priority
     *   waitlisted booking O(log w), and promotes it into the freed seat.
     * - If WAITLISTED: removes from waitlist and marks CANCELLED.
     *
     * @return the promoted Booking if someone was promoted from the waitlist, or null otherwise.
     */
    public Booking cancelBooking(String bookingId) {
        Booking booking = bookings.get(bookingId); // O(1) HashMap lookup
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking " + bookingId + " is already CANCELLED.");
        }

        ScreeningSession session = booking.getSession();

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            String freedSeat = booking.getSeatNumber();
            session.removeConfirmedBooking(booking); // O(n) LinkedList removal
            booking.cancel();

            // Promote highest-priority eligible waiting booking (VIP -> timestamp -> sequenceNumber)
            Booking promoted = session.pollNextWaitlisted(); // O(log w) binary heap poll
            if (promoted != null) {
                promoted.confirm(freedSeat);
                session.addConfirmedBooking(promoted); // O(1) LinkedList tail insertion
                return promoted;
            } else {
                session.releaseSeat(freedSeat); // O(log C) TreeSet add
                return null;
            }
        } else {
            session.removeFromWaitlist(booking);
            booking.cancel();
            return null;
        }
    }

    /**
     * Changes the seat of a CONFIRMED booking to another available seat in the same session.
     * Time Complexity: O(1) HashMap lookup + O(log C) TreeSet operations.
     */
    public void changeBookingSeat(String bookingId, String newSeat) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only CONFIRMED bookings can change seats.");
        }
        ScreeningSession session = booking.getSession();
        String targetSeat = newSeat.trim().toUpperCase();
        String oldSeat = booking.getSeatNumber();

        if (targetSeat.equals(oldSeat)) {
            return;
        }
        if (!session.allocateSpecificSeat(targetSeat)) {
            throw new IllegalArgumentException("Seat " + targetSeat + " is not available.");
        }
        session.releaseSeat(oldSeat);
        booking.confirm(targetSeat);
    }

    /**
     * Transfers an active booking to another screening session.
     * If it held a confirmed seat in the old session, promotes the next waitlisted booking there.
     *
     * @return the booking promoted in the old session, or null if none.
     */
    public Booking transferBookingSession(String bookingId, String newSessionId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot edit a CANCELLED booking.");
        }
        ScreeningSession oldSession = booking.getSession();
        ScreeningSession newSession = sessions.get(newSessionId);
        if (newSession == null) {
            throw new IllegalArgumentException("Target session not found: " + newSessionId);
        }
        if (oldSession.getSessionId().equals(newSessionId)) {
            throw new IllegalArgumentException("Booking is already in session " + newSessionId + ".");
        }
        if (newSession.hasActiveBooking(booking.getAttendee().getId())) {
            throw new IllegalStateException("Attendee already has an active booking in session " + newSessionId + ".");
        }

        // Release slot in old session
        Booking promotedInOld = null;
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            String freedSeat = booking.getSeatNumber();
            oldSession.removeConfirmedBooking(booking);
            promotedInOld = oldSession.pollNextWaitlisted();
            if (promotedInOld != null) {
                promotedInOld.confirm(freedSeat);
                oldSession.addConfirmedBooking(promotedInOld);
            } else {
                oldSession.releaseSeat(freedSeat);
            }
        } else {
            oldSession.removeFromWaitlist(booking);
        }

        // Move to new session
        booking.setSession(newSession);
        if (newSession.getSeatsRemaining() > 0) {
            String seat = newSession.allocateNextSeat();
            booking.confirm(seat);
            newSession.addConfirmedBooking(booking);
        } else {
            booking.waitlist();
            newSession.addToWaitlist(booking);
        }

        return promotedInOld;
    }

    /**
     * Restores a saved booking during file loading without changing its original fields.
     */
    public void restoreBooking(String bookingId, String attendeeId, String sessionId,
                               BookingStatus status, long timestamp, long sequenceNumber, String seatNumber) {
        Attendee attendee = attendees.get(attendeeId);
        ScreeningSession session = sessions.get(sessionId);
        if (attendee == null || session == null) {
            throw new IllegalStateException("Missing attendee or session for booking " + bookingId);
        }

        Booking booking = new Booking(bookingId, attendee, session, status, timestamp, sequenceNumber, seatNumber);
        if (status == BookingStatus.CONFIRMED) {
            session.allocateSpecificSeat(seatNumber);
            session.addConfirmedBooking(booking);
        } else if (status == BookingStatus.WAITLISTED) {
            session.addToWaitlist(booking);
        }
        bookings.put(bookingId, booking);
    }

    public List<Booking> getAllBookings() {
        ArrayList<Booking> list = new ArrayList<Booking>(bookings.values());
        Collections.sort(list, new Comparator<Booking>() {
            @Override
            public int compare(Booking a, Booking b) {
                return Long.compare(a.getSequenceNumber(), b.getSequenceNumber());
            }
        });
        return list;
    }

    // ==================== SEARCH ====================

    /**
     * Searches movies by English or Arabic title substring (case-insensitive).
     * Time Complexity: O(M * L) where M is number of movies and L is title length.
     */
    public List<Movie> searchMoviesByTitle(String query) {
        ArrayList<Movie> results = new ArrayList<Movie>();
        for (Movie m : getAllMovies()) {
            if (m.matchesTitle(query)) {
                results.add(m);
            }
        }
        return results;
    }

    /**
     * Searches for a booking by its ID.
     * Time Complexity: O(1) average-case HashMap lookup.
     */
    public Booking searchBookingById(String bookingId) {
        return bookings.get(bookingId);
    }

    // ==================== REPORTING ====================

    /**
     * Counts all CONFIRMED bookings across the system.
     * Time Complexity: O(B)
     */
    public int getTotalConfirmedBookings() {
        int total = 0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                total++;
            }
        }
        return total;
    }

    /**
     * Counts all WAITLISTED bookings across the system.
     * Time Complexity: O(B)
     */
    public int getTotalWaitlistSize() {
        int total = 0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.WAITLISTED) {
                total++;
            }
        }
        return total;
    }

    /**
     * Counts all CANCELLED bookings across the system.
     * Time Complexity: O(B)
     */
    public int getTotalCancelledBookings() {
        int total = 0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.CANCELLED) {
                total++;
            }
        }
        return total;
    }

    /**
     * Sums remaining seats across all screening sessions.
     * Time Complexity: O(S)
     */
    public int getTotalSeatsRemaining() {
        int total = 0;
        for (ScreeningSession s : sessions.values()) {
            total += s.getSeatsRemaining();
        }
        return total;
    }

    /**
     * Sums total seating capacity across all screening sessions.
     * Time Complexity: O(S)
     */
    public int getTotalCapacity() {
        int total = 0;
        for (ScreeningSession s : sessions.values()) {
            total += s.getCapacity();
        }
        return total;
    }

    /**
     * Computes total ticket revenue from all CONFIRMED bookings.
     * Time Complexity: O(B)
     */
    public double getTotalTicketRevenue() {
        double revenue = 0.0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                revenue += b.getPrice();
            }
        }
        return revenue;
    }

    /**
     * Computes confirmed ticket revenue for a single session.
     * Time Complexity: O(n) where n is confirmed bookings in the session.
     */
    public double getSessionRevenue(ScreeningSession session) {
        double revenue = 0.0;
        for (Booking b : session.getConfirmedBookings()) {
            revenue += b.getPrice();
        }
        return revenue;
    }
}

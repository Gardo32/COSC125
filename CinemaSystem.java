import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CinemaSystem {
    private HashMap<String, Movie> movies = new HashMap<String, Movie>();
    private HashMap<String, Theater> theaters = new HashMap<String, Theater>();
    private HashMap<String, Attendee> attendees = new HashMap<String, Attendee>();
    private HashMap<String, ScreeningSession> sessions = new HashMap<String, ScreeningSession>();
    private HashMap<String, Booking> bookings = new HashMap<String, Booking>();

    public void clearAll() {
        bookings.clear();
        sessions.clear();
        attendees.clear();
        theaters.clear();
        movies.clear();
    }

    public String generateNextBookingId() {
        int num = bookings.size() + 1;
        while (bookings.containsKey(String.format("BKG-%03d", num))) {
            num++;
        }
        return String.format("BKG-%03d", num);
    }

    public void addMovie(Movie movie) {
        if (movies.containsKey(movie.getMovieId())) {
            throw new IllegalArgumentException("Movie ID already exists: " + movie.getMovieId());
        }
        movies.put(movie.getMovieId(), movie);
    }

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

        for (int i = 1; i < list.size(); i++) {
            Movie current = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getMovieId().compareTo(current.getMovieId()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
        return list;
    }

    public void addTheater(Theater theater) {
        if (theaters.containsKey(theater.getTheaterId())) {
            throw new IllegalArgumentException("Theater ID already exists: " + theater.getTheaterId());
        }
        theaters.put(theater.getTheaterId(), theater);
    }

    public List<Booking> editTheater(String theaterId, String newName, int newCapacity) {
        Theater t = theaters.get(theaterId);
        if (t == null) {
            throw new IllegalArgumentException("Theater not found: " + theaterId);
        }
        if (newCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0.");
        }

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

        for (int i = 1; i < list.size(); i++) {
            Theater current = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getTheaterId().compareTo(current.getTheaterId()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
        return list;
    }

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

    public void deleteSession(String sessionId) {
        ScreeningSession s = sessions.get(sessionId);
        if (s == null) {
            throw new IllegalArgumentException("Session not found: " + sessionId);
        }
        if (s.getConfirmedCount() > 0 || s.getWaitlistCount() > 0) {
            throw new IllegalStateException("Cannot delete session " + sessionId
                    + ": it still has active bookings.");
        }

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

        for (int i = 1; i < list.size(); i++) {
            ScreeningSession current = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getSessionId().compareTo(current.getSessionId()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
        return list;
    }

    public void addAttendee(Attendee attendee) {
        if (attendees.containsKey(attendee.getId())) {
            throw new IllegalArgumentException("Attendee ID already exists: " + attendee.getId());
        }
        attendees.put(attendee.getId(), attendee);
    }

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

        for (Booking b : bookings.values()) {
            if (b.getAttendee().getId().equals(attendeeId)) {
                b.setAttendee(updated);
                if (b.getStatus() == BookingStatus.WAITLISTED) {
                    b.getSession().removeFromWaitlist(b);
                    b.getSession().addToWaitlist(b);
                }
            }
        }
        return updated;
    }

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

        for (int i = 1; i < list.size(); i++) {
            Attendee current = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getId().compareTo(current.getId()) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
        return list;
    }

    public Booking createBooking(String bookingId, String attendeeId, String sessionId) {
        return createBooking(bookingId, attendeeId, sessionId, System.currentTimeMillis());
    }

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
            session.addConfirmedBooking(booking);
        } else {
            booking = new Booking(bookingId, attendee, session, BookingStatus.WAITLISTED, timestamp, null);
            session.addToWaitlist(booking);
        }

        bookings.put(booking.getBookingId(), booking);
        return booking;
    }

    public Booking cancelBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking " + bookingId + " is already CANCELLED.");
        }

        ScreeningSession session = booking.getSession();

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            String freedSeat = booking.getSeatNumber();
            session.removeConfirmedBooking(booking);
            booking.cancel();

            Booking promoted = session.pollNextWaitlisted();
            if (promoted != null) {
                promoted.confirm(freedSeat);
                session.addConfirmedBooking(promoted);
                return promoted;
            } else {
                session.releaseSeat(freedSeat);
                return null;
            }
        } else {
            session.removeFromWaitlist(booking);
            booking.cancel();
            return null;
        }
    }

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

        for (int i = 1; i < list.size(); i++) {
            Booking current = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j).getSequenceNumber() > current.getSequenceNumber()) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, current);
        }
        return list;
    }

    public List<Movie> searchMoviesByTitle(String query) {
        ArrayList<Movie> results = new ArrayList<Movie>();
        for (Movie m : getAllMovies()) {
            if (m.matchesTitle(query)) {
                results.add(m);
            }
        }
        return results;
    }

    public Booking searchBookingById(String bookingId) {
        return bookings.get(bookingId);
    }

    public int getTotalConfirmedBookings() {
        int total = 0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                total++;
            }
        }
        return total;
    }

    public int getTotalWaitlistSize() {
        int total = 0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.WAITLISTED) {
                total++;
            }
        }
        return total;
    }

    public int getTotalCancelledBookings() {
        int total = 0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.CANCELLED) {
                total++;
            }
        }
        return total;
    }

    public int getTotalSeatsRemaining() {
        int total = 0;
        for (ScreeningSession s : sessions.values()) {
            total += s.getSeatsRemaining();
        }
        return total;
    }

    public int getTotalCapacity() {
        int total = 0;
        for (ScreeningSession s : sessions.values()) {
            total += s.getCapacity();
        }
        return total;
    }

    public double getTotalTicketRevenue() {
        double revenue = 0.0;
        for (Booking b : bookings.values()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                revenue += b.getPrice();
            }
        }
        return revenue;
    }

    public double getSessionRevenue(ScreeningSession session) {
        double revenue = 0.0;
        for (Booking b : session.getConfirmedBookings()) {
            revenue += b.getPrice();
        }
        return revenue;
    }
}

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeSet;

/**
 * Represents a movie screening session in a theater at a specific date and time.
 * Uses:
 * - LinkedList for confirmedBookings (O(1) tail insertion)
 * - PriorityQueue for waitlist with BookingPriorityComparator (O(log n) offer/poll)
 * - TreeSet for availableSeats (O(log C) lowest seat allocation and release)
 *
 * Capacity is always derived dynamically from theater.getCapacity().
 */
public class ScreeningSession {
    private String sessionId;
    private Movie movie;
    private Theater theater;
    private String dateTime;

    private LinkedList<Booking> confirmedBookings;
    private PriorityQueue<Booking> waitlist;
    private TreeSet<String> availableSeats;

    /**
     * Constructs a ScreeningSession and fills availableSeats from S-01 to theater capacity.
     * Time Complexity: O(C log C) where C is theater capacity.
     */
    public ScreeningSession(String sessionId, Movie movie, Theater theater, String dateTime) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Session ID cannot be empty.");
        }
        if (movie == null || theater == null) {
            throw new IllegalArgumentException("Movie and Theater cannot be null.");
        }
        if (dateTime == null || dateTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Date/Time cannot be empty.");
        }
        this.sessionId = sessionId.trim();
        this.movie = movie;
        this.theater = theater;
        this.dateTime = dateTime.trim();

        this.confirmedBookings = new LinkedList<Booking>();
        this.waitlist = new PriorityQueue<Booking>(new BookingPriorityComparator());
        this.availableSeats = new TreeSet<String>();

        for (int i = 1; i <= theater.getCapacity(); i++) {
            availableSeats.add(formatSeat(i));
        }
    }

    /**
     * Formats seat numbers such as S-01, S-02, ..., S-10.
     * Time Complexity: O(1)
     */
    public static String formatSeat(int number) {
        return String.format("S-%02d", number);
    }

    /**
     * Dynamically gets capacity from the assigned Theater.
     * Time Complexity: O(1)
     */
    public int getCapacity() {
        return theater.getCapacity();
    }

    /**
     * Returns how many seats are still available in this session.
     * Time Complexity: O(1)
     */
    public int getSeatsRemaining() {
        return getCapacity() - confirmedBookings.size();
    }

    /**
     * Returns the number of confirmed bookings.
     * Time Complexity: O(1)
     */
    public int getConfirmedCount() {
        return confirmedBookings.size();
    }

    /**
     * Counts valid WAITLISTED bookings in the priority queue.
     * Time Complexity: O(w) where w is waitlist size.
     */
    public int getWaitlistCount() {
        int count = 0;
        for (Booking b : waitlist) {
            if (b.getStatus() == BookingStatus.WAITLISTED) {
                count++;
            }
        }
        return count;
    }

    /**
     * Allocates and removes the lowest available seat (e.g., S-01).
     * Time Complexity: O(log C) using TreeSet.pollFirst().
     */
    public String allocateNextSeat() {
        return availableSeats.pollFirst();
    }

    /**
     * Allocates a specific seat if it is currently free.
     * Time Complexity: O(log C) using TreeSet.remove().
     */
    public boolean allocateSpecificSeat(String seatNumber) {
        return availableSeats.remove(seatNumber);
    }

    /**
     * Returns a freed seat back to availableSeats.
     * Time Complexity: O(log C) using TreeSet.add().
     */
    public void releaseSeat(String seatNumber) {
        if (seatNumber != null && !seatNumber.isEmpty()) {
            availableSeats.add(seatNumber);
        }
    }

    /**
     * Appends a confirmed booking to the end of confirmedBookings.
     * Time Complexity: O(1) LinkedList tail insertion.
     */
    public void addConfirmedBooking(Booking booking) {
        if (confirmedBookings.size() >= getCapacity()) {
            throw new IllegalStateException("Session is already at full capacity.");
        }
        confirmedBookings.addLast(booking);
    }

    /**
     * Removes a booking from confirmedBookings.
     * Time Complexity: O(n) LinkedList search and removal.
     */
    public boolean removeConfirmedBooking(Booking booking) {
        return confirmedBookings.remove(booking);
    }

    /**
     * Adds a booking to the PriorityQueue waitlist.
     * Time Complexity: O(log w) binary heap insertion.
     */
    public void addToWaitlist(Booking booking) {
        waitlist.offer(booking);
    }

    /**
     * Removes a booking from the PriorityQueue waitlist.
     * Time Complexity: O(w) linear search + O(log w) heap adjustment.
     */
    public boolean removeFromWaitlist(Booking booking) {
        return waitlist.remove(booking);
    }

    /**
     * Polls the highest-priority valid WAITLISTED booking, skipping any cancelled entries.
     * Time Complexity: O(log w) per poll from the binary heap.
     */
    public Booking pollNextWaitlisted() {
        while (!waitlist.isEmpty()) {
            Booking next = waitlist.poll();
            if (next.getStatus() == BookingStatus.WAITLISTED) {
                return next;
            }
        }
        return null;
    }

    /**
     * Checks if an attendee already has a CONFIRMED or WAITLISTED booking in this session.
     * Time Complexity: O(n + w)
     */
    public boolean hasActiveBooking(String attendeeId) {
        for (Booking b : confirmedBookings) {
            if (b.getStatus() == BookingStatus.CONFIRMED
                    && b.getAttendee().getId().equals(attendeeId)) {
                return true;
            }
        }
        for (Booking b : waitlist) {
            if (b.getStatus() == BookingStatus.WAITLISTED
                    && b.getAttendee().getId().equals(attendeeId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Rebuilds availableSeats when the theater or theater capacity changes.
     * Promotes waitlisted bookings if new seats become available.
     * Time Complexity: O(C log C + w log w)
     */
    public List<Booking> refreshSeatsAfterCapacityChange() {
        int cap = getCapacity();
        TreeSet<String> validSeats = new TreeSet<String>();
        for (int i = 1; i <= cap; i++) {
            validSeats.add(formatSeat(i));
        }

        // Remove already occupied seats that are still within range
        ArrayList<Booking> needsNewSeat = new ArrayList<Booking>();
        for (Booking b : confirmedBookings) {
            if (validSeats.contains(b.getSeatNumber())) {
                validSeats.remove(b.getSeatNumber());
            } else {
                needsNewSeat.add(b);
            }
        }

        availableSeats = validSeats;

        // Reassign any confirmed booking whose old seat number is now above capacity
        for (Booking b : needsNewSeat) {
            String newSeat = allocateNextSeat();
            b.confirm(newSeat);
        }

        // If extra seats opened up, promote waiting attendees in priority order
        ArrayList<Booking> promoted = new ArrayList<Booking>();
        while (!availableSeats.isEmpty()) {
            Booking next = pollNextWaitlisted();
            if (next == null) {
                break;
            }
            String seat = allocateNextSeat();
            next.confirm(seat);
            addConfirmedBooking(next);
            promoted.add(next);
        }
        return promoted;
    }

    /**
     * Returns a sorted list of currently waitlisted bookings (for display without changing the heap).
     * Time Complexity: O(w log w)
     */
    public List<Booking> getSortedWaitlist() {
        ArrayList<Booking> list = new ArrayList<Booking>();
        for (Booking b : waitlist) {
            if (b.getStatus() == BookingStatus.WAITLISTED) {
                list.add(b);
            }
        }
        Collections.sort(list, new BookingPriorityComparator());
        return list;
    }

    public String getSessionId() {
        return sessionId;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Theater getTheater() {
        return theater;
    }

    public void setTheater(Theater theater) {
        this.theater = theater;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        if (dateTime == null || dateTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Date/Time cannot be empty.");
        }
        this.dateTime = dateTime.trim();
    }

    public LinkedList<Booking> getConfirmedBookings() {
        return confirmedBookings;
    }

    public TreeSet<String> getAvailableSeats() {
        return availableSeats;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Theater: %s [%s] | %s | Confirmed: %d/%d | Remaining: %d | Waitlist: %d",
                sessionId, movie.getTitleEn(), movie.getTitleAr(),
                theater.getName(), theater.getTheaterId(), dateTime,
                getConfirmedCount(), getCapacity(), getSeatsRemaining(), getWaitlistCount());
    }
}

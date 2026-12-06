import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeSet;

public class ScreeningSession {
    private String sessionId;
    private Movie movie;
    private Theater theater;
    private String dateTime;

    private LinkedList<Booking> confirmedBookings;
    private PriorityQueue<Booking> waitlist;
    private TreeSet<String> availableSeats;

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

    public static String formatSeat(int number) {
        return String.format("S-%02d", number);
    }

    public int getCapacity() {
        return theater.getCapacity();
    }

    public int getSeatsRemaining() {
        return getCapacity() - confirmedBookings.size();
    }

    public int getConfirmedCount() {
        return confirmedBookings.size();
    }

    public int getWaitlistCount() {
        int count = 0;
        for (Booking b : waitlist) {
            if (b.getStatus() == BookingStatus.WAITLISTED) {
                count++;
            }
        }
        return count;
    }

    public String allocateNextSeat() {
        return availableSeats.pollFirst();
    }

    public boolean allocateSpecificSeat(String seatNumber) {
        return availableSeats.remove(seatNumber);
    }

    public void releaseSeat(String seatNumber) {
        if (seatNumber != null && !seatNumber.isEmpty()) {
            availableSeats.add(seatNumber);
        }
    }

    public void addConfirmedBooking(Booking booking) {
        if (confirmedBookings.size() >= getCapacity()) {
            throw new IllegalStateException("Session is already at full capacity.");
        }
        confirmedBookings.addLast(booking);
    }

    public boolean removeConfirmedBooking(Booking booking) {
        return confirmedBookings.remove(booking);
    }

    public void addToWaitlist(Booking booking) {
        waitlist.offer(booking);
    }

    public boolean removeFromWaitlist(Booking booking) {
        return waitlist.remove(booking);
    }

    public Booking pollNextWaitlisted() {
        while (!waitlist.isEmpty()) {
            Booking next = waitlist.poll();
            if (next.getStatus() == BookingStatus.WAITLISTED) {
                return next;
            }
        }
        return null;
    }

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

    public List<Booking> refreshSeatsAfterCapacityChange() {
        int cap = getCapacity();
        TreeSet<String> validSeats = new TreeSet<String>();
        for (int i = 1; i <= cap; i++) {
            validSeats.add(formatSeat(i));
        }

        ArrayList<Booking> needsNewSeat = new ArrayList<Booking>();
        for (Booking b : confirmedBookings) {
            if (validSeats.contains(b.getSeatNumber())) {
                validSeats.remove(b.getSeatNumber());
            } else {
                needsNewSeat.add(b);
            }
        }

        availableSeats = validSeats;

        for (Booking b : needsNewSeat) {
            String newSeat = allocateNextSeat();
            b.confirm(newSeat);
        }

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

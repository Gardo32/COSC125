import java.util.Date;

/**
 * Represents a ticket booking for an Attendee in a ScreeningSession.
 * Uses a static sequence counter for deterministic FIFO tie-breaking when timestamps are equal.
 */
public class Booking {
    private static long nextSequence = 1;

    private String bookingId;
    private Attendee attendee;
    private ScreeningSession session;
    private BookingStatus status;
    private long timestamp;
    private long sequenceNumber;
    private String seatNumber;

    /**
     * Creates a new booking with the current timestamp and next sequence number.
     * Time Complexity: O(1)
     */
    public Booking(String bookingId, Attendee attendee, ScreeningSession session,
                   BookingStatus status, String seatNumber) {
        this(bookingId, attendee, session, status, System.currentTimeMillis(), nextSequence++, seatNumber);
    }

    /**
     * Creates a booking with a custom timestamp and next sequence number.
     * Time Complexity: O(1)
     */
    public Booking(String bookingId, Attendee attendee, ScreeningSession session,
                   BookingStatus status, long timestamp, String seatNumber) {
        this(bookingId, attendee, session, status, timestamp, nextSequence++, seatNumber);
    }

    /**
     * Full constructor used when loading saved bookings from disk.
     * Time Complexity: O(1)
     */
    public Booking(String bookingId, Attendee attendee, ScreeningSession session,
                   BookingStatus status, long timestamp, long sequenceNumber, String seatNumber) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking ID cannot be empty.");
        }
        this.bookingId = bookingId.trim();
        this.attendee = attendee;
        this.session = session;
        this.status = status;
        this.timestamp = timestamp;
        this.sequenceNumber = sequenceNumber;

        if (status == BookingStatus.CONFIRMED) {
            this.seatNumber = seatNumber;
        } else {
            this.seatNumber = null;
        }

        // Keep static counter ahead of any loaded sequence number
        if (sequenceNumber >= nextSequence) {
            nextSequence = sequenceNumber + 1;
        }
    }

    /**
     * Marks this booking as CONFIRMED and assigns the given seat number.
     * Time Complexity: O(1)
     */
    public void confirm(String seatNumber) {
        this.seatNumber = seatNumber;
        this.status = BookingStatus.CONFIRMED;
    }

    /**
     * Marks this booking as WAITLISTED with no seat assigned.
     * Time Complexity: O(1)
     */
    public void waitlist() {
        this.seatNumber = null;
        this.status = BookingStatus.WAITLISTED;
    }

    /**
     * Marks this booking as CANCELLED and clears the seat number.
     * Time Complexity: O(1)
     */
    public void cancel() {
        this.seatNumber = null;
        this.status = BookingStatus.CANCELLED;
    }

    /**
     * Delegates price calculation to the Attendee (supports VIP polymorphism).
     * Time Complexity: O(1)
     */
    public double getPrice() {
        return attendee.getFinalPrice();
    }

    public String getBookingId() {
        return bookingId;
    }

    public Attendee getAttendee() {
        return attendee;
    }

    public void setAttendee(Attendee attendee) {
        this.attendee = attendee;
    }

    public ScreeningSession getSession() {
        return session;
    }

    public void setSession(ScreeningSession session) {
        this.session = session;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    @Override
    public String toString() {
        String tier = attendee.isVip() ? "VIP" : "REG";
        String seat = (seatNumber != null) ? seatNumber : "None";
        return String.format("[%s] %s | Session: %s (%s) | Attendee: %s (%s) [%s] | Seat: %s | Price: %.2f BHD | Seq#%d | %s",
                bookingId, status, session.getSessionId(), session.getMovie().getTitleEn(),
                attendee.getNameEn(), attendee.getNameAr(), tier, seat, getPrice(),
                sequenceNumber, new Date(timestamp));
    }
}

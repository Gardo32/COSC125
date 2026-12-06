import java.util.Comparator;

/**
 * Comparator for the PriorityQueue waitlist in ScreeningSession.
 * 1. VIP attendees come before Regular attendees.
 * 2. Earlier timestamp comes before later timestamp.
 * 3. If timestamps are equal, lower sequenceNumber comes first (FIFO).
 */
public class BookingPriorityComparator implements Comparator<Booking> {

    /**
     * Compares two bookings by VIP priority, timestamp, and sequence number.
     * Time Complexity: O(1)
     */
    @Override
    public int compare(Booking b1, Booking b2) {
        boolean vip1 = b1.getAttendee().isVip();
        boolean vip2 = b2.getAttendee().isVip();

        // Rule 1: VIP before Regular
        if (vip1 && !vip2) {
            return -1;
        }
        if (!vip1 && vip2) {
            return 1;
        }

        // Rule 2: Earlier timestamp first
        if (b1.getTimestamp() < b2.getTimestamp()) {
            return -1;
        }
        if (b1.getTimestamp() > b2.getTimestamp()) {
            return 1;
        }

        // Rule 3: Lower sequenceNumber first (FIFO tie-breaker)
        return Long.compare(b1.getSequenceNumber(), b2.getSequenceNumber());
    }
}

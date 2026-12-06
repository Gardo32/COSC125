import java.util.Comparator;

public class BookingPriorityComparator implements Comparator<Booking> {
    @Override
    public int compare(Booking b1, Booking b2) {
        boolean vip1 = b1.getAttendee().isVip();
        boolean vip2 = b2.getAttendee().isVip();

        if (vip1 && !vip2) {
            return -1;
        }
        if (!vip1 && vip2) {
            return 1;
        }

        if (b1.getTimestamp() < b2.getTimestamp()) {
            return -1;
        }
        if (b1.getTimestamp() > b2.getTimestamp()) {
            return 1;
        }

        return Long.compare(b1.getSequenceNumber(), b2.getSequenceNumber());
    }
}

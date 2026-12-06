/**
 * Represents a regular movie night attendee with English and Arabic names.
 */
public class Attendee {
    private String id;
    private String nameEn;
    private String nameAr;
    private double ticketPrice;

    public Attendee(String id, String nameEn, String nameAr, double ticketPrice) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Attendee ID cannot be empty.");
        }
        if (nameEn == null || nameEn.trim().isEmpty()) {
            throw new IllegalArgumentException("English name cannot be empty.");
        }
        if (nameAr == null || nameAr.trim().isEmpty()) {
            throw new IllegalArgumentException("Arabic name cannot be empty.");
        }
        if (ticketPrice < 0) {
            throw new IllegalArgumentException("Ticket price cannot be negative.");
        }
        this.id = id.trim();
        this.nameEn = nameEn.trim();
        this.nameAr = nameAr.trim();
        this.ticketPrice = ticketPrice;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Attendee ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getNameEn() {
        return nameEn;
    }

    public void setNameEn(String nameEn) {
        if (nameEn == null || nameEn.trim().isEmpty()) {
            throw new IllegalArgumentException("English name cannot be empty.");
        }
        this.nameEn = nameEn.trim();
    }

    public String getNameAr() {
        return nameAr;
    }

    public void setNameAr(String nameAr) {
        if (nameAr == null || nameAr.trim().isEmpty()) {
            throw new IllegalArgumentException("Arabic name cannot be empty.");
        }
        this.nameAr = nameAr.trim();
    }

    public double getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(double ticketPrice) {
        if (ticketPrice < 0) {
            throw new IllegalArgumentException("Ticket price cannot be negative.");
        }
        this.ticketPrice = ticketPrice;
    }

    /**
     * Returns the final ticket price for a regular attendee.
     * Time Complexity: O(1)
     */
    public double getFinalPrice() {
        return ticketPrice;
    }

    /**
     * Returns false for regular attendees.
     * Time Complexity: O(1)
     */
    public boolean isVip() {
        return false;
    }

    /**
     * Returns formatted details for this attendee.
     * Time Complexity: O(1)
     */
    public String getDetails() {
        return String.format("[%s] %s (%s) | Regular | Price: %.2f BHD",
                id, nameEn, nameAr, getFinalPrice());
    }

    @Override
    public String toString() {
        return getDetails();
    }
}

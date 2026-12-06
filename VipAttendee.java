public class VipAttendee extends Attendee {
    public static final double VIP_FEE = 3.00;

    private String freeSnackCombo;

    public VipAttendee(String id, String nameEn, String nameAr, double ticketPrice, String freeSnackCombo) {
        super(id, nameEn, nameAr, ticketPrice);
        if (freeSnackCombo == null || freeSnackCombo.trim().isEmpty()) {
            throw new IllegalArgumentException("Free snack combo cannot be empty.");
        }
        this.freeSnackCombo = freeSnackCombo.trim();
    }

    public String getFreeSnackCombo() {
        return freeSnackCombo;
    }

    public void setFreeSnackCombo(String freeSnackCombo) {
        if (freeSnackCombo == null || freeSnackCombo.trim().isEmpty()) {
            throw new IllegalArgumentException("Free snack combo cannot be empty.");
        }
        this.freeSnackCombo = freeSnackCombo.trim();
    }

    @Override
    public boolean isVip() {
        return true;
    }

    @Override
    public double getFinalPrice() {
        return getTicketPrice() + VIP_FEE;
    }

    @Override
    public String getDetails() {
        return String.format("[%s] %s (%s) | VIP | Price: %.2f BHD (Base %.2f + VIP %.2f) | Snack: %s",
                getId(), getNameEn(), getNameAr(), getFinalPrice(), getTicketPrice(), VIP_FEE, freeSnackCombo);
    }
}

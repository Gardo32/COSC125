import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String DATA_FOLDER = "data";
    private static final String MOVIES_FILE = DATA_FOLDER + "/movies.txt";
    private static final String THEATERS_FILE = DATA_FOLDER + "/theaters.txt";
    private static final String ATTENDEES_FILE = DATA_FOLDER + "/attendees.txt";
    private static final String SESSIONS_FILE = DATA_FOLDER + "/sessions.txt";
    private static final String BOOKINGS_FILE = DATA_FOLDER + "/bookings.txt";

    public boolean loadOrSeed(CinemaSystem system) throws IOException {
        if (allFilesExist()) {
            loadAll(system);
            return true;
        } else {
            loadSeedData(system);
            saveAll(system);
            return false;
        }
    }

    public boolean allFilesExist() {
        return new File(MOVIES_FILE).exists()
                && new File(THEATERS_FILE).exists()
                && new File(ATTENDEES_FILE).exists()
                && new File(SESSIONS_FILE).exists()
                && new File(BOOKINGS_FILE).exists();
    }

    public void saveAll(CinemaSystem system) throws IOException {
        File dir = new File(DATA_FOLDER);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        saveMovies(system.getAllMovies());
        saveTheaters(system.getAllTheaters());
        saveAttendees(system.getAllAttendees());
        saveSessions(system.getAllSessions());
        saveBookings(system.getAllBookings());
    }

    public void loadAll(CinemaSystem system) throws IOException {
        if (!allFilesExist()) {
            throw new IOException("Data files not found in '" + DATA_FOLDER + "/'.");
        }
        system.clearAll();
        loadMovies(system);
        loadTheaters(system);
        loadAttendees(system);
        loadSessions(system);
        loadBookings(system);
    }

    public void loadSeedData(CinemaSystem system) {
        system.clearAll();

        system.addMovie(new Movie("MOV-01", "Dune: Part Two", "كثيب: الجزء الثاني", "Sci-Fi", 166));
        system.addMovie(new Movie("MOV-02", "The Message", "الرسالة", "Historical Drama", 177));
        system.addMovie(new Movie("MOV-03", "Inception", "بداية", "Sci-Fi Thriller", 148));
        system.addMovie(new Movie("MOV-04", "Spirited Away", "المخطوفة", "Animation", 125));

        system.addTheater(new Theater("THT-01", "AUBH Auditorium A", 3));
        system.addTheater(new Theater("THT-02", "AUBH Amphitheater B", 5));
        system.addTheater(new Theater("THT-03", "Student Lounge Room", 2));

        system.addAttendee(new Attendee("ATT-01", "Ahmed Al-Khalifa", "أحمد الخليفة", 4.00));
        system.addAttendee(new Attendee("ATT-02", "Sara Al-Mansoor", "سارة المنصور", 4.00));
        system.addAttendee(new VipAttendee("ATT-03", "Fatima Al-Doseri", "فاطمة الدوسري",
                4.00, "Large Popcorn & Karak Tea"));
        system.addAttendee(new Attendee("ATT-04", "Omar Al-Zayani", "عمر الزياني", 4.00));
        system.addAttendee(new VipAttendee("ATT-05", "Yusuf Al-Haddad", "يوسف الحداد",
                4.00, "Caramel Popcorn & Cold Brew"));
        system.addAttendee(new Attendee("ATT-06", "Noora Al-Binali", "نورة البنعلي", 4.00));

        system.addSession("SES-01", "MOV-01", "THT-01", "2026-11-25 19:30");
        system.addSession("SES-02", "MOV-02", "THT-02", "2026-11-26 20:00");
        system.addSession("SES-03", "MOV-03", "THT-03", "2026-11-27 18:30");

        long baseTime = System.currentTimeMillis() - 3600000L;

        system.createBooking("BKG-001", "ATT-01", "SES-01", baseTime + 1000);
        system.createBooking("BKG-002", "ATT-02", "SES-01", baseTime + 2000);
        system.createBooking("BKG-003", "ATT-03", "SES-01", baseTime + 3000);
        system.createBooking("BKG-004", "ATT-04", "SES-01", baseTime + 4000);
        system.createBooking("BKG-005", "ATT-05", "SES-01", baseTime + 5000);

        system.createBooking("BKG-006", "ATT-06", "SES-02", baseTime + 6000);
        system.createBooking("BKG-007", "ATT-03", "SES-02", baseTime + 7000);
    }

    private void saveMovies(List<Movie> list) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(MOVIES_FILE), StandardCharsets.UTF_8));
        try {
            writer.write("# movieId|titleEn|titleAr|genre|durationMinutes");
            writer.newLine();
            for (Movie m : list) {
                writer.write(encode(m.getMovieId()) + "|"
                        + encode(m.getTitleEn()) + "|"
                        + encode(m.getTitleAr()) + "|"
                        + encode(m.getGenre()) + "|"
                        + m.getDurationMinutes());
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    private void saveTheaters(List<Theater> list) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(THEATERS_FILE), StandardCharsets.UTF_8));
        try {
            writer.write("# theaterId|name|capacity");
            writer.newLine();
            for (Theater t : list) {
                writer.write(encode(t.getTheaterId()) + "|"
                        + encode(t.getName()) + "|"
                        + t.getCapacity());
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    private void saveAttendees(List<Attendee> list) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(ATTENDEES_FILE), StandardCharsets.UTF_8));
        try {
            writer.write("# type|id|nameEn|nameAr|ticketPrice|freeSnackCombo");
            writer.newLine();
            for (Attendee a : list) {
                String type = "REG";
                if (a.isVip()) {
                    type = "VIP";
                }
                String snack = "";
                if (a instanceof VipAttendee) {
                    snack = ((VipAttendee) a).getFreeSnackCombo();
                }
                writer.write(type + "|"
                        + encode(a.getId()) + "|"
                        + encode(a.getNameEn()) + "|"
                        + encode(a.getNameAr()) + "|"
                        + a.getTicketPrice() + "|"
                        + encode(snack));
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    private void saveSessions(List<ScreeningSession> list) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(SESSIONS_FILE), StandardCharsets.UTF_8));
        try {
            writer.write("# sessionId|movieId|theaterId|dateTime");
            writer.newLine();
            for (ScreeningSession s : list) {
                writer.write(encode(s.getSessionId()) + "|"
                        + encode(s.getMovie().getMovieId()) + "|"
                        + encode(s.getTheater().getTheaterId()) + "|"
                        + encode(s.getDateTime()));
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    private void saveBookings(List<Booking> list) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(BOOKINGS_FILE), StandardCharsets.UTF_8));
        try {
            writer.write("# bookingId|attendeeId|sessionId|status|timestamp|sequenceNumber|seatNumber");
            writer.newLine();
            for (Booking b : list) {
                String seat = "";
                if (b.getSeatNumber() != null) {
                    seat = b.getSeatNumber();
                }
                writer.write(encode(b.getBookingId()) + "|"
                        + encode(b.getAttendee().getId()) + "|"
                        + encode(b.getSession().getSessionId()) + "|"
                        + b.getStatus().name() + "|"
                        + b.getTimestamp() + "|"
                        + b.getSequenceNumber() + "|"
                        + encode(seat));
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    private void loadMovies(CinemaSystem system) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(MOVIES_FILE), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                system.addMovie(new Movie(
                        decode(parts[0]),
                        decode(parts[1]),
                        decode(parts[2]),
                        decode(parts[3]),
                        Integer.parseInt(parts[4])
                ));
            }
        } finally {
            reader.close();
        }
    }

    private void loadTheaters(CinemaSystem system) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(THEATERS_FILE), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                system.addTheater(new Theater(
                        decode(parts[0]),
                        decode(parts[1]),
                        Integer.parseInt(parts[2])
                ));
            }
        } finally {
            reader.close();
        }
    }

    private void loadAttendees(CinemaSystem system) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(ATTENDEES_FILE), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                String type = parts[0];
                String id = decode(parts[1]);
                String nameEn = decode(parts[2]);
                String nameAr = decode(parts[3]);
                double price = Double.parseDouble(parts[4]);
                String snack = decode(parts[5]);

                if (type.equals("VIP")) {
                    system.addAttendee(new VipAttendee(id, nameEn, nameAr, price, snack));
                } else {
                    system.addAttendee(new Attendee(id, nameEn, nameAr, price));
                }
            }
        } finally {
            reader.close();
        }
    }

    private void loadSessions(CinemaSystem system) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(SESSIONS_FILE), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\\|", -1);
                system.addSession(decode(parts[0]), decode(parts[1]), decode(parts[2]), decode(parts[3]));
            }
        } finally {
            reader.close();
        }
    }

    private void loadBookings(CinemaSystem system) throws IOException {
        ArrayList<String[]> rows = new ArrayList<String[]>();
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(BOOKINGS_FILE), StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                rows.add(line.split("\\|", -1));
            }
        } finally {
            reader.close();
        }

        for (int i = 1; i < rows.size(); i++) {
            String[] current = rows.get(i);
            int j = i - 1;
            while (j >= 0 && Long.parseLong(rows.get(j)[5]) > Long.parseLong(current[5])) {
                rows.set(j + 1, rows.get(j));
                j--;
            }
            rows.set(j + 1, current);
        }

        for (String[] parts : rows) {
            String bookingId = decode(parts[0]);
            String attendeeId = decode(parts[1]);
            String sessionId = decode(parts[2]);
            BookingStatus status = BookingStatus.valueOf(parts[3]);
            long timestamp = Long.parseLong(parts[4]);
            long seq = Long.parseLong(parts[5]);
            String seat = decode(parts[6]);
            if (seat.isEmpty()) {
                seat = null;
            }
            system.restoreBooking(bookingId, attendeeId, sessionId, status, timestamp, seq, seat);
        }
    }

    private String encode(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("%", "%25")
                .replace("|", "%7C")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private String decode(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("%7C", "|").replace("%25", "%");
    }
}

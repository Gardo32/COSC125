import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Bilingual (English / Arabic) console menu interface using UTF-8 input and output streams.
 * Validates all user inputs with try-catch so invalid input never crashes the program.
 */
public class MenuUI {
    private CinemaSystem system;
    private FileManager fileManager;
    private Scanner scanner;
    private PrintStream out;

    public MenuUI(CinemaSystem system, FileManager fileManager, Scanner scanner, PrintStream out) {
        this.system = system;
        this.fileManager = fileManager;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Starts the main menu loop.
     */
    public void start() {
        out.println("=========================================================================");
        out.println(" AUBH Movie Night Management System | نظام إدارة ليلة الأفلام - AUBH");
        out.println(" COSC 125 - Data Structures and Programming Techniques");
        out.println("=========================================================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            if (!scanner.hasNextLine()) {
                saveOnExit();
                break;
            }
            int choice = readInt("Choose an option (1-10) / اختر (1-10): ", 1, 10);

            switch (choice) {
                case 1:
                    showHelp();
                    break;
                case 2:
                    manageMovies();
                    break;
                case 3:
                    manageTheaters();
                    break;
                case 4:
                    manageSessions();
                    break;
                case 5:
                    manageAttendees();
                    break;
                case 6:
                    createBooking();
                    break;
                case 7:
                    editOrCancelBooking();
                    break;
                case 8:
                    searchMenu();
                    break;
                case 9:
                    showReport();
                    break;
                case 10:
                    running = saveReloadOrExit();
                    break;
            }
        }
    }

    private void printMainMenu() {
        out.println();
        out.println("-------------------------------------------------------------------------");
        out.println(" MAIN MENU | القائمة الرئيسية");
        out.println("-------------------------------------------------------------------------");
        out.println("  1. Bilingual Help & Instructions              | المساعدة والتعليمات");
        out.println("  2. Manage Movies (Add/Edit/Delete/List)       | إدارة الأفلام");
        out.println("  3. Manage Theaters (Add/Edit/Delete/List)     | إدارة القاعات");
        out.println("  4. Manage Screening Sessions (CRUD)           | إدارة جلسات العرض");
        out.println("  5. Manage Attendees (Regular/VIP CRUD)        | إدارة الحضور");
        out.println("  6. Create Booking (Confirm or Auto-Waitlist)  | إنشاء حجز");
        out.println("  7. Edit / Cancel Booking (Waitlist Promotion) | تعديل / إلغاء حجز");
        out.println("  8. Search (Movies En/Ar & Bookings by ID)     | البحث");
        out.println("  9. System Summary Report & Ticket Revenue     | التقرير الشامل والإيرادات");
        out.println(" 10. Save & Reload Data (UTF-8) / Exit          | حفظ واستعادة / خروج");
        out.println("-------------------------------------------------------------------------");
    }

    // ==================== 1. HELP ====================

    private void showHelp() {
        out.println();
        out.println("=== HELP & INSTRUCTIONS (English) ===");
        out.println("- Add/Edit/Delete Movies (English & Arabic), Theaters, Sessions, and Attendees.");
        out.println("- Regular attendees pay the base ticket price.");
        out.println("- VIP attendees pay base price + " + String.format("%.2f BHD", VipAttendee.VIP_FEE)
                + " and receive a free snack combo plus waitlist priority.");
        out.println("- When a session is full, bookings go into a PriorityQueue waitlist:");
        out.println("  1) VIP strictly before Regular");
        out.println("  2) Earlier timestamp first");
        out.println("  3) Lower sequenceNumber first (FIFO tie-break)");
        out.println("- Cancelling a CONFIRMED booking frees its seat and promotes the top waitlisted attendee.");
        out.println("- All 5 files are stored in 'data/' using UTF-8 encoding.");
        out.println();
        out.println("=== المساعدة والتعليمات (العربية) ===");
        out.println("- يمكنك إضافة وتعديل وحذف وعرض الأفلام والقاعات وجلسات العرض والحضور.");
        out.println("- يدفع الحضور العاديون السعر الأساسي، ويدفع حضور VIP السعر الأساسي + "
                + String.format("%.2f د.ب", VipAttendee.VIP_FEE) + " مع وجبة خفيفة مجانية.");
        out.println("- عند امتلاء القاعة، ينتقل الحجز تلقائياً إلى قائمة الانتظار ذات الأولوية:");
        out.println("  1) حضور VIP أولاً قبل الحضور العاديين");
        out.println("  2) الأقدم وقتاً في الحجز");
        out.println("  3) الأقل رقماً تسلسلياً عند تساوي الوقت");
        out.println("- عند إلغاء حجز مؤكد، يُمنح المقعد تلقائياً للشخص الأعلى أولوية في قائمة الانتظار.");
        out.println("- تُحفظ جميع البيانات في مجلد data/ بترميز UTF-8 لدعم العربية.");
    }

    // ==================== 2. MOVIES ====================

    private void manageMovies() {
        while (true) {
            out.println("\n--- Manage Movies | إدارة الأفلام ---");
            out.println("1. List | عرض   2. Add | إضافة   3. Edit | تعديل   4. Delete | حذف   0. Back | رجوع");
            int choice = readInt("Option / اختر: ", 0, 4);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    listMovies();
                } else if (choice == 2) {
                    String id = readNonEmpty("Movie ID (e.g. MOV-05): ");
                    String titleEn = readNonEmpty("English Title: ");
                    String titleAr = readNonEmpty("Arabic Title / العنوان بالعربية: ");
                    String genre = readNonEmpty("Genre / التصنيف: ");
                    int duration = readInt("Duration (minutes, > 0): ", 1, 1000);
                    system.addMovie(new Movie(id, titleEn, titleAr, genre, duration));
                    out.println("[Done / تم] Movie added successfully.");
                } else if (choice == 3) {
                    listMovies();
                    String id = readNonEmpty("Movie ID to edit: ");
                    Movie m = system.getMovie(id);
                    if (m == null) {
                        out.println("[Error / خطأ] Movie not found: " + id);
                        continue;
                    }
                    String titleEn = readOptional("English Title [" + m.getTitleEn() + "]: ", m.getTitleEn());
                    String titleAr = readOptional("Arabic Title [" + m.getTitleAr() + "]: ", m.getTitleAr());
                    String genre = readOptional("Genre [" + m.getGenre() + "]: ", m.getGenre());
                    int duration = readOptionalInt("Duration [" + m.getDurationMinutes() + "]: ",
                            m.getDurationMinutes(), 1, 1000);
                    system.editMovie(id, titleEn, titleAr, genre, duration);
                    out.println("[Done / تم] Movie updated.");
                } else if (choice == 4) {
                    listMovies();
                    String id = readNonEmpty("Movie ID to delete: ");
                    system.deleteMovie(id);
                    out.println("[Done / تم] Movie deleted.");
                }
            } catch (Exception e) {
                out.println("[Error / خطأ] " + e.getMessage());
            }
        }
    }

    private void listMovies() {
        List<Movie> list = system.getAllMovies();
        out.println("\nMovies (" + list.size() + "):");
        for (Movie m : list) {
            out.println("  " + m);
        }
    }

    // ==================== 3. THEATERS ====================

    private void manageTheaters() {
        while (true) {
            out.println("\n--- Manage Theaters | إدارة القاعات ---");
            out.println("1. List | عرض   2. Add | إضافة   3. Edit | تعديل   4. Delete | حذف   0. Back | رجوع");
            int choice = readInt("Option / اختر: ", 0, 4);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    listTheaters();
                } else if (choice == 2) {
                    String id = readNonEmpty("Theater ID (e.g. THT-04): ");
                    String name = readNonEmpty("Theater Name / اسم القاعة: ");
                    int capacity = readInt("Capacity (> 0) / السعة: ", 1, 5000);
                    system.addTheater(new Theater(id, name, capacity));
                    out.println("[Done / تم] Theater added.");
                } else if (choice == 3) {
                    listTheaters();
                    String id = readNonEmpty("Theater ID to edit: ");
                    Theater t = system.getTheater(id);
                    if (t == null) {
                        out.println("[Error / خطأ] Theater not found: " + id);
                        continue;
                    }
                    String name = readOptional("Name [" + t.getName() + "]: ", t.getName());
                    int cap = readOptionalInt("Capacity [" + t.getCapacity() + "]: ", t.getCapacity(), 1, 5000);
                    List<Booking> promoted = system.editTheater(id, name, cap);
                    out.println("[Done / تم] Theater updated.");
                    if (!promoted.isEmpty()) {
                        out.println("[Auto-Promoted / ترقية تلقائية] " + promoted.size() + " booking(s) confirmed:");
                        for (Booking b : promoted) {
                            out.println("  -> " + b);
                        }
                    }
                } else if (choice == 4) {
                    listTheaters();
                    String id = readNonEmpty("Theater ID to delete: ");
                    system.deleteTheater(id);
                    out.println("[Done / تم] Theater deleted.");
                }
            } catch (Exception e) {
                out.println("[Error / خطأ] " + e.getMessage());
            }
        }
    }

    private void listTheaters() {
        List<Theater> list = system.getAllTheaters();
        out.println("\nTheaters (" + list.size() + "):");
        for (Theater t : list) {
            out.println("  " + t);
        }
    }

    // ==================== 4. SCREENING SESSIONS ====================

    private void manageSessions() {
        while (true) {
            out.println("\n--- Manage Screening Sessions | إدارة جلسات العرض ---");
            out.println("1. List | عرض   2. Add | إضافة   3. Edit | تعديل   4. Delete | حذف   0. Back | رجوع");
            int choice = readInt("Option / اختر: ", 0, 4);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    listSessions();
                } else if (choice == 2) {
                    listMovies();
                    listTheaters();
                    String id = readNonEmpty("Session ID (e.g. SES-04): ");
                    String movieId = readNonEmpty("Movie ID: ");
                    String theaterId = readNonEmpty("Theater ID: ");
                    String dateTime = readNonEmpty("Date & Time (e.g. 2026-11-28 20:00): ");
                    system.addSession(id, movieId, theaterId, dateTime);
                    out.println("[Done / تم] Screening session added.");
                } else if (choice == 3) {
                    listSessions();
                    String id = readNonEmpty("Session ID to edit: ");
                    ScreeningSession s = system.getSession(id);
                    if (s == null) {
                        out.println("[Error / خطأ] Session not found: " + id);
                        continue;
                    }
                    listMovies();
                    listTheaters();
                    String movieId = readOptional("Movie ID [" + s.getMovie().getMovieId() + "]: ",
                            s.getMovie().getMovieId());
                    String theaterId = readOptional("Theater ID [" + s.getTheater().getTheaterId() + "]: ",
                            s.getTheater().getTheaterId());
                    String dateTime = readOptional("Date & Time [" + s.getDateTime() + "]: ", s.getDateTime());
                    List<Booking> promoted = system.editSession(id, movieId, theaterId, dateTime);
                    out.println("[Done / تم] Session updated.");
                    for (Booking b : promoted) {
                        out.println("  [Promoted] " + b);
                    }
                } else if (choice == 4) {
                    listSessions();
                    String id = readNonEmpty("Session ID to delete: ");
                    system.deleteSession(id);
                    out.println("[Done / تم] Session deleted.");
                }
            } catch (Exception e) {
                out.println("[Error / خطأ] " + e.getMessage());
            }
        }
    }

    private void listSessions() {
        List<ScreeningSession> list = system.getAllSessions();
        out.println("\nScreening Sessions (" + list.size() + "):");
        for (ScreeningSession s : list) {
            out.println("  " + s);
            out.println("    Available Seats: " + (s.getAvailableSeats().isEmpty() ? "FULL" : s.getAvailableSeats()));
            List<Booking> wl = s.getSortedWaitlist();
            if (!wl.isEmpty()) {
                out.println("    Priority Waitlist (next promoted first):");
                int rank = 1;
                for (Booking b : wl) {
                    out.println("      #" + rank + " " + b);
                    rank++;
                }
            }
        }
    }

    // ==================== 5. ATTENDEES ====================

    private void manageAttendees() {
        while (true) {
            out.println("\n--- Manage Attendees | إدارة الحضور ---");
            out.println("1. List | عرض   2. Add Regular | إضافة عادي   3. Add VIP | إضافة VIP   4. Edit | تعديل   5. Delete | حذف   0. Back | رجوع");
            int choice = readInt("Option / اختر: ", 0, 5);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    listAttendees();
                } else if (choice == 2 || choice == 3) {
                    boolean isVip = (choice == 3);
                    String id = readNonEmpty("Attendee ID (e.g. ATT-07): ");
                    String nameEn = readNonEmpty("English Name: ");
                    String nameAr = readNonEmpty("Arabic Name / الاسم بالعربية: ");
                    double price = readDouble("Base Ticket Price (BHD, >= 0): ", 0.0);
                    if (isVip) {
                        String snack = readNonEmpty("Free Snack Combo (e.g. Large Popcorn & Drink): ");
                        system.addAttendee(new VipAttendee(id, nameEn, nameAr, price, snack));
                    } else {
                        system.addAttendee(new Attendee(id, nameEn, nameAr, price));
                    }
                    out.println("[Done / تم] Attendee added.");
                } else if (choice == 4) {
                    listAttendees();
                    String id = readNonEmpty("Attendee ID to edit: ");
                    Attendee a = system.getAttendee(id);
                    if (a == null) {
                        out.println("[Error / خطأ] Attendee not found: " + id);
                        continue;
                    }
                    String nameEn = readOptional("English Name [" + a.getNameEn() + "]: ", a.getNameEn());
                    String nameAr = readOptional("Arabic Name [" + a.getNameAr() + "]: ", a.getNameAr());
                    double price = readOptionalDouble("Base Ticket Price [" + a.getTicketPrice() + "]: ",
                            a.getTicketPrice(), 0.0);
                    boolean makeVip = readYesNo("VIP? (y/n) [" + (a.isVip() ? "y" : "n") + "]: ", a.isVip());
                    String snack = "";
                    if (makeVip) {
                        String defSnack = (a instanceof VipAttendee)
                                ? ((VipAttendee) a).getFreeSnackCombo() : "Large Popcorn & Drink";
                        snack = readOptional("Free Snack Combo [" + defSnack + "]: ", defSnack);
                    }
                    system.editAttendee(id, nameEn, nameAr, price, makeVip, snack);
                    out.println("[Done / تم] Attendee updated.");
                } else if (choice == 5) {
                    listAttendees();
                    String id = readNonEmpty("Attendee ID to delete: ");
                    system.deleteAttendee(id);
                    out.println("[Done / تم] Attendee deleted.");
                }
            } catch (Exception e) {
                out.println("[Error / خطأ] " + e.getMessage());
            }
        }
    }

    private void listAttendees() {
        List<Attendee> list = system.getAllAttendees();
        out.println("\nAttendees (" + list.size() + "):");
        for (Attendee a : list) {
            out.println("  " + a.getDetails());
        }
    }

    // ==================== 6. CREATE BOOKING ====================

    private void createBooking() {
        try {
            out.println("\n--- Create Booking | إنشاء حجز ---");
            listSessions();
            listAttendees();

            String nextId = system.generateNextBookingId();
            String bookingId = readOptional("Booking ID [Enter for " + nextId + "]: ", nextId);
            String attendeeId = readNonEmpty("Attendee ID: ");
            String sessionId = readNonEmpty("Session ID: ");

            Booking b = system.createBooking(bookingId, attendeeId, sessionId);
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                out.println("[CONFIRMED / حجز مؤكد] Assigned seat: " + b.getSeatNumber());
            } else {
                out.println("[WAITLISTED / قائمة الانتظار] Session is full. Added to priority waitlist.");
            }
            out.println("  " + b);
        } catch (Exception e) {
            out.println("[Error / خطأ] " + e.getMessage());
        }
    }

    // ==================== 7. EDIT / CANCEL BOOKING ====================

    private void editOrCancelBooking() {
        while (true) {
            out.println("\n--- Edit / Cancel Booking | تعديل / إلغاء حجز ---");
            out.println("1. List All Bookings | عرض الحجوزات");
            out.println("2. Cancel Booking (Auto VIP Waitlist Promotion) | إلغاء حجز");
            out.println("3. Change Seat (Confirmed Booking) | تغيير المقعد");
            out.println("4. Transfer Booking to Another Session | نقل إلى جلسة أخرى");
            out.println("0. Back | رجوع");
            int choice = readInt("Option / اختر: ", 0, 4);
            if (choice == 0) {
                return;
            }
            try {
                if (choice == 1) {
                    listBookings();
                } else if (choice == 2) {
                    listBookings();
                    String id = readNonEmpty("Enter Booking ID to cancel / رقم الحجز للإلغاء: ");
                    Booking promoted = system.cancelBooking(id);
                    out.println("[CANCELLED / تم الإلغاء] Booking " + id + " has been cancelled.");
                    if (promoted != null) {
                        out.println("[WAITLIST PROMOTION / ترقية تلقائية] Promoted to seat "
                                + promoted.getSeatNumber() + ":");
                        out.println("  -> " + promoted);
                    }
                } else if (choice == 3) {
                    listBookings();
                    String id = readNonEmpty("Enter CONFIRMED Booking ID: ");
                    Booking b = system.searchBookingById(id);
                    if (b == null) {
                        out.println("[Error / خطأ] Booking not found.");
                        continue;
                    }
                    out.println("Available seats: " + b.getSession().getAvailableSeats());
                    String newSeat = readNonEmpty("Enter new seat (e.g. S-03): ");
                    system.changeBookingSeat(id, newSeat);
                    out.println("[Done / تم] Seat changed: " + b);
                } else if (choice == 4) {
                    listBookings();
                    String id = readNonEmpty("Enter active Booking ID to transfer: ");
                    listSessions();
                    String targetSession = readNonEmpty("Enter Target Session ID: ");
                    Booking promotedInOld = system.transferBookingSession(id, targetSession);
                    out.println("[Done / تم] Booking transferred: " + system.searchBookingById(id));
                    if (promotedInOld != null) {
                        out.println("[WAITLIST PROMOTION in old session]: " + promotedInOld);
                    }
                }
            } catch (Exception e) {
                out.println("[Error / خطأ] " + e.getMessage());
            }
        }
    }

    private void listBookings() {
        List<Booking> list = system.getAllBookings();
        out.println("\nBookings (" + list.size() + "):");
        for (Booking b : list) {
            out.println("  " + b);
        }
    }

    // ==================== 8. SEARCH ====================

    private void searchMenu() {
        while (true) {
            out.println("\n--- Search | البحث ---");
            out.println("1. Search Movies by English/Arabic Title | البحث عن فيلم");
            out.println("2. Search Booking by ID (O(1) HashMap)   | البحث عن حجز");
            out.println("0. Back | رجوع");
            int choice = readInt("Option / اختر: ", 0, 2);
            if (choice == 0) {
                return;
            }
            if (choice == 1) {
                String query = readNonEmpty("Enter English or Arabic title keyword / كلمة البحث: ");
                List<Movie> found = system.searchMoviesByTitle(query);
                if (found.isEmpty()) {
                    out.println("No matching movies found. / لا توجد نتائج.");
                } else {
                    out.println("Matches (" + found.size() + "):");
                    for (Movie m : found) {
                        out.println("  " + m);
                    }
                }
            } else if (choice == 2) {
                String id = readNonEmpty("Enter Booking ID (e.g. BKG-001): ");
                Booking b = system.searchBookingById(id);
                if (b == null) {
                    out.println("Booking not found. / الحجز غير موجود.");
                } else {
                    out.println("Found / تم العثور عليه:");
                    out.println("  " + b);
                }
            }
        }
    }

    // ==================== 9. REPORT ====================

    private void showReport() {
        out.println("\n=========================================================================");
        out.println(" SYSTEM SUMMARY REPORT | التقرير الشامل للنظام");
        out.println("=========================================================================");
        out.printf("  Total Confirmed Bookings  | الحجوزات المؤكدة : %d%n", system.getTotalConfirmedBookings());
        out.printf("  Total Waitlist Size       | قائمة الانتظار   : %d%n", system.getTotalWaitlistSize());
        out.printf("  Total Cancelled Bookings  | الحجوزات الملغاة : %d%n", system.getTotalCancelledBookings());
        out.printf("  Total Seats Remaining     | المقاعد المتبقية : %d / %d%n",
                system.getTotalSeatsRemaining(), system.getTotalCapacity());
        out.printf("  Total Ticket Revenue      | إجمالي الإيرادات : %.2f BHD%n", system.getTotalTicketRevenue());
        out.println("-------------------------------------------------------------------------");
        out.println(" Per-Session Breakdown | تفاصيل كل جلسة:");
        for (ScreeningSession s : system.getAllSessions()) {
            out.printf("  [%s] %s (%s) | Confirmed: %d/%d | Remaining: %d | Waitlist: %d | Revenue: %.2f BHD%n",
                    s.getSessionId(), s.getMovie().getTitleEn(), s.getMovie().getTitleAr(),
                    s.getConfirmedCount(), s.getCapacity(), s.getSeatsRemaining(),
                    s.getWaitlistCount(), system.getSessionRevenue(s));
        }
        out.println("=========================================================================");
    }

    // ==================== 10. SAVE / RELOAD / EXIT ====================

    private boolean saveReloadOrExit() {
        out.println("\n--- Save & Reload Data (UTF-8) / Exit ---");
        out.println("1. Save Data Now | حفظ الآن");
        out.println("2. Reload Data from Disk | استعادة من الملفات");
        out.println("3. Save & Exit | حفظ وخروج");
        out.println("4. Exit Without Saving | خروج بدون حفظ");
        out.println("0. Back | رجوع");
        int choice = readInt("Option / اختر: ", 0, 4);

        if (choice == 1) {
            try {
                fileManager.saveAll(system);
                out.println("[Saved / تم الحفظ] Data saved in UTF-8 inside data/.");
            } catch (IOException e) {
                out.println("[Error / خطأ] Save failed: " + e.getMessage());
            }
            return true;
        } else if (choice == 2) {
            try {
                fileManager.loadAll(system);
                out.println("[Loaded / تم الاستعادة] Data reloaded from data/.");
            } catch (Exception e) {
                out.println("[Error / خطأ] Reload failed: " + e.getMessage());
            }
            return true;
        } else if (choice == 3) {
            saveOnExit();
            out.println("Goodbye! / مع السلامة!");
            return false;
        } else if (choice == 4) {
            out.println("Goodbye! / مع السلامة!");
            return false;
        }
        return true;
    }

    private void saveOnExit() {
        try {
            fileManager.saveAll(system);
            out.println("[Saved / تم الحفظ] All files saved to data/.");
        } catch (IOException e) {
            out.println("[Error / خطأ] Could not save on exit: " + e.getMessage());
        }
    }

    // ==================== INPUT VALIDATION HELPERS ====================

    private String readNonEmpty(String prompt) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            out.println("[Error / خطأ] Input cannot be empty. / الإدخال لا يمكن أن يكون فارغاً.");
        }
    }

    private String readOptional(String prompt, String currentValue) {
        out.print(prompt);
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? currentValue : line;
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    out.println("[Error / خطأ] Enter a number between " + min + " and " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                out.println("[Error / خطأ] Invalid number. Please enter digits only. / يرجى إدخال رقم صحيح.");
            }
        }
    }

    private int readOptionalInt(String prompt, int currentValue, int min, int max) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    out.println("[Error / خطأ] Enter a number between " + min + " and " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                out.println("[Error / خطأ] Invalid number. / رقم غير صالح.");
            }
        }
    }

    private double readDouble(String prompt, double min) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value < min) {
                    out.println("[Error / خطأ] Number must be >= " + min + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                out.println("[Error / خطأ] Invalid decimal number. / رقم عشري غير صالح.");
            }
        }
    }

    private double readOptionalDouble(String prompt, double currentValue, double min) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return currentValue;
            }
            try {
                double value = Double.parseDouble(line);
                if (value < min) {
                    out.println("[Error / خطأ] Number must be >= " + min + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                out.println("[Error / خطأ] Invalid decimal number. / رقم عشري غير صالح.");
            }
        }
    }

    private boolean readYesNo(String prompt, boolean defaultValue) {
        while (true) {
            out.print(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.isEmpty()) {
                return defaultValue;
            }
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            out.println("[Error / خطأ] Please type y or n.");
        }
    }
}

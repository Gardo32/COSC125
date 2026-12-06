# AUBH Movie Night Management System
## COSC 125 – Data Structures and Programming Techniques (Fall 2026)
### Implementation and Testing Report Sections

---

# 5. Implementation

## 5.1 System Architecture & Mapping to COSC 125 Requirements

The **AUBH Movie Night Management System** is implemented in Java (default package, directly runnable from `Main.java`) using 12 modular classes. Every required concept from the COSC 125 Course Project specification is integrated into the design:

| Course Concept | Implementation in Our Project |
|---|---|
| **Classes & Objects (at least 3 classes)** | 12 cohesive classes: `Main`, `MenuUI`, `CinemaSystem`, `FileManager`, `ScreeningSession`, `Booking`, `BookingStatus`, `BookingPriorityComparator`, `Attendee`, `VipAttendee`, `Movie`, `Theater`. |
| **Inheritance & Polymorphism** | `VipAttendee extends Attendee`, overriding `isVip()`, `getFinalPrice()`, and `getDetails()` to add VIP lounge/snack fees (+3.00 BHD) and complimentary snack combos. |
| **Class as an Attribute Type (Composition)** | `ScreeningSession` contains `Movie` and `Theater` attributes; `Booking` contains `Attendee` and `ScreeningSession` attributes; `MenuUI` holds `CinemaSystem` and `FileManager`. |
| **Java Collections Framework (at least 3 structures)** | Uses **5** JCF data structures: `HashMap`, `LinkedList`, `PriorityQueue`, `TreeSet`, and `ArrayList`. |
| **Text File I/O** | `FileManager` reads and writes 5 structured UTF-8 text files in `data/` (`movies.txt`, `theaters.txt`, `attendees.txt`, `sessions.txt`, `bookings.txt`) using `BufferedReader` and `BufferedWriter`. |
| **Arabic Language Input/Output** | Explicit `StandardCharsets.UTF_8` configuration in `Main` (`PrintStream` and `Scanner`) and `FileManager`, supporting bilingual English/Arabic menus, movie titles, attendee names, and Arabic substring search. |
| **Menu-Driven Application** | 10-option interactive console menu covering Help, CRUD Data Management (Movies, Theaters, Sessions, Attendees, Bookings), Search, Summary Reports, Save/Reload, and Quit. |

---

## 5.2 Explanation of Core Code Components

### 5.2.1 Domain Models & Inheritance (`Attendee`, `VipAttendee`, `Movie`, `Theater`, `BookingStatus`, `Booking`)

1. **`Attendee` & `VipAttendee` (Inheritance & Polymorphism)**
   - `Attendee` stores `id`, `nameEn`, `nameAr`, and `ticketPrice`. Its `getFinalPrice()` returns `ticketPrice` and `isVip()` returns `false`.
   - `VipAttendee` inherits from `Attendee`, adds `freeSnackCombo`, and overrides `isVip()` to return `true` and `getFinalPrice()` to return `getTicketPrice() + VIP_FEE` (`+3.00 BHD`).
   - Because `Booking.getPrice()` calls `attendee.getFinalPrice()`, revenue calculation automatically handles both Regular and VIP attendees through polymorphism without conditional type-checking.

2. **`Movie` & `Theater`**
   - `Movie` stores bilingual titles (`titleEn` and `titleAr`), `genre`, and `durationMinutes` (validated `> 0`). Its helper method `matchesTitle(String query)` performs a case-insensitive substring check across both `titleEn` and `titleAr` so users can search in either English or Arabic.
   - `Theater` stores `theaterId`, `name`, and `capacity`, enforcing `capacity > 0` in both its constructor and `setCapacity()`.

3. **`BookingStatus` & `Booking`**
   - `BookingStatus` is an `enum` with three lifecycle states: `CONFIRMED`, `WAITLISTED`, and `CANCELLED`.
   - `Booking` links an `Attendee` and a `ScreeningSession`, tracks `seatNumber` (`"S-01"`, etc., or `null` when waitlisted/cancelled), records creation `timestamp` (`System.currentTimeMillis()`), and assigns a monotonically increasing `sequenceNumber` via a `static` counter (`nextSequence++`) for deterministic FIFO tie-breaking.

---

### 5.2.2 Priority Waitlist & Dynamic Seat Management (`BookingPriorityComparator`, `ScreeningSession`)

1. **`BookingPriorityComparator` (`Comparator<Booking>`)**
   Enforces a strict three-level priority ordering for the `PriorityQueue` waitlist in $O(1)$ per comparison:
   - **Rule 1 (Tier):** VIP bookings (`attendee.isVip() == true`) strictly precede Regular bookings.
   - **Rule 2 (Time):** Within the same tier, earlier `timestamp` precedes later `timestamp`.
   - **Rule 3 (Deterministic Tie-Break):** If two bookings share the exact same millisecond timestamp, the lower `sequenceNumber` precedes the higher `sequenceNumber` (FIFO).

   ```java
   public int compare(Booking b1, Booking b2) {
       boolean vip1 = b1.getAttendee().isVip();
       boolean vip2 = b2.getAttendee().isVip();
       if (vip1 && !vip2) return -1;
       if (!vip1 && vip2) return 1;

       if (b1.getTimestamp() < b2.getTimestamp()) return -1;
       if (b1.getTimestamp() > b2.getTimestamp()) return 1;

       return Long.compare(b1.getSequenceNumber(), b2.getSequenceNumber());
   }
   ```

2. **`ScreeningSession`**
   - **Dynamic Capacity:** Capacity is never duplicated in a separate field; `getCapacity()` always delegates directly to `theater.getCapacity()`. This guarantees `confirmedBookings.size()` never exceeds the assigned theater's capacity.
   - **Confirmed Bookings (`LinkedList<Booking>`):** New confirmed bookings are appended to the tail via `confirmedBookings.addLast(booking)` in $O(1)$ time.
   - **Available Seats (`TreeSet<String>`):** Initialized with `"S-01"` through `"S-XX"`. Calling `availableSeats.pollFirst()` always assigns the lowest available seat in $O(\log C)$ time, and `availableSeats.add(seat)` returns a freed seat in $O(\log C)$ time.
   - **Priority Waitlist (`PriorityQueue<Booking>`):** Initialized with `new BookingPriorityComparator()`. Inserting a waitlisted booking takes $O(\log w)$ time via `offer()`, and promoting the highest-priority attendee takes $O(\log w)$ time via `pollNextWaitlisted()` (which also safely skips any stale cancelled entries).

---

### 5.2.3 Business Logic & Referential Integrity (`CinemaSystem`)

`CinemaSystem` manages all five core collections using `HashMap<String, T>` (`movies`, `theaters`, `attendees`, `sessions`, `bookings`), providing average-case $O(1)$ ID-based lookups. Key business rules enforced include:

- **Unique ID Enforcement:** Adding a Movie, Theater, Attendee, Session, or Booking checks `containsKey(id)` in $O(1)$ before insertion.
- **Referential Integrity:**
  - A Movie or Theater cannot be deleted while referenced by any `ScreeningSession`.
  - A Screening Session or Attendee cannot be deleted while it has active (`CONFIRMED` or `WAITLISTED`) bookings.
- **Theater Capacity Consistency:** Editing a theater's capacity rejects any value smaller than the current `confirmedBookings.size()` of any session in that theater. If capacity is increased, `refreshSeatsAfterCapacityChange()` adds the new seats and automatically promotes waiting attendees in priority order.
- **Duplicate Booking Prevention:** Before creating a booking, `session.hasActiveBooking(attendeeId)` prevents the same attendee from holding multiple active (`CONFIRMED` or `WAITLISTED`) bookings in the same session.
- **Booking Cancellation & Automatic Promotion:**
  - Looks up the booking in `bookings` in $O(1)$.
  - If `CONFIRMED`: removes it from `session.confirmedBookings` ($O(n)$), marks it `CANCELLED`, and calls `session.pollNextWaitlisted()` ($O(\log w)$). If a waiting booking exists, it receives the freed seat immediately and is appended to `confirmedBookings` ($O(1)$); otherwise, the seat is returned to `availableSeats` ($O(\log C)$).
  - If `WAITLISTED`: removes it from the waitlist and marks it `CANCELLED` so it can never be promoted.
- **Bilingual Search & Reporting:**
  - `searchMoviesByTitle(query)` scans movies using `movie.matchesTitle(query)` across English and Arabic titles.
  - `searchBookingById(bookingId)` retrieves any booking directly from `bookings` in $O(1)$.
  - Reporting methods aggregate total confirmed bookings, waitlist size, cancelled bookings, remaining seats, and total ticket revenue (summing `booking.getPrice()` across all `CONFIRMED` bookings).

---

### 5.2.4 UTF-8 File Persistence & Dependency-Ordered Loading (`FileManager`)

`FileManager` saves all 5 entity collections inside the `data/` directory using `StandardCharsets.UTF_8` and pipe (`|`) delimiters:

- **Safe Escaping:** Helper methods `encode()` and `decode()` escape `%` (`%25`), `|` (`%7C`), and line breaks so Arabic characters and special punctuation never corrupt file columns.
- **Dependency-Ordered Loading:** On startup (`loadAll()`), files are loaded in strict dependency order so object references always resolve:
  1. `movies.txt`, `theaters.txt`, and `attendees.txt` (independent root entities)
  2. `sessions.txt` (links each session to its `Movie` and `Theater` by ID)
  3. `bookings.txt` (sorted by ascending `sequenceNumber`, linking each booking to its `Attendee` and `ScreeningSession`, restoring exact `status`, `seatNumber`, `timestamp`, `sequenceNumber`, `confirmedBookings`, `waitlist`, and `availableSeats`)
- **First-Run Seed Data:** If the `data/` files do not yet exist, `loadSeedData()` populates realistic bilingual AUBH sample records (including full session `SES-01` with Regular `BKG-004` waitlisted before VIP `BKG-005`) and saves them immediately.

---

### 5.2.5 Bilingual Console Interface & Defensive Input Handling (`MenuUI` & `Main`)

- `Main.java` configures `new PrintStream(System.out, true, StandardCharsets.UTF_8)` and `new Scanner(System.in, StandardCharsets.UTF_8)`, loads persisted data (or seed data on first launch), and starts `MenuUI`.
- `MenuUI` displays bilingual English/Arabic prompts and validates all numeric and text input via helper methods (`readInt`, `readDouble`, `readNonEmpty`, `readOptional`) wrapped in `try-catch (NumberFormatException)` loops so malformed inputs print a clear bilingual error message without crashing the application.

---

## 5.3 Data Structures & Time Complexity Analysis (Efficiency)

| Operation | Data Structure Used | Average Time Complexity | Justification |
|---|---|---|---|
| Lookup / Add Entity or Booking by ID | `HashMap<String, T>` | $O(1)$ | Direct hash-table key lookup avoids linear scans. |
| Confirm Booking (Append to Session) | `LinkedList<Booking>` | $O(1)$ | Tail insertion (`addLast`) preserves confirmation order in constant time. |
| Allocate Lowest Seat / Release Seat | `TreeSet<String>` | $O(\log C)$ | Balanced Red-Black tree keeps seats sorted (`S-01`, `S-02`, ...); `pollFirst()` and `add()` are logarithmic in capacity $C$. |
| Add to Waitlist / Poll Next Priority | `PriorityQueue<Booking>` | $O(\log w)$ | Binary heap with `BookingPriorityComparator` maintains VIP/timestamp priority without re-sorting the entire queue on every insertion. |
| Cancel Confirmed Booking | `HashMap` + `LinkedList` + `PriorityQueue` | $O(n + \log w)$ | $O(1)$ lookup + $O(n)$ list removal (small per-session confirmed list) + $O(\log w)$ heap promotion. |
| Search Booking by ID | `HashMap<String, Booking>` | $O(1)$ | Instant ID lookup regardless of total booking count. |
| Search Movies by English/Arabic Title | `ArrayList<Movie>` scan | $O(M \cdot L)$ | Checks substring match on both English and Arabic titles across $M$ movies of title length $L$. |
| System Summary Report | Iteration over `bookings` & `sessions` | $O(B + S)$ | Single pass over bookings and sessions computes totals and revenue. |

---

# 6. Testing

## 6.1 Testing Environment & Compilation

- **JDK Version:** OpenJDK 21 (compatible with Java 11+)
- **Compile Command:**
  ```bash
  mkdir -p bin
  javac -encoding UTF-8 -Xlint:all -Werror -d bin *.java
  ```
  *Result:* Compiled cleanly into `bin/` with **0 errors and 0 warnings**.
- **Run Command:**
  ```bash
  java -Dfile.encoding=UTF-8 -cp bin Main
  ```

---

## 6.2 Comprehensive Test Case Summary Table

All core operations, edge cases, data-structure invariants, and UTF-8 persistence scenarios were executed against the compiled application.

| Test ID | Feature / Operation Tested | Test Input / Action | Expected Behavior | Actual Result | Status |
|---|---|---|---|---|---|
| **TC-01** | First-Run Seed Initialization | Delete `data/` and run `Main` | Automatically creates 5 UTF-8 files in `data/` with bilingual seed data | `[Startup] First run: created default bilingual seed data in data/.` | **PASS** |
| **TC-02** | Input Validation (Malformed Input) | Enter `"xyz"` at main menu prompt | Prints bilingual error message without crashing; reprompts user | `[Error / خطأ] Invalid number. Please enter digits only. / يرجى إدخال رقم صحيح.` | **PASS** |
| **TC-03** | Bilingual Help Menu | Select Option `1` | Displays both English and Arabic usage instructions and VIP rules | Full English & Arabic guide displayed cleanly | **PASS** |
| **TC-04** | Movie CRUD (Add, Edit, List, Delete) | Add `MOV-05` (`Interstellar` / `بين النجوم`), edit to IMAX, delete `MOV-05` | Movie added, updated with Arabic title intact, and deleted cleanly | Added, listed, updated, and deleted without errors | **PASS** |
| **TC-05** | Referential Integrity (Movie Delete) | Attempt to delete `MOV-01` (used by `SES-01`) | Deletion blocked with clear validation error | `[Error / خطأ] Cannot delete movie MOV-01: it is used by session SES-01.` | **PASS** |
| **TC-06** | Theater Capacity Validation | Attempt to reduce `THT-01` capacity from `3` to `2` while `SES-01` has 3 confirmed bookings | Capacity reduction blocked to protect confirmed seats | `[Error / خطأ] Cannot reduce capacity to 2: session SES-01 already has 3 confirmed bookings.` | **PASS** |
| **TC-07** | Attendee CRUD (Regular & VIP) | Add Regular `ATT-07` (`Layla Al-Saffar / ليلى الصفار`, 4.00 BHD) & VIP `ATT-08` (`Khalid Al-Buainain / خالد البوعينين`, 4.00 + 3.00 BHD, `Nachos & Soda`) | Regular shows `4.00 BHD`; VIP shows `7.00 BHD` with snack combo | Both attendees listed with accurate polymorphic pricing and Arabic names | **PASS** |
| **TC-08** | Booking Confirmation (Available Seats) | Book `BKG-008` for `ATT-07` in `SES-03` (0/2 confirmed) | Status set to `CONFIRMED`, lowest seat `S-01` assigned | `[CONFIRMED / حجز مؤكد] Assigned seat: S-01` | **PASS** |
| **TC-09** | Duplicate Active Booking Prevention | Attempt second booking `BKG-DUP` for `ATT-07` in `SES-03` | Blocked because `ATT-07` already has an active booking in `SES-03` | `[Error / خطأ] Attendee ATT-07 already has an active booking in session SES-03.` | **PASS** |
| **TC-10** | Auto-Waitlist & VIP Priority Ordering | Book VIP `BKG-009` (`ATT-08`) into full `SES-01` (3/3 confirmed) | Status set to `WAITLISTED`; placed `#2` behind earlier VIP `BKG-005` (`#1`), and strictly ahead of earlier Regular `BKG-004` (`#3`) | Waitlist ordered: `#1 BKG-005 [VIP]`, `#2 BKG-009 [VIP]`, `#3 BKG-004 [REG]` | **PASS** |
| **TC-11** | Edit Booking (Change Seat) | Change `BKG-008` in `SES-03` from `S-01` to available seat `S-02` | `S-01` released back to `TreeSet`; `BKG-008` assigned `S-02` | `[Done / تم] Seat changed: [BKG-008] ... Seat: S-02` | **PASS** |
| **TC-12** | Cancel Booking & Auto VIP Waitlist Promotion | Cancel `BKG-001` (`ATT-01`, seat `S-01`) in `SES-01` | `BKG-001` marked `CANCELLED`; `BKG-005` (VIP) promoted automatically into freed seat `S-01` ahead of Regular `BKG-004`; `SES-01` revenue rises from `15.00` to `18.00 BHD` | `[WAITLIST PROMOTION / ترقية تلقائية] Promoted to seat S-01: -> [BKG-005] CONFIRMED ... Yusuf Al-Haddad (يوسف الحداد) [VIP]` | **PASS** |
| **TC-13** | Bilingual Search & $O(1)$ Booking Search | Search movies by Arabic `"الرسالة"`, English `"dune"`, and Booking ID `"BKG-005"` | Returns `MOV-02`, `MOV-01`, and updated `CONFIRMED` record for `BKG-005` | All 3 searches returned exact expected records | **PASS** |
| **TC-14** | UTF-8 Save, Restart & Reload Persistence | Save & Exit (`10 -> 3`), relaunch `Main`, Reload (`10 -> 2`), view Report (`9`) | Restores exact counts (`6` confirmed, `2` waitlisted, `1` cancelled, `4/10` seats remaining, `33.00 BHD` revenue) and Arabic strings without corruption | `[Startup] Loaded existing UTF-8 data from data/.` and exact report totals matched | **PASS** |

---

## 6.3 Verified Test Execution Outputs & Screenshot Placeholders

*(Note for Final Report submission: Run `java -Dfile.encoding=UTF-8 Main` in your terminal/IDE and paste your captured screenshots into the figure boxes below alongside the verified outputs.)*

### Test Run A: Startup, Malformed Input Validation & Bilingual Help (TC-01 to TC-03)

```text
[Startup] First run: created default bilingual seed data in data/.
=========================================================================
 AUBH Movie Night Management System | نظام إدارة ليلة الأفلام - AUBH
 COSC 125 - Data Structures and Programming Techniques
=========================================================================

Choose an option (1-10) / اختر (1-10): xyz
[Error / خطأ] Invalid number. Please enter digits only. / يرجى إدخال رقم صحيح.
Choose an option (1-10) / اختر (1-10): 1

=== HELP & INSTRUCTIONS (English) ===
- Add/Edit/Delete Movies (English & Arabic), Theaters, Sessions, and Attendees.
- Regular attendees pay the base ticket price.
- VIP attendees pay base price + 3.00 BHD and receive a free snack combo plus waitlist priority.
- When a session is full, bookings go into a PriorityQueue waitlist:
  1) VIP strictly before Regular
  2) Earlier timestamp first
  3) Lower sequenceNumber first (FIFO tie-break)
- Cancelling a CONFIRMED booking frees its seat and promotes the top waitlisted attendee.
- All 5 files are stored in 'data/' using UTF-8 encoding.

=== المساعدة والتعليمات (العربية) ===
- يمكنك إضافة وتعديل وحذف وعرض الأفلام والقاعات وجلسات العرض والحضور.
- يدفع الحضور العاديون السعر الأساسي، ويدفع حضور VIP السعر الأساسي + 3.00 د.ب مع وجبة خفيفة مجانية.
...
```
> **[Figure 1 – Insert Screenshot: Main Menu, Invalid Input Handling, and Bilingual Help Screen]**

---

### Test Run B: Movie & Theater CRUD, Referential Integrity & Capacity Guard (TC-04 to TC-06)

```text
--- Manage Movies | إدارة الأفلام ---
Movies (5):
  [MOV-01] Dune: Part Two (كثيب: الجزء الثاني) | Genre: Sci-Fi | 166 min
  [MOV-02] The Message (الرسالة) | Genre: Historical Drama | 177 min
  [MOV-03] Inception (بداية) | Genre: Sci-Fi Thriller | 148 min
  [MOV-04] Spirited Away (المخطوفة) | Genre: Animation | 125 min
  [MOV-05] Interstellar (IMAX) (بين النجوم (آيماكس)) | Genre: Sci-Fi | 169 min
Movie ID to delete: MOV-01
[Error / خطأ] Cannot delete movie MOV-01: it is used by session SES-01.
Movie ID to delete: MOV-05
[Done / تم] Movie deleted.

--- Manage Theaters | إدارة القاعات ---
Theater ID to edit: THT-01
Name [AUBH Auditorium A]: AUBH Auditorium A
Capacity [3]: 2
[Error / خطأ] Cannot reduce capacity to 2: session SES-01 already has 3 confirmed bookings.
```
> **[Figure 2 – Insert Screenshot: Movie CRUD, Referential Integrity Block, and Theater Capacity Validation]**

---

### Test Run C: Regular & VIP Attendees, Booking Creation, Duplicate Check & Priority Waitlist (TC-07 to TC-10)

```text
Attendees (8):
  [ATT-01] Ahmed Al-Khalifa (أحمد الخليفة) | Regular | Price: 4.00 BHD
  [ATT-03] Fatima Al-Doseri (فاطمة الدوسري) | VIP | Price: 7.00 BHD (Base 4.00 + VIP 3.00) | Snack: Large Popcorn & Karak Tea
  [ATT-07] Layla Al-Saffar (ليلى الصفار) | Regular | Price: 4.00 BHD
  [ATT-08] Khalid Al-Buainain (خالد البوعينين) | VIP | Price: 7.00 BHD (Base 4.00 + VIP 3.00) | Snack: Nachos & Soda

--- Create Booking | إنشاء حجز ---
Booking ID [Enter for BKG-008]: BKG-008
Attendee ID: ATT-07
Session ID: SES-03
[CONFIRMED / حجز مؤكد] Assigned seat: S-01
  [BKG-008] CONFIRMED | Session: SES-03 (Inception) | Attendee: Layla Al-Saffar (ليلى الصفار) [REG] | Seat: S-01 | Price: 4.00 BHD | Seq#8

--- Duplicate Active Booking Attempt ---
Booking ID: BKG-DUP | Attendee ID: ATT-07 | Session ID: SES-03
[Error / خطأ] Attendee ATT-07 already has an active booking in session SES-03.

--- Auto-Waitlist in Full Session SES-01 ---
Booking ID: BKG-009 | Attendee ID: ATT-08 | Session ID: SES-01
[WAITLISTED / قائمة الانتظار] Session is full. Added to priority waitlist.

Screening Sessions (SES-01 Priority Waitlist):
  [SES-01] Dune: Part Two (كثيب: الجزء الثاني) | Theater: AUBH Auditorium A [THT-01] | 2026-11-25 19:30 | Confirmed: 3/3 | Remaining: 0 | Waitlist: 3
    Available Seats: FULL
    Priority Waitlist (next promoted first):
      #1 [BKG-005] WAITLISTED | Attendee: Yusuf Al-Haddad (يوسف الحداد) [VIP] | Seq#5
      #2 [BKG-009] WAITLISTED | Attendee: Khalid Al-Buainain (خالد البوعينين) [VIP] | Seq#9
      #3 [BKG-004] WAITLISTED | Attendee: Omar Al-Zayani (عمر الزياني) [REG] | Seq#4
```
> **[Figure 3 – Insert Screenshot: VIP/Regular Attendees, Booking Confirmation, Duplicate Rejection, and Priority Waitlist Order]**

---

### Test Run D: Seat Change & Cancellation with Automatic VIP Waitlist Promotion (TC-11 & TC-12)

```text
--- Edit / Cancel Booking | تعديل / إلغاء حجز ---
Enter CONFIRMED Booking ID: BKG-008
Available seats: [S-02]
Enter new seat (e.g. S-03): S-02
[Done / تم] Seat changed: [BKG-008] CONFIRMED | Session: SES-03 (Inception) | Attendee: Layla Al-Saffar (ليلى الصفار) [REG] | Seat: S-02 | Price: 4.00 BHD | Seq#8

Enter Booking ID to cancel / رقم الحجز للإلغاء: BKG-001
[CANCELLED / تم الإلغاء] Booking BKG-001 has been cancelled.
[WAITLIST PROMOTION / ترقية تلقائية] Promoted to seat S-01:
  -> [BKG-005] CONFIRMED | Session: SES-01 (Dune: Part Two) | Attendee: Yusuf Al-Haddad (يوسف الحداد) [VIP] | Seat: S-01 | Price: 7.00 BHD | Seq#5
```
> **[Figure 4 – Insert Screenshot: Changing Seat and Cancelling BKG-001 Triggering VIP BKG-005 Promotion to S-01]**

---

### Test Run E: Bilingual Search, UTF-8 Reload & System Summary Report (TC-13 & TC-14)

```text
--- Search | البحث ---
Option / اختر: 1
Enter English or Arabic title keyword / كلمة البحث: الرسالة
Matches (1):
  [MOV-02] The Message (الرسالة) | Genre: Historical Drama | 177 min

Option / اختر: 1
Enter English or Arabic title keyword / كلمة البحث: dune
Matches (1):
  [MOV-01] Dune: Part Two (كثيب: الجزء الثاني) | Genre: Sci-Fi | 166 min

Option / اختر: 2
Enter Booking ID (e.g. BKG-001): BKG-005
Found / تم العثور عليه:
  [BKG-005] CONFIRMED | Session: SES-01 (Dune: Part Two) | Attendee: Yusuf Al-Haddad (يوسف الحداد) [VIP] | Seat: S-01 | Price: 7.00 BHD | Seq#5

--- Save & Reload Data (UTF-8) / Exit ---
Option / اختر: 2
[Loaded / تم الاستعادة] Data reloaded from data/.

=========================================================================
 SYSTEM SUMMARY REPORT | التقرير الشامل للنظام
=========================================================================
  Total Confirmed Bookings  | الحجوزات المؤكدة : 6
  Total Waitlist Size       | قائمة الانتظار   : 2
  Total Cancelled Bookings  | الحجوزات الملغاة : 1
  Total Seats Remaining     | المقاعد المتبقية : 4 / 10
  Total Ticket Revenue      | إجمالي الإيرادات : 33.00 BHD
-------------------------------------------------------------------------
 Per-Session Breakdown | تفاصيل كل جلسة:
  [SES-01] Dune: Part Two (كثيب: الجزء الثاني) | Confirmed: 3/3 | Remaining: 0 | Waitlist: 2 | Revenue: 18.00 BHD
  [SES-02] The Message (الرسالة) | Confirmed: 2/5 | Remaining: 3 | Waitlist: 0 | Revenue: 11.00 BHD
  [SES-03] Inception (بداية) | Confirmed: 1/2 | Remaining: 1 | Waitlist: 0 | Revenue: 4.00 BHD
=========================================================================
```
> **[Figure 5 – Insert Screenshot: Bilingual Arabic/English Search, Reload Confirmation, and System Summary Report]**

---

## 6.4 Verification of Saved UTF-8 Files (`data/`)

Inspecting the persisted files confirms lossless UTF-8 Arabic encoding and clean pipe-delimited structure:

- **`data/movies.txt`:**
  ```text
  # movieId|titleEn|titleAr|genre|durationMinutes
  MOV-01|Dune: Part Two|كثيب: الجزء الثاني|Sci-Fi|166
  MOV-02|The Message|الرسالة|Historical Drama|177
  MOV-03|Inception|بداية|Sci-Fi Thriller|148
  MOV-04|Spirited Away|المخطوفة|Animation|125
  ```
- **`data/attendees.txt`:**
  ```text
  # type|id|nameEn|nameAr|ticketPrice|freeSnackCombo
  REG|ATT-01|Ahmed Al-Khalifa|أحمد الخليفة|4.0|
  VIP|ATT-03|Fatima Al-Doseri|فاطمة الدوسري|4.0|Large Popcorn & Karak Tea
  VIP|ATT-05|Yusuf Al-Haddad|يوسف الحداد|4.0|Caramel Popcorn & Cold Brew
  ```
- **`data/bookings.txt` (after cancellation & promotion):**
  - `BKG-001` saved as `CANCELLED` with empty seat field.
  - `BKG-005` saved as `CONFIRMED` with seat `S-01` and preserved `sequenceNumber = 5`.
  - `BKG-004` saved as `WAITLISTED` with empty seat field.

> **[Figure 6 – Insert Screenshot: Contents of UTF-8 Data Files inside `data/`]**

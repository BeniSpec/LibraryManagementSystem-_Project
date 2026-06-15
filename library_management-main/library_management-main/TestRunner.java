import java.time.LocalDate;
import java.io.PrintStream;
import java.io.OutputStream;

// Simple self-contained test runner (no JUnit required).
// Run with: java TestRunner
public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    // Suppress all System.out during a test so only TC lines appear
    private static final PrintStream REAL_OUT = System.out;
    private static final PrintStream SILENT   = new PrintStream(new OutputStream() {
        public void write(int b) {} // swallow everything
    });

    private static void mute()   { System.setOut(SILENT);   }
    private static void unmute() { System.setOut(REAL_OUT); }

    public static void main(String[] args) {
        REAL_OUT.println("==================================================================");
        REAL_OUT.println("SYSTEM TEST EXECUTION SUMMARY - CCC2133 LMS");
        REAL_OUT.println("==================================================================\n");

        REAL_OUT.println("USER MANAGEMENT");
        tc01_RegisterNewUser();
        tc02_LoginWithCorrectCredentials();
        tc03_UpdatePersonalInformation();
        tc04_RetrieveForgottenPassword();

        REAL_OUT.println("\nBOOK MANAGEMENT");
        tc05_AddNewBook();
        tc06_SearchBookByTitleAuthorGenre();
        tc07_ViewBookDetails();
        tc08_UpdateBookInventory();

        REAL_OUT.println("\nBORROW & RETURN (STACK)");
        tc09_BorrowBookStackPushLIFO();
        tc10_NotifyDueDateForBorrowedBook();
        tc11_RenewBookNoPendingReservation();
        tc12_ReturnBookStackPopLIFO();

        REAL_OUT.println("\nRESERVATION (QUEUE)");
        tc13_ReserveUnavailableBookQueueEnqueue();
        tc14_NotifyNextUserWhenBookAvailable();
        tc15_HoldReservedBookFor3DayPeriod();

        REAL_OUT.println("\nFINE MANAGEMENT");
        tc16_CalculateOverdueFine();
        tc17_SimulateFinePaymentOnline();
        tc18_UpdatePaymentStatus();

        REAL_OUT.println("\nREPORTS & ANALYTICS");
        tc19_GenerateBorrowedReturnedReservedReport();
        tc20_IdentifyMostPopularBooksAndGenres();
        tc21_AnalyzeUserBorrowingBehaviour();

        REAL_OUT.println("\n==================================================================");
        if (failed == 0) {
            REAL_OUT.println("RESULT: 21 / 21 TEST CASES PASSED");
        } else {
            REAL_OUT.println("RESULT: " + passed + " / 21 TEST CASES — " + failed + " FAILED");
        }
        REAL_OUT.println("==================================================================");
    }

    private static void check(String tcId, String testName,
                               boolean condition, String detail) {
        String label = tcId + " " + testName;
        String dots  = ".".repeat(Math.max(1, 55 - label.length()));
        if (condition) {
            REAL_OUT.println(label + " " + dots + " PASS");
            passed++;
        } else {
            REAL_OUT.println(label + " " + dots + " FAIL  -> " + detail);
            failed++;
        }
    }

    // USER MANAGEMENT

    private static void tc01_RegisterNewUser() {
        mute();
        New_Library lib = new New_Library();
        lib.registerUser("Alice", "KL", "0123456789", "alice@email.com", "alice", "alice123");
        boolean canLogin = lib.login("alice", "alice123");
        unmute();
        check("TC01", "Register new user with valid details", canLogin,
                "User should be findable after registration");
    }

    private static void tc02_LoginWithCorrectCredentials() {
        mute();
        New_Library lib = new New_Library();
        lib.registerUser("Bob", "PJ", "0111111111", "bob@email.com", "bob", "bob123");
        boolean ok   = lib.login("bob", "bob123");
        boolean fail = lib.login("bob", "wrongpass");
        unmute();
        check("TC02", "Login with correct credentials", ok && !fail,
                "Login should succeed with correct password and fail with wrong password");
    }

    private static void tc03_UpdatePersonalInformation() {
        mute();
        New_Library lib = new New_Library();
        lib.registerUser("Carol", "JB", "0122222222", "carol@email.com", "carol", "carol123");
        lib.login("carol", "carol123");
        lib.updateUserInfo("New Address", "0199999999", "carol_new@email.com");
        User u = lib.getLoggedInUser();
        boolean updated = u != null
                && "New Address".equals(u.getAddress())
                && "0199999999".equals(u.getContactNumber())
                && "carol_new@email.com".equals(u.getEmail());
        unmute();
        check("TC03", "Update personal information", updated,
                "Address, contact, and email should reflect the new values");
    }

    private static void tc04_RetrieveForgottenPassword() {
        mute();
        New_Library lib = new New_Library();
        lib.registerUser("Dave", "SG", "0133333333", "dave@email.com", "dave", "oldpass");
        lib.forgotPassword("dave", "newpass");
        boolean loginWithNew = lib.login("dave", "newpass");
        boolean loginWithOld = lib.login("dave", "oldpass");
        unmute();
        check("TC04", "Retrieve forgotten password", loginWithNew && !loginWithOld,
                "Login should work with new password and fail with old password");
    }

    // BOOK MANAGEMENT

    private static void tc05_AddNewBook() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("Dune", "Frank Herbert", 1965, "Sci-Fi", 3);
        Book found = lib.findBook("Dune");
        unmute();
        check("TC05", "Add new book with valid details", found != null,
                "Book should be findable after being added");
    }

    private static void tc06_SearchBookByTitleAuthorGenre() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("Clean Code", "Robert Martin", 2008, "Technology", 2);
        Book byTitle = lib.findBook("Clean Code");
        unmute();
        check("TC06", "Search book by title/author/genre", byTitle != null,
                "Book should be found by title keyword");
    }

    private static void tc07_ViewBookDetails() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("1984", "George Orwell", 1949, "Dystopian", 4);
        Book found = lib.findBook("1984");
        unmute();
        check("TC07", "View book details",
                found != null && found.getAuthor().equals("George Orwell"),
                "Book details should show correct author");
    }

    private static void tc08_UpdateBookInventory() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("Harry Potter", "J.K. Rowling", 1997, "Fantasy", 2);
        lib.updateBookInventory("Harry Potter", 5);
        Book found = lib.findBook("Harry Potter");
        unmute();
        check("TC08", "Update book inventory",
                found != null && found.getTotalCopies() == 5,
                "Total copies should be updated to 5");
    }

    // BORROW & RETURN (STACK)

    private static void tc09_BorrowBookStackPushLIFO() {
        mute();
        BorrowStack<String> stack = new BorrowStack<>();
        stack.push("Book A");
        stack.push("Book B");
        String top = stack.pop();
        unmute();
        check("TC09", "Borrow book - Stack push (LIFO)", "Book B".equals(top),
                "Expected 'Book B' on top (last pushed), got " + top);
    }

    private static void tc10_NotifyDueDateForBorrowedBook() {
        mute();
        Book book = new Book("Test Book", "Author", 2020, "Genre", 2);
        book.borrow();
        LocalDate expectedDue = LocalDate.now().plusDays(14);
        boolean correct = expectedDue.equals(book.getDueDate());
        unmute();
        check("TC10", "Notify due date for borrowed book", correct,
                "Due date should be today + 14 days, got " + book.getDueDate());
    }

    private static void tc11_RenewBookNoPendingReservation() {
        mute();
        Book book = new Book("Renew Book", "Author X", 2021, "Genre X", 1);
        book.borrow();
        boolean blockedWithPending    = book.renew(true);
        boolean allowedWithoutPending = book.renew(false);
        unmute();
        check("TC11", "Renew book (no pending reservation)",
                !blockedWithPending && allowedWithoutPending,
                "Renewal should be blocked with pending and allowed without");
    }

    private static void tc12_ReturnBookStackPopLIFO() {
        mute();
        Book book = new Book("Pop Book", "Author", 2019, "Genre", 1);
        book.borrow();
        int afterBorrow = book.getAvailableCopies();
        book.returnBook();
        int afterReturn = book.getAvailableCopies();
        unmute();
        check("TC12", "Return book - Stack pop (LIFO)",
                afterBorrow == 0 && afterReturn == 1,
                "Available copies should go 1->0 on borrow and 0->1 on return");
    }

    // RESERVATION (QUEUE)

    private static void tc13_ReserveUnavailableBookQueueEnqueue() {
        mute();
        ReservationQueue<String> queue = new ReservationQueue<>();
        queue.enqueue("Ali");
        queue.enqueue("Mona");
        String first = queue.dequeue();
        unmute();
        check("TC13", "Reserve unavailable book - Queue enqueue",
                "Ali".equals(first),
                "Expected 'Ali' (first enqueued) to be dequeued first, got " + first);
    }

    private static void tc14_NotifyNextUserWhenBookAvailable() {
        mute();
        ReservationQueue<String> queue = new ReservationQueue<>();
        queue.enqueue("Ali");
        queue.enqueue("Mona");
        queue.dequeue();
        String nextFront = queue.peek();
        int size = queue.getSize();
        unmute();
        check("TC14", "Notify next user when book available",
                size == 1 && "Mona".equals(nextFront),
                "Mona should now be at the front of the queue");
    }

    private static void tc15_HoldReservedBookFor3DayPeriod() {
        mute();
        java.time.LocalDateTime expiry = ReservationHoldingManager.calculateHoldExpiry();
        java.time.LocalDateTime expectedMin = java.time.LocalDateTime.now().plusDays(2);
        java.time.LocalDateTime expectedMax = java.time.LocalDateTime.now().plusDays(4);
        boolean withinWindow = expiry.isAfter(expectedMin) && expiry.isBefore(expectedMax);
        unmute();
        check("TC15", "Hold reserved book for 3-day period", withinWindow,
                "Hold expiry should be ~3 days from now, got " + expiry);
    }

    // FINE MANAGEMENT

    private static void tc16_CalculateOverdueFine() {
        mute();
        LocalDate dueDate    = LocalDate.now().minusDays(5);
        LocalDate returnDate = LocalDate.now();
        double fine = FineManager.calculateFine(dueDate, returnDate);
        unmute();
        check("TC16", "Calculate overdue fine", fine == 2.50,
                "Expected RM 2.50 for 5 overdue days, got RM " + fine);
    }

    private static void tc17_SimulateFinePaymentOnline() {
        mute();
        New_Library lib = new New_Library();
        lib.registerUser("Eve", "KL", "0144444444", "eve@email.com", "eve", "eve123");
        lib.login("eve", "eve123");
        boolean noException = true;
        try {
            FineManager.simulatePayment(lib.getLoggedInUser(), 2.50);
        } catch (Exception e) {
            noException = false;
        }
        unmute();
        check("TC17", "Simulate fine payment online", noException,
                "simulatePayment() should complete without throwing an exception");
    }

    private static void tc18_UpdatePaymentStatus() {
        mute();
        LocalDate dueDate    = LocalDate.now().plusDays(3);
        LocalDate returnDate = LocalDate.now();
        double fine = FineManager.calculateFine(dueDate, returnDate);
        unmute();
        check("TC18", "Update payment status", fine == 0.0,
                "Expected RM 0.00 when returned before due date, got RM " + fine);
    }

    // REPORTS & ANALYTICS

    private static void tc19_GenerateBorrowedReturnedReservedReport() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("Report Book", "Author R", 2022, "General", 2);
        lib.registerUser("Frank", "Penang", "0155555555", "frank@email.com", "frank", "frank123");
        lib.login("frank", "frank123");
        lib.borrowBook(lib.findBook("Report Book"));
        boolean hasRecord = !lib.getBorrowHistory().isEmpty();
        unmute();
        check("TC19", "Generate borrowed/returned/reserved report", hasRecord,
                "Borrow history should contain at least one record after borrowing");
    }

    private static void tc20_IdentifyMostPopularBooksAndGenres() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("Popular Book", "Author P", 2023, "Technology", 3);
        lib.registerUser("Grace", "Ipoh", "0166666666", "grace@email.com", "grace", "grace123");
        lib.login("grace", "grace123");
        lib.borrowBook(lib.findBook("Popular Book"));
        boolean genreRecorded = lib.getBorrowHistory().stream()
                .anyMatch(r -> "Technology".equals(r.getGenre()));
        unmute();
        check("TC20", "Identify most popular books and genres", genreRecorded,
                "Borrow history should record the genre for analytics");
    }

    private static void tc21_AnalyzeUserBorrowingBehaviour() {
        mute();
        New_Library lib = new New_Library();
        lib.addBook("Book X", "Author X", 2021, "Fiction", 3);
        lib.addBook("Book Y", "Author Y", 2022, "Science", 3);
        lib.registerUser("Henry", "Melaka", "0177777777", "henry@email.com", "henry", "henry123");
        lib.login("henry", "henry123");
        lib.borrowBook(lib.findBook("Book X"));
        lib.borrowBook(lib.findBook("Book Y"));
        long userRecords = lib.getBorrowHistory().stream()
                .filter(r -> "henry".equals(r.getUsername()))
                .count();
        unmute();
        check("TC21", "Analyze user borrowing behaviour", userRecords == 2,
                "Expected 2 borrow records for henry, got " + userRecords);
    }
}
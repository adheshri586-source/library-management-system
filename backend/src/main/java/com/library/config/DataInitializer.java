package com.library.config;

import com.library.entity.*;
import com.library.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final LibrarySettingsRepository settingsRepository;
    private final FeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppProperties appProperties,
                           UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           BookRepository bookRepository,
                           BookCopyRepository bookCopyRepository,
                           LibrarySettingsRepository settingsRepository,
                           FeedbackRepository feedbackRepository,
                           PasswordEncoder passwordEncoder) {
        this.appProperties = appProperties;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.settingsRepository = settingsRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!appProperties.getSeed().isEnabled()) {
            return;
        }

        if (!settingsRepository.existsById(1L)) {
            LibrarySettings settings = new LibrarySettings();
            settings.setId(1L);
            settings.setLoanDurationDays(14);
            settings.setMaxLoansPerMember(5);
            settings.setMaxRenewals(2);
            settings.setDailyFineRate(new BigDecimal("1.50"));
            settings.setReservationHoldDays(3);
            settingsRepository.save(settings);
        }

        seedUser("System Admin", "admin@library.com", appProperties.getSeed().getAdminPassword(), Role.ADMIN, "ADM-001", "555-0100");
        seedUser("Clara Vance", "librarian@library.com", appProperties.getSeed().getLibrarianPassword(), Role.LIBRARIAN, "LIB-001", "555-0101");
        seedStudent("Rohan Sharma", "student@library.com", appProperties.getSeed().getStudentPassword(), "STU-1001", "9876543210",
                "Rajesh Sharma", "UNIV/2026/CS/101", "Male", "Computer Science", "B.Tech", "3rd Year", "Sem 5",
                "Uttar Pradesh", "Lucknow", "123456789012");
        seedUser("Dr. Alex Morgan", "faculty@library.com", appProperties.getSeed().getFacultyPassword(), Role.FACULTY, "FAC-1001", "555-0102");
        seedUser("Alex Morgan", "member@library.com", appProperties.getSeed().getMemberPassword(), Role.STUDENT, "MEM-1001", "555-0102");
        seedUser("Priya Sharma", "priya@library.com", appProperties.getSeed().getMemberPassword(), Role.STUDENT, "MEM-1002", "555-0103");

        Category cs = seedCategory("Computer Science", "Software engineering, algorithms, databases, and systems");
        Category lit = seedCategory("Literature", "Classic and contemporary fiction and literary works");
        Category sci = seedCategory("Science", "Physics, biology, chemistry, and natural sciences");
        Category his = seedCategory("History", "World history, biographies, and historical analysis");
        seedCategory("Business", "Management, economics, finance, and entrepreneurship");

        seedBook("978-0132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", 2008, cs, "CS-A1",
                "A handbook of agile software craftsmanship.", List.of("BC-1001-1", "BC-1001-2"));
        seedBook("978-0134685991", "Effective Java", "Joshua Bloch", "Addison-Wesley", 2018, cs, "CS-A2",
                "Best practices for the Java platform (3rd Edition).", List.of("BC-1002-1"));
        seedBook("978-0201633610", "Design Patterns", "Erich Gamma et al.", "Addison-Wesley", 1994, cs, "CS-A3",
                "Elements of reusable object-oriented software.", List.of("BC-1003-1"));
        seedBook("978-0743273565", "The Great Gatsby", "F. Scott Fitzgerald", "Scribner", 1925, lit, "LIT-B1",
                "A classic American novel set in the Jazz Age.", List.of("BC-1004-1"));
        seedBook("978-0553380163", "A Brief History of Time", "Stephen Hawking", "Bantam", 1988, sci, "SCI-C1",
                "From the Big Bang to black holes.", List.of("BC-1005-1"));
        seedBook("978-0062316097", "Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "Harper", 2015, his, "HIS-D1",
                "A sweeping history of the human species.", List.of("BC-1006-1"));

        if (feedbackRepository.count() == 0) {
            userRepository.findByEmail("member@library.com").ifPresent(member -> {
                Feedback f1 = new Feedback();
                f1.setMember(member);
                f1.setCategory("BOOK");
                f1.setTitle("Request for more Cloud Architecture titles");
                f1.setComments("It would be great to have more recent books on AWS and Cloud Native systems.");
                f1.setRating(5);
                f1.setStatus(FeedbackStatus.REVIEWED);
                f1.setAdminResponse("Thank you for the suggestion! We are ordering 3 new Cloud Architecture titles this month.");
                userRepository.findByEmail("admin@library.com").ifPresent(f1::setRespondedBy);
                feedbackRepository.save(f1);
            });
            userRepository.findByEmail("priya@library.com").ifPresent(member -> {
                Feedback f2 = new Feedback();
                f2.setMember(member);
                f2.setCategory("SERVICE");
                f2.setTitle("Quiet reading room chairs");
                f2.setComments("The second floor reading room chairs are very comfortable. Great work!");
                f2.setRating(5);
                f2.setStatus(FeedbackStatus.PENDING);
                feedbackRepository.save(f2);
            });
        }
    }

    private void seedStudent(String name, String email, String rawPassword, String code, String phone,
                             String fatherName, String enrollment, String gender, String dept, String course,
                             String year, String sem, String state, String district, String aadhaar) {
        User u = userRepository.findByEmail(email).orElseGet(User::new);
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(Role.STUDENT);
        if (u.getMembershipCode() == null) u.setMembershipCode(code);
        u.setPhone(phone);
        u.setFatherName(fatherName);
        u.setEnrollmentNumber(enrollment);
        u.setGender(gender);
        u.setDepartment(dept);
        u.setCourse(course);
        u.setYear(year);
        u.setSemester(sem);
        u.setState(state);
        u.setDistrict(district);
        u.setAadhaarId(aadhaar);
        u.setActive(true);
        userRepository.save(u);
    }

    private void seedUser(String name, String email, String rawPassword, Role role, String code, String phone) {
        User u = userRepository.findByEmail(email).orElseGet(User::new);
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        if (u.getMembershipCode() == null) u.setMembershipCode(code);
        u.setPhone(phone);
        u.setActive(true);
        userRepository.save(u);
    }

    private Category seedCategory(String name, String desc) {
        return categoryRepository.findByNameIgnoreCase(name).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            c.setDescription(desc);
            return categoryRepository.save(c);
        });
    }

    private void seedBook(String isbn, String title, String author, String publisher, int year,
                          Category category, String shelf, String desc, List<String> barcodes) {
        if (bookRepository.existsByIsbn(isbn)) return;
        Book b = new Book();
        b.setIsbn(isbn);
        b.setTitle(title);
        b.setAuthor(author);
        b.setPublisher(publisher);
        b.setPublicationYear(year);
        b.setCategory(category);
        b.setShelfLocation(shelf);
        b.setDescription(desc);
        Book saved = bookRepository.save(b);
        for (String barcode : barcodes) {
            if (!bookCopyRepository.existsByBarcode(barcode)) {
                BookCopy copy = new BookCopy();
                copy.setBook(saved);
                copy.setBarcode(barcode);
                copy.setStatus(CopyStatus.AVAILABLE);
                copy.setConditionNotes("Good condition");
                bookCopyRepository.save(copy);
            }
        }
    }
}

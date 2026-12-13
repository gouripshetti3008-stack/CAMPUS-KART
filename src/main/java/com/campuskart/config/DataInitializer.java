package com.campuskart.config;

import com.campuskart.entity.*;
import com.campuskart.repository.BuyingRequestRepository;
import com.campuskart.repository.ProductRepository;
import com.campuskart.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final ProductRepository productRepository;
    private final BuyingRequestRepository buyingRequestRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        StudentRepository studentRepository,
        ProductRepository productRepository,
        BuyingRequestRepository buyingRequestRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.studentRepository = studentRepository;
        this.productRepository = productRepository;
        this.buyingRequestRepository = buyingRequestRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        String defaultHash = passwordEncoder.encode("password123");

        Student ananya = createStudent(
            "Ananya Patel", "ananya.patel@campus.edu.in", "CK2024089",
            "National Institute of Technology", "+91 98765 43210",
            "B.Tech Computer Science • 3rd Year", "Kaveri Hostel • North Campus", defaultHash
        );
        Student aarav = createStudent(
            "Aarav Mehta", "aarav.mehta@campus.edu.in", "CK2024012",
            "National Institute of Technology", "+91 98201 11223",
            "2nd Year • Mechanical", "North Quad • Lecture Hall Complex", defaultHash
        );
        Student rohan = createStudent(
            "Rohan Kulkarni", "rohan.kulkarni@campus.edu.in", "CK2023045",
            "National Institute of Technology", "+91 98201 33445",
            "3rd Year • CSE", "CS Block • Computer Science", defaultHash
        );
        Student maya = createStudent(
            "Maya Rao", "maya.rao@campus.edu.in", "CK2022078",
            "National Institute of Technology", "+91 99001 44556",
            "Final Year • ECE", "Engineering Hall • ECE Dept", defaultHash
        );
        Student kabir = createStudent(
            "Kabir Malhotra", "kabir.malhotra@campus.edu.in", "CK2022091",
            "National Institute of Technology", "+91 98100 99887",
            "Final Year • Data Science", "West Hostel • Block C", defaultHash
        );
        Student buyerSiddharth = createStudent(
            "Siddharth Menon", "siddharth.menon@campus.edu.in", "CK2025114",
            "National Institute of Technology", "+91 98450 22334",
            "2nd Year • CSE", "South Hostel • Block A", defaultHash
        );

        studentRepository.saveAll(List.of(ananya, aarav, rohan, maya, kabir, buyerSiddharth));

        Product p1 = createProduct(
            "Engineering Mathematics Book", "Books",
            "Clean copy covering engineering calculus, matrices, differential equations, and Laplace transforms. Minimal pencil notes only.",
            150, 450, "Like New", "assets/images/books-math.svg",
            aarav, AvailabilityStatus.AVAILABLE, true, true
        );
        Product p2 = createProduct(
            "Java Programming Book", "Books",
            "Comprehensive Java reference covering OOP, collections, exception handling, and multithreading. Ideal for semester exams and coding prep.",
            220, 650, "Like New", "assets/images/books-java.svg",
            rohan, AvailabilityStatus.AVAILABLE, true, true
        );
        Product p3 = createProduct(
            "Scientific Calculator", "Calculators",
            "Exam-approved scientific calculator with crisp display, fresh battery, and protective slide cover included.",
            450, 1150, "Mint", "assets/images/calculator-graphing.jpg",
            aarav, AvailabilityStatus.AVAILABLE, true, false
        );
        Product p4 = createProduct(
            "College Backpack", "Others",
            "Water-resistant navy college backpack with padded 15.6-inch laptop compartment, bottle sleeve, and sturdy zippers.",
            500, 1499, "Like New", "assets/images/others-backpack.jpg",
            rohan, AvailabilityStatus.AVAILABLE, true, false
        );
        Product p5 = createProduct(
            "Headphones", "Electronics",
            "Comfortable over-ear wireless headphones with clean ear cushions and USB charging cable. Great for library and hostel study sessions.",
            350, 1299, "Like New", "assets/images/electronics-headphones.jpg",
            maya, AvailabilityStatus.AVAILABLE, true, true
        );
        Product p6 = createProduct(
            "Engineering Drawing Kit", "Stationery",
            "Complete drafting kit including precision compass, set squares, scale ruler, and protractor in a protective pouch.",
            180, 450, "Good", "assets/images/drawing-kit.svg",
            maya, AvailabilityStatus.AVAILABLE, false, true
        );
        Product p7 = createProduct(
            "Notebook Set", "Stationery",
            "Unused bundle of grid-ruled spiral notebooks along with mechanical pencil, highlighter, and sticky index tabs.",
            100, 240, "Mint", "assets/images/stationery-kit.svg",
            kabir, AvailabilityStatus.AVAILABLE, false, false
        );
        Product p8 = createProduct(
            "Used Laptop", "Electronics",
            "Well-maintained student laptop with 8GB RAM, 512GB SSD, crisp 15.6-inch display, solid battery backup, and original charger.",
            18000, 45000, "Good", "assets/images/electronics-laptop.svg",
            kabir, AvailabilityStatus.AVAILABLE, true, true
        );
        Product p9 = createProduct(
            "Data Structures & Algorithms Notes", "Books",
            "Hardcover DSA reference and spiral-bound semester lab manual with clean diagrams and solved complexity problems.",
            120, 320, "Like New", "assets/images/books-algorithms.jpg",
            ananya, AvailabilityStatus.AVAILABLE, false, false
        );
        Product p10 = createProduct(
            "Articulated LED Study Desk Lamp", "Others",
            "Eye-care dimmable LED desk lamp with 3 color modes and adjustable arm. Already handed over at library meetup.",
            320, 899, "Mint", "assets/images/others-lamp.jpg",
            ananya, AvailabilityStatus.SOLD, false, false
        );

        productRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10));

        BuyingRequest r1 = new BuyingRequest();
        r1.setProduct(p9);
        r1.setBuyer(buyerSiddharth);
        r1.setSeller(ananya);
        r1.setRequestStatus(RequestStatus.PENDING);
        r1.setMeetupSpot("Central Library Steps");
        r1.setMessage("Hi! Is this still available? I can meet near Central Library at 5 PM today.");

        BuyingRequest r2 = new BuyingRequest();
        r2.setProduct(p10);
        r2.setBuyer(buyerSiddharth);
        r2.setSeller(ananya);
        r2.setRequestStatus(RequestStatus.ACCEPTED);
        r2.setMeetupSpot("Kaveri Hostel Lobby");
        r2.setMessage("Would like to pick this up from Kaveri Hostel lobby after evening class.");

        BuyingRequest r3 = new BuyingRequest();
        r3.setProduct(p1);
        r3.setBuyer(ananya);
        r3.setSeller(aarav);
        r3.setRequestStatus(RequestStatus.PENDING);
        r3.setMeetupSpot("North Quad Cafeteria");
        r3.setMessage("Hello Aarav, interested in buying this for my junior. Available tomorrow morning?");

        BuyingRequest r4 = new BuyingRequest();
        r4.setProduct(p5);
        r4.setBuyer(ananya);
        r4.setSeller(maya);
        r4.setRequestStatus(RequestStatus.ACCEPTED);
        r4.setMeetupSpot("Student Union Atrium");
        r4.setMessage("Can I test the audio quality at Student Union before buying?");

        buyingRequestRepository.saveAll(List.of(r1, r2, r3, r4));
    }

    private Student createStudent(
        String fullName,
        String email,
        String studentId,
        String collegeName,
        String phone,
        String dept,
        String area,
        String passwordHash
    ) {
        Student s = new Student();
        s.setFullName(fullName);
        s.setEmail(email);
        s.setStudentId(studentId);
        s.setCollegeName(collegeName);
        s.setPhoneNumber(phone);
        s.setDepartment(dept);
        s.setCampusArea(area);
        s.setAvatarUrl("images/avatar-student.svg");
        s.setPassword(passwordHash);
        return s;
    }

    private Product createProduct(
        String title,
        String category,
        String description,
        int price,
        int retailPrice,
        String condition,
        String imageUrl,
        Student seller,
        AvailabilityStatus status,
        boolean featured,
        boolean recommended
    ) {
        Product p = new Product();
        p.setTitle(title);
        p.setCategory(category);
        p.setDescription(description);
        p.setPrice(BigDecimal.valueOf(price));
        p.setRetailPrice(BigDecimal.valueOf(retailPrice));
        p.setCondition(condition);
        p.setImageUrl(imageUrl);
        p.setSeller(seller);
        p.setAvailabilityStatus(status);
        p.setFeatured(featured);
        p.setRecommended(recommended);
        return p;
    }
}

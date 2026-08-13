package com.campussync.config;

import com.campussync.entity.*;
import com.campussync.enums.*;
import com.campussync.repository.*;
import com.campussync.util.QrCodeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository deptRepo;
    private final UserRepository userRepo;
    private final EventCategoryRepository categoryRepo;
    private final EventRepository eventRepo;
    private final RegistrationRepository regRepo;
    private final AttendanceRepository attendanceRepo;
    private final FeedbackFormRepository feedbackFormRepo;
    private final FeedbackQuestionRepository feedbackQuestionRepo;
    private final NotificationRepository notifRepo;
    private final PasswordEncoder encoder;
    private final QrCodeUtil qrCodeUtil;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.count() > 0) {
            log.info("Data already seeded. Skipping.");
            return;
        }
        log.info("Seeding CampusSync demo data...");
        seedDepartments();
        seedCategories();
        seedUsers();
        seedEvents();
        seedRegistrationsAndAttendance();
        seedFeedback();
        seedNotifications();
        log.info("CampusSync seeding complete.");
    }

    // ─── Departments ────────────────────────────────────────────────────────────
    private void seedDepartments() {
        List<Department> depts = List.of(
            Department.builder().name("Computer Science & Engineering").code("CSE")
                .description("Undergraduate and postgraduate programs in computer science, AI, ML, and software engineering.")
                .headName("Dr. Rajesh Kumar").build(),
            Department.builder().name("Electronics & Communication Engineering").code("ECE")
                .description("Programs in VLSI, embedded systems, signal processing, and communication networks.")
                .headName("Dr. Priya Nair").build(),
            Department.builder().name("Mechanical Engineering").code("MECH")
                .description("Core mechanical engineering with focus on manufacturing, thermodynamics, and robotics.")
                .headName("Dr. Vikram Singh").build(),
            Department.builder().name("Civil Engineering").code("CIVIL")
                .description("Structural engineering, construction management, environmental engineering.")
                .headName("Dr. Sunita Reddy").build(),
            Department.builder().name("Information Technology").code("IT")
                .description("Software development, database management, networking and cybersecurity.")
                .headName("Dr. Amit Sharma").build(),
            Department.builder().name("Management Studies").code("MBA")
                .description("MBA program covering marketing, finance, HR, and entrepreneurship.")
                .headName("Prof. Kavita Mehta").build()
        );
        deptRepo.saveAll(depts);
        log.info("Seeded {} departments", depts.size());
    }

    // ─── Categories ─────────────────────────────────────────────────────────────
    private void seedCategories() {
        List<EventCategory> cats = List.of(
            EventCategory.builder().name("Technical").description("Hackathons, coding contests, tech talks").iconName("code").colorHex("#6366f1").build(),
            EventCategory.builder().name("Cultural").description("Fests, performances, art exhibitions").iconName("music").colorHex("#ec4899").build(),
            EventCategory.builder().name("Sports").description("Tournaments, athletic events").iconName("trophy").colorHex("#f59e0b").build(),
            EventCategory.builder().name("Academic").description("Seminars, workshops, guest lectures").iconName("book").colorHex("#10b981").build(),
            EventCategory.builder().name("Career").description("Placement drives, resume sessions, mock interviews").iconName("briefcase").colorHex("#3b82f6").build(),
            EventCategory.builder().name("Social").description("Blood donation, community service, awareness").iconName("heart").colorHex("#ef4444").build(),
            EventCategory.builder().name("Workshop").description("Hands-on workshops and training sessions").iconName("wrench").colorHex("#8b5cf6").build()
        );
        categoryRepo.saveAll(cats);
        log.info("Seeded {} categories", cats.size());
    }

    // ─── Users ──────────────────────────────────────────────────────────────────
    private void seedUsers() {
        Department cse = deptRepo.findByCode("CSE").orElseThrow();
        Department ece = deptRepo.findByCode("ECE").orElseThrow();
        Department mech = deptRepo.findByCode("MECH").orElseThrow();
        Department it = deptRepo.findByCode("IT").orElseThrow();
        Department mba = deptRepo.findByCode("MBA").orElseThrow();

        // Super Admin
        userRepo.save(User.builder().name("Suresh Iyer").email("admin@campussync.in")
            .password(encoder.encode("Admin@123")).role(Role.SUPER_ADMIN).build());

        // Faculty
        userRepo.save(User.builder().name("Dr. Ananya Krishnan").email("ananya@campussync.in")
            .password(encoder.encode("Faculty@123")).role(Role.FACULTY).department(cse).build());
        userRepo.save(User.builder().name("Prof. Deepak Joshi").email("deepak@campussync.in")
            .password(encoder.encode("Faculty@123")).role(Role.FACULTY).department(ece).build());

        // Department Admins
        userRepo.save(User.builder().name("Manish Tiwari").email("cse.admin@campussync.in")
            .password(encoder.encode("Dept@123")).role(Role.DEPARTMENT_ADMIN).department(cse).build());
        userRepo.save(User.builder().name("Pooja Bhat").email("ece.admin@campussync.in")
            .password(encoder.encode("Dept@123")).role(Role.DEPARTMENT_ADMIN).department(ece).build());
        userRepo.save(User.builder().name("Rajan Pillai").email("it.admin@campussync.in")
            .password(encoder.encode("Dept@123")).role(Role.DEPARTMENT_ADMIN).department(it).build());

        // Students - CSE
        String[][] cseStudents = {
            {"Arjun Sharma", "arjun@student.campussync.in", "CS2021001", "2", "B.Tech CSE"},
            {"Priya Patel", "priya@student.campussync.in", "CS2021002", "2", "B.Tech CSE"},
            {"Rahul Gupta", "rahul@student.campussync.in", "CS2021003", "3", "B.Tech CSE"},
            {"Sneha Nair", "sneha@student.campussync.in", "CS2022001", "1", "B.Tech CSE"},
            {"Vikash Kumar", "vikash@student.campussync.in", "CS2020001", "4", "B.Tech CSE"},
            {"Divya Menon", "divya@student.campussync.in", "CS2021004", "2", "B.Tech CSE"},
            {"Aditya Rao", "aditya@student.campussync.in", "CS2022002", "1", "B.Tech CSE"},
            {"Meera Iyer", "meera@student.campussync.in", "CS2020002", "4", "B.Tech CSE"}
        };
        for (String[] s : cseStudents) {
            userRepo.save(User.builder().name(s[0]).email(s[1])
                .password(encoder.encode("Student@123")).role(Role.STUDENT)
                .department(cse).rollNumber(s[2]).yearOfStudy(Integer.parseInt(s[3]))
                .branch(s[4]).course("B.Tech").reliabilityScore(85.0 + Math.random() * 15).build());
        }

        // Students - ECE
        String[][] eceStudents = {
            {"Karthik Subramanian", "karthik@student.campussync.in", "EC2021001", "2", "B.Tech ECE"},
            {"Lakshmi Devi", "lakshmi@student.campussync.in", "EC2021002", "2", "B.Tech ECE"},
            {"Suraj Mishra", "suraj@student.campussync.in", "EC2022001", "1", "B.Tech ECE"},
            {"Aarti Singh", "aarti@student.campussync.in", "EC2020001", "4", "B.Tech ECE"}
        };
        for (String[] s : eceStudents) {
            userRepo.save(User.builder().name(s[0]).email(s[1])
                .password(encoder.encode("Student@123")).role(Role.STUDENT)
                .department(ece).rollNumber(s[2]).yearOfStudy(Integer.parseInt(s[3]))
                .branch(s[4]).course("B.Tech").reliabilityScore(75.0 + Math.random() * 20).build());
        }

        // Students - MECH
        userRepo.save(User.builder().name("Rohit Deshmukh").email("rohit@student.campussync.in")
            .password(encoder.encode("Student@123")).role(Role.STUDENT)
            .department(mech).rollNumber("ME2021001").yearOfStudy(2)
            .branch("B.Tech MECH").course("B.Tech").reliabilityScore(90.0).build());

        // MBA Student
        userRepo.save(User.builder().name("Nisha Agarwal").email("nisha@student.campussync.in")
            .password(encoder.encode("Student@123")).role(Role.STUDENT)
            .department(mba).rollNumber("MBA2022001").yearOfStudy(1)
            .branch("MBA").course("MBA").reliabilityScore(95.0).build());

        log.info("Seeded users");
    }

    // ─── Events ─────────────────────────────────────────────────────────────────
    private void seedEvents() {
        Department cse = deptRepo.findByCode("CSE").orElseThrow();
        Department ece = deptRepo.findByCode("ECE").orElseThrow();
        Department mech = deptRepo.findByCode("MECH").orElseThrow();
        Department it = deptRepo.findByCode("IT").orElseThrow();
        Department mba = deptRepo.findByCode("MBA").orElseThrow();

        User admin = userRepo.findByEmail("admin@campussync.in").orElseThrow();
        User ananya = userRepo.findByEmail("ananya@campussync.in").orElseThrow();
        User deepak = userRepo.findByEmail("deepak@campussync.in").orElseThrow();
        User cseAdmin = userRepo.findByEmail("cse.admin@campussync.in").orElseThrow();
        User itAdmin = userRepo.findByEmail("it.admin@campussync.in").orElseThrow();

        EventCategory tech = categoryRepo.findByName("Technical").orElseThrow();
        EventCategory cultural = categoryRepo.findByName("Cultural").orElseThrow();
        EventCategory sports = categoryRepo.findByName("Sports").orElseThrow();
        EventCategory academic = categoryRepo.findByName("Academic").orElseThrow();
        EventCategory career = categoryRepo.findByName("Career").orElseThrow();
        EventCategory social = categoryRepo.findByName("Social").orElseThrow();
        EventCategory workshop = categoryRepo.findByName("Workshop").orElseThrow();

        LocalDateTime now = LocalDateTime.now();

        // 1. Upcoming featured flagship hackathon
        eventRepo.save(Event.builder()
            .title("HackIndia 2025 — National Level Hackathon")
            .description("HackIndia 2025 is the flagship 36-hour national hackathon hosted by Ramdeobaba University. Teams of 2–4 will build solutions for real-world problems in healthcare, agriculture, education, and smart cities. Cash prizes worth ₹2 lakhs, internship opportunities, and incubation support for top teams.")
            .shortDescription("36-hour national hackathon with ₹2L prize pool. Build. Innovate. Win.")
            .department(cse).category(tech).organizer(ananya)
            .venue("Main Auditorium, Block A, RBU Campus").isFeatured(true)
            .startTime(now.plusDays(12)).endTime(now.plusDays(13))
            .registrationDeadline(now.plusDays(9))
            .maxCapacity(200).expectedAttendance(180)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("hackathon,coding,innovation,prizes").foodRequired(true).seatingCapacity(200)
            .budgetAllocated(350000.0)
            .imageUrl("https://images.unsplash.com/photo-1504384308090-c894fdcc538d?w=800")
            .build());

        // 2. Tech talk — upcoming
        eventRepo.save(Event.builder()
            .title("AI & Machine Learning in Production — Expert Talk")
            .description("Join us for an insightful session with Dr. Prashant Venkataraman, Principal Scientist at TCS Research, as he walks through real-world deployment of AI systems. Topics include MLOps pipelines, model monitoring, fairness, and the future of GenAI in enterprise.")
            .shortDescription("Expert talk on deploying ML models in production by TCS Research scientist.")
            .department(cse).category(academic).organizer(ananya)
            .venue("Seminar Hall 1, CSE Block").isFeatured(true)
            .startTime(now.plusDays(5)).endTime(now.plusDays(5).plusHours(3))
            .registrationDeadline(now.plusDays(4))
            .maxCapacity(120).expectedAttendance(100)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("AI,ML,expert-talk,TCS").foodRequired(false)
            .imageUrl("https://images.unsplash.com/photo-1677442135703-1787eea5ce01?w=800")
            .build());

        // 3. Cultural fest — featured
        eventRepo.save(Event.builder()
            .title("Tarang 2025 — Annual Cultural Festival")
            .description("Tarang is RBU's most celebrated annual cultural extravaganza! Three days of music, dance, drama, fashion, fine arts, and literary events. Open to all students. National-level performers, celebrity DJ night, and competitions with prizes worth ₹75,000.")
            .shortDescription("3-day cultural fest with music, dance, drama, and celebrity performances.")
            .department(null).category(cultural).organizer(admin)
            .venue("Open Air Amphitheatre & Central Lawns, RBU").isFeatured(true)
            .startTime(now.plusDays(20)).endTime(now.plusDays(22))
            .registrationDeadline(now.plusDays(15))
            .maxCapacity(500).expectedAttendance(480)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("cultural,fest,dance,music,tarang").foodRequired(true).seatingCapacity(500)
            .budgetAllocated(500000.0)
            .imageUrl("https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800")
            .build());

        // 4. Placement workshop — dept specific
        eventRepo.save(Event.builder()
            .title("TCS NQT Preparation — Intensive Boot Camp")
            .description("Comprehensive 2-day boot camp for final-year students appearing in TCS NQT. Covers quantitative aptitude, logical reasoning, verbal ability, coding section, and mock tests with performance analysis. Conducted by our Training & Placement Cell.")
            .shortDescription("2-day intensive boot camp for TCS NQT — aptitude, coding, mock tests.")
            .department(cse).category(career).organizer(cseAdmin)
            .venue("Computer Lab 3 & 4, CSE Block")
            .startTime(now.plusDays(8)).endTime(now.plusDays(9))
            .registrationDeadline(now.plusDays(6))
            .maxCapacity(60).expectedAttendance(55)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.DEPARTMENT_SPECIFIC)
            .tags("placement,TCS,NQT,aptitude").foodRequired(false)
            .imageUrl("https://images.unsplash.com/photo-1486312338219-ce68d2c6f44d?w=800")
            .build());

        // 5. Workshop — upcoming
        eventRepo.save(Event.builder()
            .title("Full-Stack Web Development with React & Spring Boot")
            .description("Hands-on workshop spanning 3 days. Day 1: React fundamentals, hooks, and routing. Day 2: Spring Boot REST APIs, JPA, and security. Day 3: Integration, deployment on AWS Free Tier, and project showcase. Bring your laptop — this is fully practical.")
            .shortDescription("3-day practical workshop — React frontend + Spring Boot backend + AWS deployment.")
            .department(it).category(workshop).organizer(itAdmin)
            .venue("IT Innovation Lab, IT Block")
            .startTime(now.plusDays(15)).endTime(now.plusDays(17))
            .registrationDeadline(now.plusDays(12))
            .maxCapacity(40).expectedAttendance(38)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.DEPARTMENT_SPECIFIC)
            .tags("react,springboot,fullstack,workshop").foodRequired(false)
            .imageUrl("https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=800")
            .build());

        // 6. Sports — ongoing/upcoming
        eventRepo.save(Event.builder()
            .title("Inter-Department Cricket Tournament 2025")
            .description("The annual inter-department cricket tournament is back! Format: T20 knockout rounds. All departments eligible to field one team of 15 players. Finals to be held on the main ground. Trophy, medals, and department championship points at stake.")
            .shortDescription("T20 inter-department cricket — knockout format, 6 departments competing.")
            .department(null).category(sports).organizer(admin)
            .venue("Main Cricket Ground, RBU Sports Complex")
            .startTime(now.plusDays(3)).endTime(now.plusDays(10))
            .registrationDeadline(now.plusDays(1))
            .maxCapacity(150).expectedAttendance(140)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("cricket,sports,tournament,inter-department")
            .imageUrl("https://images.unsplash.com/photo-1540747913346-19212a4b423d?w=800")
            .build());

        // 7. Blood donation
        eventRepo.save(Event.builder()
            .title("Blood Donation Camp — Save a Life Today")
            .description("RBU NSS Unit in association with Nagpur Blood Bank organises this annual blood donation camp. All healthy students and staff above 18 are encouraged to donate. Free health check-up, refreshments, and certificate of appreciation for all donors.")
            .shortDescription("Annual blood donation camp — free health check-up & certificate for all donors.")
            .department(null).category(social).organizer(admin)
            .venue("College Gymnasium, Ground Floor").isFeatured(false)
            .startTime(now.plusDays(2)).endTime(now.plusDays(2).plusHours(6))
            .registrationDeadline(now.plusDays(1))
            .maxCapacity(300).expectedAttendance(200)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("blood-donation,NSS,social,health")
            .imageUrl("https://images.unsplash.com/photo-1615461066841-6116e61058f4?w=800")
            .build());

        // 8. ECE Workshop
        eventRepo.save(Event.builder()
            .title("IoT & Embedded Systems Workshop — Raspberry Pi & Arduino")
            .description("Learn to build IoT projects from scratch. Day 1: Arduino basics, sensor interfacing, LED matrix. Day 2: Raspberry Pi, Python GPIO, building a smart home prototype. Kits provided. Limited seats — register early.")
            .shortDescription("Build real IoT projects with Arduino and Raspberry Pi. Kits provided.")
            .department(ece).category(workshop).organizer(deepak)
            .venue("Electronics Lab 2, ECE Block")
            .startTime(now.plusDays(18)).endTime(now.plusDays(19))
            .registrationDeadline(now.plusDays(15))
            .maxCapacity(30).expectedAttendance(28)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.DEPARTMENT_SPECIFIC)
            .tags("IoT,Arduino,Raspberry Pi,embedded").foodRequired(false)
            .imageUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?w=800")
            .build());

        // 9. Completed event (past) — for analytics
        eventRepo.save(Event.builder()
            .title("CodeSprint — 24-Hour Competitive Programming Contest")
            .description("Annual competitive programming event with 200+ participants solving algorithmic problems across beginner, intermediate, and advanced tracks. Hosted on HackerRank platform.")
            .shortDescription("Past event — 24-hour competitive programming with 200+ participants.")
            .department(cse).category(tech).organizer(ananya)
            .venue("Computer Lab 1 & 2, CSE Block")
            .startTime(now.minusDays(15)).endTime(now.minusDays(14))
            .registrationDeadline(now.minusDays(17))
            .maxCapacity(100).expectedAttendance(90)
            .status(EventStatus.COMPLETED).visibility(EventVisibility.PUBLIC)
            .tags("competitive-programming,algorithms,completed")
            .imageUrl("https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=800")
            .build());

        // 10. Guest lecture — MBA
        eventRepo.save(Event.builder()
            .title("Entrepreneurship & Startup Ecosystem in India — Panel Discussion")
            .description("A high-impact panel discussion featuring founders from three successful Indian startups. Topics: Finding product-market fit, raising seed funding in India, building remote teams, pivoting, and lessons from failure. Q&A session included.")
            .shortDescription("Startup founders panel — funding, product-market fit, and lessons from failure.")
            .department(mba).category(academic).organizer(admin)
            .venue("Seminar Hall 2, MBA Block")
            .startTime(now.plusDays(7)).endTime(now.plusDays(7).plusHours(3))
            .registrationDeadline(now.plusDays(5))
            .maxCapacity(80).expectedAttendance(70)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("startup,entrepreneurship,MBA,panel")
            .imageUrl("https://images.unsplash.com/photo-1559136555-9303baea8ebd?w=800")
            .build());

        // 11. Cybersecurity workshop
        eventRepo.save(Event.builder()
            .title("Ethical Hacking & Cybersecurity Bootcamp")
            .description("Learn penetration testing, vulnerability assessment, web app security, network scanning with Nmap, Metasploit basics, and CTF challenge walkthrough. Taught by a certified ethical hacker with 8 years of industry experience.")
            .shortDescription("Ethical hacking, pen testing, CTF — learn cybersecurity from an industry expert.")
            .department(cse).category(workshop).organizer(cseAdmin)
            .venue("Cybersecurity Lab, CSE Block")
            .startTime(now.plusDays(25)).endTime(now.plusDays(26))
            .registrationDeadline(now.plusDays(22))
            .maxCapacity(35).expectedAttendance(32)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.PUBLIC)
            .tags("cybersecurity,ethical-hacking,CTF,security").isFeatured(true)
            .imageUrl("https://images.unsplash.com/photo-1550751827-4bd374c3f58b?w=800")
            .build());

        // 12. Mechanical design challenge
        eventRepo.save(Event.builder()
            .title("AutoCAD & SolidWorks Design Challenge")
            .description("Mechanical engineering students compete to design the most efficient and innovative component using AutoCAD and SolidWorks. Judged on creativity, precision, and engineering feasibility. Software licenses available in the lab.")
            .shortDescription("CAD design competition — AutoCAD & SolidWorks for MECH students.")
            .department(mech).category(tech).organizer(admin)
            .venue("CAD Lab, Mechanical Block")
            .startTime(now.plusDays(11)).endTime(now.plusDays(11).plusHours(5))
            .registrationDeadline(now.plusDays(9))
            .maxCapacity(50).expectedAttendance(45)
            .status(EventStatus.PUBLISHED).visibility(EventVisibility.DEPARTMENT_SPECIFIC)
            .tags("CAD,AutoCAD,SolidWorks,mechanical,design")
            .imageUrl("https://images.unsplash.com/photo-1581291518633-83b4ebd1d83e?w=800")
            .build());

        log.info("Seeded 12 events");
    }

    // ─── Registrations & Attendance ─────────────────────────────────────────────
    private void seedRegistrationsAndAttendance() {
        // Register several students for the completed CodeSprint event
        Event codesprint = eventRepo.findAll().stream()
            .filter(e -> e.getTitle().contains("CodeSprint")).findFirst().orElse(null);
        Event hackIndia = eventRepo.findAll().stream()
            .filter(e -> e.getTitle().contains("HackIndia")).findFirst().orElse(null);
        Event bloodDonation = eventRepo.findAll().stream()
            .filter(e -> e.getTitle().contains("Blood Donation")).findFirst().orElse(null);

        List<User> students = userRepo.findByRole(Role.STUDENT);

        if (codesprint != null) {
            int count = 0;
            for (User s : students) {
                if (count >= 8) break;
                String token = qrCodeUtil.generateToken();
                Registration r = regRepo.save(Registration.builder()
                    .user(s).event(codesprint).status(RegistrationStatus.CONFIRMED)
                    .qrToken(token).build());

                // 6 out of 8 attended
                if (count < 6) {
                    attendanceRepo.save(AttendanceRecord.builder()
                        .user(s).event(codesprint).status(AttendanceStatus.CHECKED_OUT)
                        .checkInTime(codesprint.getStartTime().plusMinutes(10))
                        .checkOutTime(codesprint.getEndTime().minusMinutes(30))
                        .qrTokenUsed(token).build());
                    // Update reliability positively
                    s.setReliabilityScore(Math.min(100, s.getReliabilityScore() + 2));
                } else {
                    // Absent — reduce reliability
                    s.setReliabilityScore(Math.max(0, s.getReliabilityScore() - 5));
                }
                userRepo.save(s);
                count++;
            }
        }

        if (hackIndia != null) {
            int count = 0;
            for (User s : students) {
                if (count >= 10) break;
                String token = qrCodeUtil.generateToken();
                regRepo.save(Registration.builder()
                    .user(s).event(hackIndia).status(RegistrationStatus.CONFIRMED)
                    .qrToken(token)
                    .qrImageBase64(qrCodeUtil.generateQrBase64("CAMPUSSYNC|EVENT:" + hackIndia.getId() + "|USER:" + s.getId() + "|TOKEN:" + token))
                    .build());
                count++;
            }
        }

        if (bloodDonation != null) {
            for (int i = 0; i < Math.min(5, students.size()); i++) {
                User s = students.get(i);
                String token = qrCodeUtil.generateToken();
                regRepo.save(Registration.builder()
                    .user(s).event(bloodDonation).status(RegistrationStatus.CONFIRMED)
                    .qrToken(token).build());
            }
        }

        log.info("Seeded registrations and attendance");
    }

    // ─── Feedback ───────────────────────────────────────────────────────────────
    private void seedFeedback() {
        Event codesprint = eventRepo.findAll().stream()
            .filter(e -> e.getTitle().contains("CodeSprint")).findFirst().orElse(null);

        if (codesprint == null) return;

        FeedbackForm form = feedbackFormRepo.save(FeedbackForm.builder()
            .event(codesprint)
            .title("CodeSprint Post-Event Feedback")
            .description("Share your experience to help us make the next event even better.")
            .isActive(true).build());

        feedbackQuestionRepo.saveAll(List.of(
            FeedbackQuestion.builder().form(form).sortOrder(1)
                .questionText("How would you rate the overall event experience?")
                .questionType("RATING").isRequired(true).build(),
            FeedbackQuestion.builder().form(form).sortOrder(2)
                .questionText("How well were the problem statements explained?")
                .questionType("RATING").isRequired(true).build(),
            FeedbackQuestion.builder().form(form).sortOrder(3)
                .questionText("Was the venue and infrastructure adequate for the event?")
                .questionType("RATING").isRequired(true).build(),
            FeedbackQuestion.builder().form(form).sortOrder(4)
                .questionText("What did you enjoy the most about CodeSprint?")
                .questionType("TEXT").isRequired(false).build(),
            FeedbackQuestion.builder().form(form).sortOrder(5)
                .questionText("Would you recommend this event to your peers?")
                .questionType("YES_NO").isRequired(true).options("Yes,No").build()
        ));

        log.info("Seeded feedback form for CodeSprint");
    }

    // ─── Notifications ──────────────────────────────────────────────────────────
    private void seedNotifications() {
        List<User> students = userRepo.findByRole(Role.STUDENT);

        Event hackIndia = eventRepo.findAll().stream()
            .filter(e -> e.getTitle().contains("HackIndia")).findFirst().orElse(null);
        Event tarang = eventRepo.findAll().stream()
            .filter(e -> e.getTitle().contains("Tarang")).findFirst().orElse(null);

        if (hackIndia != null) {
            students.stream().limit(10).forEach(s -> {
                if (regRepo.existsByUserIdAndEventId(s.getId(), hackIndia.getId())) {
                    notifRepo.save(Notification.builder()
                        .user(s).type(NotificationType.REGISTRATION_CONFIRMED)
                        .title("Registration Confirmed: HackIndia 2025")
                        .message("You are registered for HackIndia 2025 on " + hackIndia.getStartTime().toLocalDate() + " at Main Auditorium. Keep your QR code ready for check-in.")
                        .isRead(false).relatedEventId(hackIndia.getId()).build());
                }
            });
        }

        if (tarang != null) {
            students.stream().limit(8).forEach(s ->
                notifRepo.save(Notification.builder()
                    .user(s).type(NotificationType.EVENT_CREATED)
                    .title("🎉 Tarang 2025 is Here!")
                    .message("RBU's biggest cultural festival is just around the corner! Register now before seats fill up. 3 days of music, dance, drama, and prizes worth ₹75,000.")
                    .isRead(false).relatedEventId(tarang.getId()).build())
            );
        }

        // System notification to all students
        students.forEach(s ->
            notifRepo.save(Notification.builder()
                .user(s).type(NotificationType.SYSTEM)
                .title("Welcome to CampusSync!")
                .message("Discover and register for exciting events at RBU. Check out upcoming events, manage your registrations, and track your attendance — all in one place.")
                .isRead(true).build())
        );

        log.info("Seeded notifications for {} students", students.size());
    }
}

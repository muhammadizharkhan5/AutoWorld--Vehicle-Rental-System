package com.vehiclerental.services;

import com.vehiclerental.config.DatabaseConnectionManager;
import com.vehiclerental.dao.*;
import com.vehiclerental.exceptions.AutoWorldException;
import com.vehiclerental.models.*;
import com.vehiclerental.utils.PasswordUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DemoDataSeeder {

    private final UserDAO userDAO = new UserDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final RentalDAO rentalDAO = new RentalDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final MaintenanceDAO maintenanceDAO = new MaintenanceDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    public void seedIfEmpty() {
        User admin = ensureDefaultUsers();
        if (vehicleDAO.countAll() > 0) {
            return;
        }

        List<Customer> customers = seedCustomers();
        List<Vehicle> vehicles = seed100Vehicles();
        seedDemoTransactions(admin, customers, vehicles);
    }

    private User ensureDefaultUsers() {
        User admin = userDAO.findByUsername("admin").orElseGet(() -> {
            User u = new User();
            u.setUsername("admin");
            u.setPasswordHash(PasswordUtils.hashPassword("admin123"));
            u.setFullName("Muhammad Izhar Khan (Showroom Director)");
            u.setRole("ADMIN");
            u.setActive(true);
            return userDAO.save(u);
        });

        userDAO.findByUsername("staff").orElseGet(() -> {
            User s = new User();
            s.setUsername("staff");
            s.setPasswordHash(PasswordUtils.hashPassword("staff123"));
            s.setFullName("Bilal Ahmed (Sales & Fleet Officer)");
            s.setRole("STAFF");
            s.setActive(true);
            return userDAO.save(s);
        });

        return admin;
    }

    private List<Customer> seedCustomers() {
        String[][] rawCustomers = {
            {"Ahmed Raza Siddiqui", "0300-8214590", "ahmed.siddiqui@example.pk", "Clifton Block 4, Karachi"},
            {"Usman Tariq Mahmood", "0321-4498123", "usman.tariq@example.pk", "DHA Phase 6, Lahore"},
            {"Dr. Ayesha Kamran", "0333-5129087", "ayesha.kamran@example.pk", "F-7/2 Street 14, Islamabad"},
            {"Hamza Yousafzai", "0312-9087612", "hamza.yousafzai@example.pk", "University Town, Peshawar"},
            {"Zainab Fatima Malik", "0345-7712340", "zainab.malik@example.pk", "PECHS Block 2, Karachi"},
            {"Kamran Akmal Logistics", "0301-6654321", "fleet@kamranlogistics.pk", "Korangi Industrial Area, Karachi"},
            {"Tariq Mehmood Builders", "0322-9988776", "procurement@tmbuilders.pk", "Gulberg III, Lahore"},
            {"Sanaullah Khan", "0334-1122334", "sanaullah.khan@example.pk", "Bahria Town Phase 7, Rawalpindi"},
            {"Hina Pervaiz", "0302-5566778", "hina.pervaiz@example.pk", "North Nazimabad Block H, Karachi"},
            {"Northern Star Tours", "0315-8899001", "bookings@northernstartours.pk", "Blue Area, Islamabad"}
        };

        List<Customer> saved = new ArrayList<>();
        for (int i = 0; i < rawCustomers.length; i++) {
            Customer c = new Customer(
                rawCustomers[i][0],
                rawCustomers[i][1],
                rawCustomers[i][2],
                rawCustomers[i][3],
                LocalDate.now().minusDays(30 - i * 2L)
            );
            saved.add(customerDAO.save(c));
        }
        return saved;
    }

    private List<Vehicle> seed100Vehicles() {
        // {Brand, Model, Variant, Category, ShowroomCategory, Engine, Transmission, Fuel, Seats, HP, DailyRatePKR, SalePricePKR, Description}
        Object[][] templates = {
            // 1-25: Economy (25 vehicles)
            {"Toyota", "Corolla Altis", "1.6 X CVT", "Economy", "Executive Sedan", "1.6L Dual VVT-i", "Automatic CVT", "Petrol", 5, 120, 8500.0, 6450000.0, "Reliable Pakistani executive sedan with cruise control, alloy rims, and fuel-efficient CVT gearbox."},
            {"Toyota", "Corolla Grande", "1.8 CVT-i Black Interior", "Economy", "Premium Sedan", "1.8L Dual VVT-i", "Automatic 7-Speed", "Petrol", 5, 138, 10500.0, 7550000.0, "Top-of-the-line Corolla Grande with sunroof, paddle shifters, climate control, and leather upholstery."},
            {"Toyota", "Yaris", "ATIV X 1.5 CVT", "Economy", "Compact Sedan", "1.5L Dual VVT-i", "Automatic CVT", "Petrol", 5, 106, 7000.0, 5650000.0, "Modern compact sedan ideal for daily city commuting and intercity highway comfort."},
            {"Honda", "Civic", "RS Turbo 1.5L", "Economy", "Sport Sedan", "1.5L VTEC Turbo", "Automatic CVT", "Petrol", 5, 176, 14500.0, 9850000.0, "High-performance turbocharged Honda Civic RS with Honda Sensing safety suite and sporty styling."},
            {"Honda", "Civic", "Oriel 1.5 M-CVT", "Economy", "Executive Sedan", "1.5L VTEC Turbo", "Automatic CVT", "Petrol", 5, 150, 12500.0, 8650000.0, "Refined Honda Civic Oriel with electric sunroof, digital cluster, and rear AC vents."},
            {"Honda", "City", "Aspire 1.5 LAS CVT", "Economy", "Compact Sedan", "1.5L i-VTEC", "Automatic CVT", "Petrol", 5, 118, 7200.0, 5850000.0, "Spacious subcompact sedan with leather seats, navigation infotainment, and generous boot space."},
            {"Suzuki", "Swift", "GLX CVT", "Economy", "Premium Hatchback", "1.2L K12M VVT", "Automatic CVT", "Petrol", 5, 82, 5800.0, 4720000.0, "Agile city hatchback equipped with 6 airbags, key-less push start, and LED projector headlamps."},
            {"Suzuki", "Alto", "VXR AGS", "Economy", "City Hatchback", "660cc R06A", "Auto Gear Shift", "Petrol", 4, 39, 3800.0, 2995000.0, "Ultra-economical 660cc kei hatchback delivering 22+ km/l fuel economy for urban mobility."},
            {"Suzuki", "Cultus", "VXL AGS", "Economy", "City Hatchback", "1.0L K10B", "Auto Gear Shift", "Petrol", 5, 67, 4500.0, 4240000.0, "Practical 1000cc family hatchback with ABS brakes, dual airbags, and low maintenance cost."},
            {"Hyundai", "Elantra", "GLS 2.0", "Economy", "Executive Sedan", "2.0L MPI DOHC", "Automatic 6-Speed", "Petrol", 5, 154, 11500.0, 7180000.0, "Sleek aerodynamic sedan with wireless charging, sunroof, and plush suspension."},

            // 26-45: Family SUV (20 vehicles)
            {"Toyota", "Land Cruiser", "LC300 ZX 3.5L Twin-Turbo", "Family SUV", "Flagship 4x4 SUV", "3.5L V6 Twin-Turbo", "Automatic 10-Speed", "Petrol", 7, 409, 55000.0, 88500000.0, "Iconic full-size luxury off-road SUV with E-KDSS suspension, 360-camera, and 7-seat VIP cabin."},
            {"Toyota", "Land Cruiser Prado", "TXL 2.8D", "Family SUV", "Premium 4x4 SUV", "2.8L Turbo Diesel", "Automatic 6-Speed", "Diesel", 7, 201, 36000.0, 46500000.0, "Commanding 7-seater Prado built for northern mountain expeditions and executive travel."},
            {"Toyota", "Fortuner", "Legender 2.8 Sigma 4", "Family SUV", "Performance SUV", "2.8L 1GD-FTV Diesel", "Automatic 6-Speed", "Diesel", 7, 201, 26000.0, 19850000.0, "Bold 4x4 Fortuner Legender with dual-tone interior, sequential indicators, and high ground clearance."},
            {"Toyota", "Hilux Revo", "Rocco 2.8 4x4", "Family SUV", "Lifestyle Pickup SUV", "2.8L Turbo Diesel", "Automatic 6-Speed", "Diesel", 5, 201, 24000.0, 16200000.0, "Rugged double-cabin 4x4 Revo Rocco ready for off-road terrain and long-distance touring."},
            {"Kia", "Sportage", "AWD Black Limited", "Family SUV", "Crossover SUV", "2.0L MPI", "Automatic 6-Speed", "Petrol", 5, 155, 15000.0, 9250000.0, "Popular all-wheel-drive family crossover with panoramic sunroof and powered tailgate."},
            {"Hyundai", "Tucson", "AWD Ultimate", "Family SUV", "Crossover SUV", "2.0L MPi", "Automatic 6-Speed", "Petrol", 5, 155, 14800.0, 8950000.0, "Comfortable 5-seat family SUV featuring panoramic roof, leather seats, and hill-descent assist."},
            {"Haval", "H6", "HEV 1.5T Hybrid", "Family SUV", "Hybrid SUV", "1.5L Turbo Hybrid", "DHT Automatic", "Hybrid", 5, 240, 17500.0, 11850000.0, "Tech-loaded hybrid SUV with autonomous emergency braking, HUD display, and panoramic sunroof."},
            {"MG", "HS", "Essence 1.5T", "Family SUV", "Crossover SUV", "1.5L Turbo GDI", "7-Speed DCT", "Petrol", 5, 160, 14500.0, 8450000.0, "Sporty British-heritage crossover with trophy bucket seats, ambient lighting, and MG Pilot."},

            // 46-65: Luxury (20 vehicles)
            {"Mercedes-Benz", "S-Class", "S500 AMG Line", "Luxury", "Ultra-Luxury Saloon", "3.0L Inline-6 Mild Hybrid", "9G-TRONIC Auto", "Petrol", 5, 429, 68000.0, 62000000.0, "Flagship German limousine with MBUX OLED screens, Burmester 4D audio, and air suspension."},
            {"Mercedes-Benz", "E-Class", "E200 Exclusive", "Luxury", "Executive Luxury", "2.0L Turbocharged", "9G-TRONIC Auto", "Petrol", 5, 197, 42000.0, 34500000.0, "Refined business-class Mercedes saloon combining effortless highway poise with classic luxury."},
            {"BMW", "7 Series", "740Li M Sport", "Luxury", "Ultra-Luxury Saloon", "3.0L TwinPower Turbo", "8-Speed Steptronic", "Petrol", 5, 375, 65000.0, 59500000.0, "Executive long-wheelbase BMW flagship with Sky Lounge panoramic roof and rear executive lounge."},
            {"BMW", "5 Series", "530i M Sport", "Luxury", "Executive Luxury", "2.0L TwinPower Turbo", "8-Speed Steptronic", "Petrol", 5, 248, 40000.0, 32500000.0, "Dynamic luxury sports sedan balancing sharp handling with executive cabin refinement."},
            {"Audi", "A8 L", "55 TFSI Quattro", "Luxury", "Ultra-Luxury Saloon", "3.0L V6 TFSI Quattro", "8-Speed Tiptronic", "Petrol", 5, 335, 60000.0, 54000000.0, "All-wheel-drive Audi flagship featuring HD Matrix LED lights and adaptive air suspension."},
            {"Audi", "A6", "45 TFSI S-Line", "Luxury", "Executive Luxury", "2.0L TFSI Turbo", "7-Speed S-Tronic", "Petrol", 5, 245, 38000.0, 29800000.0, "Progressive luxury sedan with dual touchscreens, Virtual Cockpit, and Quattro confidence."},
            {"Lexus", "LS 500", "Executive AWD", "Luxury", "Japanese Flagship", "3.4L V6 Twin-Turbo", "10-Speed Direct-Shift", "Petrol", 5, 416, 58000.0, 52000000.0, "Handcrafted Japanese luxury flagship renowned for whisper-quiet cabin and Takumi craftsmanship."},
            {"Range Rover", "Autobiography", "P400 LWB", "Luxury", "Ultra-Luxury SUV", "3.0L Mild-Hybrid Turbo", "8-Speed Automatic", "Petrol", 5, 395, 72000.0, 79000000.0, "Peerless British luxury SUV offering royal comfort, semi-aniline leather, and all-terrain mastery."},

            // 66-77: Truck (12 vehicles)
            {"Isuzu", "N-Series", "NPR 71 Box Truck", "Truck", "Commercial Cargo", "4.6L 4HG1 Diesel", "Manual 6-Speed", "Diesel", 3, 121, 16000.0, 8950000.0, "Heavy-duty 16-foot container cargo truck engineered for intercity commercial logistics."},
            {"Isuzu", "F-Series", "FVR 34 Flatbed", "Truck", "Heavy Freight", "7.8L 6HK1-TC Diesel", "Manual 9-Speed", "Diesel", 3, 240, 25000.0, 15800000.0, "High-payload commercial freight truck built for industrial machinery and port transport."},
            {"Hino", "300 Series", "Dutro Refrigerated", "Truck", "Cold-Chain Logistics", "4.0L N04C Turbo Diesel", "Manual 6-Speed", "Diesel", 3, 150, 18500.0, 10400000.0, "Temperature-controlled chiller truck ideal for pharmaceutical and perishable goods delivery."},
            {"Hyundai", "Shehzore", "H-100 Deck Truck", "Truck", "Urban Delivery", "2.6L T2 Diesel", "Manual 5-Speed", "Diesel", 3, 79, 8500.0, 4350000.0, "Trusted light commercial pickup truck for quick intra-city distribution and shifting."},
            {"JAC", "X200", "2.8L Single Cabin", "Truck", "Light Commercial", "2.8L Turbo Diesel", "Manual 5-Speed", "Diesel", 3, 108, 9000.0, 4650000.0, "Fuel-efficient light commercial loader with reinforced chassis and power steering."},
            {"Suzuki", "Ravi", "Euro II Pickup", "Truck", "Mini Loader", "796cc F8B", "Manual 4-Speed", "Petrol", 2, 37, 4200.0, 1956000.0, "Compact mini-truck tailored for narrow market streets and last-mile cargo runs."},

            // 78-88: Bus (11 vehicles)
            {"Toyota", "Coaster", "Saloon 30-Seater", "Bus", "Executive Minibus", "4.0L N04C Turbo Diesel", "Manual 5-Speed", "Diesel", 30, 136, 28000.0, 22500000.0, "Air-conditioned 30-passenger executive coaster preferred for corporate shuttles and family tours."},
            {"Daewoo", "Express Coach", "BH117H Luxury", "Bus", "Intercity Coach", "11.0L DE12TIS Diesel", "Manual 6-Speed", "Diesel", 45, 340, 48000.0, 38500000.0, "Long-haul 45-seater luxury coach with reclining seats, air suspension, and onboard entertainment."},
            {"Yutong", "Master Nova", "ZK6122H9 Sleeper/VIP", "Bus", "Luxury Tour Coach", "9.7L Weichai Turbo Diesel", "Manual 6-Speed", "Diesel", 42, 336, 45000.0, 36000000.0, "Modern intercity luxury bus equipped with dual-zone climate control and spacious luggage bays."},
            {"Higer", "KLQ6119", "Executive Touring Bus", "Bus", "Charter Coach", "8.9L Cummins Diesel", "Automatic 6-Speed", "Diesel", 40, 300, 42000.0, 33500000.0, "High-comfort charter bus ideal for university delegations, tourism groups, and VIP events."},

            // 89-100: Bike (12 vehicles)
            {"Honda", "CB 150F", "Special Edition", "Bike", "Sport Commuter", "150cc 4-Stroke OHC", "Manual 5-Speed", "Petrol", 2, 12, 2200.0, 493900.0, "Smooth balancer-shaft 150cc street motorcycle with front disc brake and alloy wheels."},
            {"Honda", "CG 125", "Self Start Gold Edition", "Bike", "Classic Street", "125cc 4-Stroke OHV", "Manual 5-Speed", "Petrol", 2, 11, 1600.0, 282900.0, "Iconic Pakistani commuter motorcycle known for brisk acceleration and rugged durability."},
            {"Honda", "CD 70", "Dream Edition", "Bike", "Daily Commuter", "72cc 4-Stroke OHC", "Manual 4-Speed", "Petrol", 2, 6, 1100.0, 157900.0, "Ultra-lightweight fuel-sipping 70cc motorcycle delivering 55+ km/l daily mileage."},
            {"Yamaha", "YBR 125G", "Matte Grey Off-Road", "Bike", "Adventure Commuter", "124cc 4-Stroke SOHC", "Manual 5-Speed", "Petrol", 2, 11, 2100.0, 485000.0, "Sporty touring bike with dual-purpose tires, front disc brake, and digital fuel gauge."},
            {"Suzuki", "GS 150", "SE Black", "Bike", "Touring Roadster", "150cc 4-Stroke SOHC", "Manual 5-Speed", "Petrol", 2, 12, 2000.0, 389000.0, "Comfortable long-range commuter motorcycle with electric start and plush seat."},
            {"Benelli", "TNT 150i", "EFI Streetfighter", "Bike", "Performance Naked", "149.8cc EFI Liquid-Cooled", "Manual 5-Speed", "Petrol", 2, 14, 3200.0, 745000.0, "Italian-styled fuel-injected naked sport bike with upside-down forks and petal disc brakes."}
        };

        // Exact category counts summing to 100:
        // Economy: 25, Family SUV: 20, Luxury: 20, Truck: 12, Bus: 11, Bike: 12 => 100 total
        String[] categoryPlan = new String[100];
        int idx = 0;
        for (int i = 0; i < 25; i++) categoryPlan[idx++] = "Economy";
        for (int i = 0; i < 20; i++) categoryPlan[idx++] = "Family SUV";
        for (int i = 0; i < 20; i++) categoryPlan[idx++] = "Luxury";
        for (int i = 0; i < 12; i++) categoryPlan[idx++] = "Truck";
        for (int i = 0; i < 11; i++) categoryPlan[idx++] = "Bus";
        for (int i = 0; i < 12; i++) categoryPlan[idx++] = "Bike";

        String[] cityPrefixes = {"KHI", "LHR", "ISB", "RWP", "PEW"};
        String[] conditions = {"Brand New", "Showroom Mint", "Certified Pre-Owned", "Excellent"};
        List<Vehicle> created = new ArrayList<>(100);

        for (int i = 0; i < 100; i++) {
            String targetCategory = categoryPlan[i];
            List<Object[]> matchingTemplates = new ArrayList<>();
            for (Object[] t : templates) {
                if (targetCategory.equals(t[3])) {
                    matchingTemplates.add(t);
                }
            }
            Object[] tpl = matchingTemplates.get(i % matchingTemplates.size());

            int year = 2022 + (i % 5); // 2022..2026
            String regNum = String.format("%s-%02d-%03d", cityPrefixes[i % cityPrefixes.length], (year % 100), (101 + i));
            int mileage = (year == 2026) ? (150 + (i * 37) % 1200) : (4500 + (i * 1930) % 48000);
            String condition = (year >= 2025) ? conditions[i % 2] : conditions[2 + (i % 2)];

            double rateFactor = 1.0 + ((year - 2023) * 0.04);
            double dailyRate = Math.round(((Double) tpl[10]) * rateFactor / 100.0) * 100.0;
            double salePrice = Math.round(((Double) tpl[11]) * rateFactor / 10000.0) * 10000.0;

            Vehicle v = VehicleFactory.createFullVehicle(
                regNum,
                (String) tpl[0],
                (String) tpl[1],
                year,
                (String) tpl[2],
                targetCategory,
                (String) tpl[4],
                (String) tpl[5],
                (String) tpl[6],
                (String) tpl[7],
                mileage,
                (Integer) tpl[8],
                (Integer) tpl[9],
                condition,
                dailyRate,
                salePrice,
                (String) tpl[12],
                null,
                null,
                "AVAILABLE"
            );
            created.add(vehicleDAO.save(v));
        }

        return created;
    }

    private void seedDemoTransactions(User admin, List<Customer> customers, List<Vehicle> vehicles) {
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Create 3 Active Rentals (vehicles index 0, 25, 45 => RENTED)
                int[] rentVehicleIndices = {0, 25, 45};
                for (int i = 0; i < rentVehicleIndices.length; i++) {
                    Vehicle v = vehicles.get(rentVehicleIndices[i]);
                    Customer c = customers.get(i);
                    int days = 5 + i * 2;
                    double baseAmount = v.calculateRentalCharge(days);

                    Rental r = new Rental();
                    r.setVehicleId(v.getVehicleId());
                    r.setCustomerId(c.getCustomerId());
                    r.setHandledBy(admin.getUserId());
                    r.setRentalDate(LocalDate.now().minusDays(2));
                    r.setDueDate(LocalDate.now().plusDays(days - 2L));
                    r.setDailyRate(v.getDailyRentalRate());
                    r.setBaseAmount(baseAmount);
                    r.setLateFee(0.0);
                    r.setTotalAmount(baseAmount);
                    r.setRentalStatus("ACTIVE");
                    r.setNotes("Corporate / executive rental agreement");
                    rentalDAO.insert(conn, r);

                    vehicleDAO.updateStatus(conn, v.getVehicleId(), "RENTED");

                    Payment p = new Payment();
                    p.setPaymentReference("PAY-RNT-" + (1001 + i));
                    p.setCustomerId(c.getCustomerId());
                    p.setRentalId(r.getRentalId());
                    p.setPaymentType("RENTAL_ADVANCE");
                    p.setAmount(baseAmount);
                    p.setPaymentMethod(i == 0 ? "CARD" : "BANK_TRANSFER");
                    p.setNotes("Advance rental payment for " + v.getShortTitle());
                    paymentDAO.insert(conn, p);
                }

                // 2. Create 2 Completed Sales (vehicles index 1, 26 => SOLD)
                int[] soldVehicleIndices = {1, 26};
                for (int i = 0; i < soldVehicleIndices.length; i++) {
                    Vehicle v = vehicles.get(soldVehicleIndices[i]);
                    Customer c = customers.get(3 + i);
                    double tax = v.calculateSaleTax();
                    double total = v.calculateTotalPurchaseAmount();

                    Sale s = new Sale();
                    s.setReceiptNumber("AW-SALE-2026-" + (5001 + i));
                    s.setVehicleId(v.getVehicleId());
                    s.setCustomerId(c.getCustomerId());
                    s.setHandledBy(admin.getUserId());
                    s.setSaleDate(LocalDate.now().minusDays(4 - i));
                    s.setSalePrice(v.getSalePrice());
                    s.setTaxAmount(tax);
                    s.setTotalAmount(total);
                    s.setPaymentMethod(i == 0 ? "BANK_TRANSFER" : "CASH");
                    s.setNotes("Full showroom purchase with registration transfer");
                    saleDAO.insert(conn, s);

                    vehicleDAO.updateStatus(conn, v.getVehicleId(), "SOLD");

                    Payment p = new Payment();
                    p.setPaymentReference("PAY-SAL-" + (2001 + i));
                    p.setCustomerId(c.getCustomerId());
                    p.setSaleId(s.getSaleId());
                    p.setPaymentType("VEHICLE_SALE");
                    p.setAmount(total);
                    p.setPaymentMethod(s.getPaymentMethod());
                    p.setNotes("Showroom sale receipt " + s.getReceiptNumber());
                    paymentDAO.insert(conn, p);
                }

                // 3. Create 1 Active Maintenance (vehicle index 65 => MAINTENANCE) + 1 Completed Maintenance
                Vehicle maintVehicle = vehicles.get(65);
                MaintenanceRecord activeMaint = new MaintenanceRecord();
                activeMaint.setVehicleId(maintVehicle.getVehicleId());
                activeMaint.setMaintenanceDate(LocalDate.now().minusDays(1));
                activeMaint.setDescription("Complete brake pad replacement, engine oil service, and 4x4 suspension alignment");
                activeMaint.setMaintenanceCost(48500.0);
                activeMaint.setServiceProvider("AutoWorld Certified Service Bay #2");
                activeMaint.setMaintenanceStatus("IN_PROGRESS");
                maintenanceDAO.insert(conn, activeMaint);
                vehicleDAO.updateStatus(conn, maintVehicle.getVehicleId(), "MAINTENANCE");

                MaintenanceRecord doneMaint = new MaintenanceRecord();
                doneMaint.setVehicleId(vehicles.get(10).getVehicleId());
                doneMaint.setMaintenanceDate(LocalDate.now().minusDays(10));
                doneMaint.setCompletionDate(LocalDate.now().minusDays(8));
                doneMaint.setDescription("Scheduled 10,000 km inspection, synthetic oil change, and cabin filter renewal");
                doneMaint.setMaintenanceCost(14500.0);
                doneMaint.setServiceProvider("Toyota Central Motors Workshop");
                doneMaint.setMaintenanceStatus("COMPLETED");
                maintenanceDAO.insert(conn, doneMaint);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AutoWorldException("Failed seeding demo transactions: " + e.getMessage(), e);
        }

        // 4. Seed Vehicle Orders
        String[][] orderSpecs = {
            {"AW-ORD-3001", "PURCHASE_RESERVATION", "PENDING", "Customer requested white exterior inspection before final bank transfer"},
            {"AW-ORD-3002", "RENTAL_BOOKING", "APPROVED", "Approved for 10-day northern tour reservation"},
            {"AW-ORD-3003", "PURCHASE_RESERVATION", "COMPLETED", "Delivered to corporate fleet client"},
            {"AW-ORD-3004", "RENTAL_BOOKING", "REJECTED", "Requested dates overlapped with scheduled maintenance"}
        };
        for (int i = 0; i < orderSpecs.length; i++) {
            VehicleOrder o = new VehicleOrder();
            o.setOrderNumber(orderSpecs[i][0]);
            o.setCustomerId(customers.get(5 + i).getCustomerId());
            o.setVehicleId(vehicles.get(15 + i * 5).getVehicleId());
            o.setOrderType(orderSpecs[i][1]);
            o.setOrderDate(LocalDate.now().minusDays(3 - i));
            o.setOrderStatus(orderSpecs[i][2]);
            o.setNotes(orderSpecs[i][3]);
            orderDAO.save(o);
        }

        // 5. Seed Customer Feedback
        Object[][] feedbackSpecs = {
            {0, 0, 5, "Immaculate Corolla Altis! Spotless interior, chilled AC, and super fast handover."},
            {1, 25, 5, "Land Cruiser LC300 performed like a dream on our Islamabad to Hunza family trip."},
            {2, 45, 5, "Mercedes-Benz S500 arrived in showroom-new condition. Truly 5-star executive service."},
            {3, 3, 4, "Civic RS Turbo has thrilling pickup and clean documentation. Highly recommended."},
            {4, 30, 5, "Kia Sportage AWD was comfortable for the whole family and very fuel efficient."},
            {5, 88, 5, "Honda CB 150F was tuned perfectly and ready on time."}
        };
        for (Object[] fbSpec : feedbackSpecs) {
            Feedback fb = new Feedback();
            fb.setCustomerId(customers.get((Integer) fbSpec[0]).getCustomerId());
            fb.setVehicleId(vehicles.get((Integer) fbSpec[1]).getVehicleId());
            fb.setRating((Integer) fbSpec[2]);
            fb.setComments((String) fbSpec[3]);
            fb.setFeedbackDate(LocalDate.now().minusDays(1));
            feedbackDAO.save(fb);
        }
    }
}
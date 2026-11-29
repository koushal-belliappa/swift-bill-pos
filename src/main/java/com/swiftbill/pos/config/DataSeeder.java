package com.swiftbill.pos.config;

import com.swiftbill.pos.model.*;
import com.swiftbill.pos.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;

    @Override
    public void run(String... args) {
        seedUsers();
        seedProducts();
        seedCoupons();
        log.info("====================================================");
        log.info("  SwiftBill POS is ready at http://localhost:8080");
        log.info("  Admin   → username: admin    / password: admin123");
        log.info("  Cashier → username: cashier1 / password: cashier123");
        log.info("====================================================");
    }

    // ── Users ─────────────────────────────────────────────
    private void seedUsers() {
        if (userRepository.count() > 0) return;
        userRepository.save(user("admin",    "admin123",    User.UserRole.ADMIN,   "Admin Manager"));
        userRepository.save(user("cashier1", "cashier123",  User.UserRole.CASHIER, "Priya Sharma"));
        userRepository.save(user("cashier2", "cashier456",  User.UserRole.CASHIER, "Ravi Kumar"));
        userRepository.save(user("cashier3", "cashier789",  User.UserRole.CASHIER, "Ananya Reddy"));
        log.info("Seeded 4 demo users (1 admin, 3 cashiers).");
    }

    // ── Products (50 items across 8 categories) ───────────
    private void seedProducts() {
        if (productRepository.count() > 0) return;

        // ── Electronics ──────────────────────────────────
        save("Samsung Galaxy Buds 2",          "ELEC-001","8801643680619","Electronics",3499,25,"Wireless ANC earbuds");
        save("boAt Rockerz 450",               "ELEC-002","8906117111234","Electronics",1299,18,"Bluetooth on-ear headphones");
        save("Mi Power Bank 10000mAh",          "ELEC-003","6934177700019","Electronics", 799,30,"Fast-charging portable power bank");
        save("TP-Link USB Hub 4-Port",          "ELEC-004","6935364012345","Electronics", 599,12,"USB 3.0 hub");
        save("Anker 20W USB-C GaN Charger",    "ELEC-005","0194644090123","Electronics",1499, 4,"Compact GaN wall charger");
        save("JBL Go 3 Bluetooth Speaker",     "ELEC-006","0050036388123","Electronics",2999,10,"Portable waterproof speaker");
        save("Logitech M235 Wireless Mouse",   "ELEC-007","0097855077614","Electronics", 999,20,"2.4GHz wireless mouse");
        save("Portronics Harmonics Z5 Earbuds","ELEC-008","8906137523456","Electronics", 799,15,"True wireless earbuds");

        // ── Groceries ─────────────────────────────────────
        save("Tata Salt 1kg",                  "GROC-001","8901272001234","Groceries",  22,100,"Iodised table salt");
        save("Aashirvaad Atta 5kg",            "GROC-002","8901030891234","Groceries", 285, 50,"Whole wheat flour");
        save("Amul Butter 500g",               "GROC-003","8901396011234","Groceries", 285, 20,"Pasteurised butter");
        save("Fortune Sunflower Oil 1L",       "GROC-004","8906001501234","Groceries", 165, 35,"Refined sunflower oil");
        save("Tata Tea Premium 500g",          "GROC-005","8901272021234","Groceries", 215,  3,"Premium blend tea");
        save("Daawat Basmati Rice 5kg",        "GROC-006","8901015501234","Groceries", 549, 25,"Long-grain basmati rice");
        save("MDH Garam Masala 100g",          "GROC-007","8906001521234","Groceries",  85, 40,"Aromatic spice blend");
        save("Kissan Mixed Fruit Jam 500g",    "GROC-008","8901030921234","Groceries", 155, 22,"Fruit preserve");

        // ── Beverages ─────────────────────────────────────
        save("Coca-Cola 750ml",                "BEV-001","0049000028928","Beverages",  45, 60,"Chilled cola drink");
        save("Tropicana Orange Juice 1L",      "BEV-002","0048500218234","Beverages", 125, 24,"100% fruit juice");
        save("Red Bull Energy Drink 250ml",    "BEV-003","9002490100045","Beverages", 125,  2,"Energy drink with taurine");
        save("Bisleri Mineral Water 1L",       "BEV-004","8901234567890","Beverages",  20, 80,"Packaged mineral water");
        save("Nescafe Classic 100g",           "BEV-005","0028000589836","Beverages", 349, 15,"Instant coffee");
        save("Paperboat Aamras 200ml",         "BEV-006","8906003181234","Beverages",  30, 48,"Mango drink");
        save("Minute Maid Pulpy Orange 400ml", "BEV-007","0049000006672","Beverages",  40, 36,"Pulpy orange drink");

        // ── Snacks ────────────────────────────────────────
        save("Lay's Classic Salted 52g",       "SNCK-001","0028400339421","Snacks",    20, 55,"Potato chips");
        save("Oreo Original 150g",             "SNCK-002","0070221004223","Snacks",    45, 40,"Chocolate sandwich cookies");
        save("Haldiram's Bhujia 400g",         "SNCK-003","8906002340123","Snacks",   165, 22,"Spicy namkeen");
        save("KitKat 4-finger 41.5g",          "SNCK-004","0028000215546","Snacks",    50,  0,"Chocolate wafer bar");
        save("Britannia Good Day 100g",        "SNCK-005","8901063024123","Snacks",    30, 48,"Butter cookies");
        save("Kurkure Masala Munch 90g",       "SNCK-006","8901491101234","Snacks",    20, 60,"Corn puff snack");
        save("Pringles Original 107g",         "SNCK-007","0038000845376","Snacks",   185, 18,"Stackable potato crisps");

        // ── Stationery ────────────────────────────────────
        save("Classmate Notebook A4 200pg",    "STAT-001","8901233001234","Stationery", 85, 30,"Single-ruled notebook");
        save("Cello Butterflow Pens 10pk",     "STAT-002","8901233011234","Stationery", 65,  5,"Ball-point pens");
        save("Stapler with 1000 Pins",         "STAT-003","8901233021234","Stationery",199, 10,"Medium-duty stapler");
        save("Scotch Tape 24mm x 66m",         "STAT-004","0051131960612","Stationery", 65, 18,"Clear adhesive tape");
        save("Post-it Notes 3x3 100 sheets",   "STAT-005","0051141908501","Stationery",199,  1,"Self-stick notes");
        save("Faber-Castell Colour Pencils 24","STAT-006","4005401128922","Stationery",199, 14,"Premium colour pencils");

        // ── Personal Care ─────────────────────────────────
        save("Dove Body Lotion 400ml",         "CARE-001","8901030941234","Personal Care",349,20,"Moisturising body lotion");
        save("Head & Shoulders Shampoo 340ml", "CARE-002","8001090234567","Personal Care",299,25,"Anti-dandruff shampoo");
        save("Colgate MaxFresh 150g",          "CARE-003","8901314900123","Personal Care", 99,45,"Whitening toothpaste");
        save("Nivea Men Face Wash 100ml",      "CARE-004","4006000018431","Personal Care",249,16,"Oil-control face wash");
        save("Gillette Mach3 Razor",           "CARE-005","0047400006012","Personal Care",299, 8,"3-blade razor");
        save("Parachute Coconut Oil 500ml",    "CARE-006","8901030511234","Personal Care",199,30,"Pure coconut oil");

        // ── Dairy ─────────────────────────────────────────
        save("Amul Dahi 400g",                 "DAIRY-001","8901396021234","Dairy",     55, 25,"Fresh natural yoghurt");
        save("Nestle Slim Milk 1L",            "DAIRY-002","8901058861234","Dairy",     79, 20,"Toned UHT milk");
        save("Amul Cheese Slices 200g",        "DAIRY-003","8901396031234","Dairy",    175, 12,"Processed cheese slices");
        save("Mother Dairy Paneer 200g",       "DAIRY-004","8901735001234","Dairy",    120,  8,"Fresh cottage cheese");
        save("Britannia Cheese Spread 180g",   "DAIRY-005","8901063541234","Dairy",    155,  3,"Creamy cheese spread");

        // ── Home Care ─────────────────────────────────────
        save("Dettol Handwash 200ml",          "HOME-001","8901396051234","Home Care",  99, 35,"Original antibacterial soap");
        save("Vim Dishwash Gel 250ml",         "HOME-002","8901030961234","Home Care",  65, 28,"Lemon dishwash gel");
        save("Harpic Power Plus 500ml",        "HOME-003","8901030971234","Home Care", 165, 15,"Toilet cleaner");

        log.info("Seeded 50 products across 8 categories.");
    }

    // ── Coupons ───────────────────────────────────────────
    private void seedCoupons() {
        if (couponRepository.count() > 0) return;
        couponRepository.save(coupon("SAVE10",    Coupon.CouponType.PERCENTAGE, 10, 500,  200,  "10% off on orders ≥ ₹500 (max ₹200)"));
        couponRepository.save(coupon("FLAT100",   Coupon.CouponType.FLAT,      100,1000, null,  "Flat ₹100 off on orders ≥ ₹1,000"));
        couponRepository.save(coupon("FESTIVE20", Coupon.CouponType.PERCENTAGE, 20,2000,  500,  "Festive 20% off ≥ ₹2,000 (max ₹500)"));
        couponRepository.save(coupon("NEWUSER50", Coupon.CouponType.FLAT,       50, 200, null,  "₹50 off for new users on orders ≥ ₹200"));
        couponRepository.save(coupon("SUPER15",   Coupon.CouponType.PERCENTAGE, 15,1500,  300,  "Super 15% off ≥ ₹1,500 (max ₹300)"));
        couponRepository.save(coupon("WELCOME25", Coupon.CouponType.FLAT,       25, 100, null,  "₹25 off on any order ≥ ₹100"));
        log.info("Seeded 6 demo coupons.");
    }

    // ── Helpers ───────────────────────────────────────────
    private User user(String username, String pwd, User.UserRole role, String displayName) {
        return User.builder().username(username).password(pwd)
                .role(role).displayName(displayName).active(true).build();
    }

    private void save(String name, String sku, String barcode, String category,
                      int price, int stock, String desc) {
        productRepository.save(Product.builder()
                .name(name).sku(sku).barcode(barcode).category(category)
                .price(new BigDecimal(price)).stock(stock).description(desc).active(true)
                .build());
    }

    private Coupon coupon(String code, Coupon.CouponType type, int value,
                          int minOrder, Integer maxDiscount, String desc) {
        return Coupon.builder()
                .code(code).type(type)
                .value(new BigDecimal(value))
                .minimumOrder(new BigDecimal(minOrder))
                .maximumDiscount(maxDiscount != null ? new BigDecimal(maxDiscount) : null)
                .description(desc).active(true)
                .expiryDate(LocalDateTime.now().plusYears(1))
                .build();
    }
}

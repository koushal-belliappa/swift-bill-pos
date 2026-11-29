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

    // ── Products (85 items across 10 categories) ───────────
    private void seedProducts() {
        int added = 0;

        // ── Electronics ──────────────────────────────────
        added += saveIfAbsent("Samsung Galaxy Buds 2",          "ELEC-001","8801643680619","Electronics",3499,25,"Wireless ANC earbuds");
        added += saveIfAbsent("boAt Rockerz 450",               "ELEC-002","8906117111234","Electronics",1299,18,"Bluetooth on-ear headphones");
        added += saveIfAbsent("Mi Power Bank 10000mAh",          "ELEC-003","6934177700019","Electronics", 799,30,"Fast-charging portable power bank");
        added += saveIfAbsent("TP-Link USB Hub 4-Port",          "ELEC-004","6935364012345","Electronics", 599,12,"USB 3.0 hub");
        added += saveIfAbsent("Anker 20W USB-C GaN Charger",    "ELEC-005","0194644090123","Electronics",1499, 4,"Compact GaN wall charger");
        added += saveIfAbsent("JBL Go 3 Bluetooth Speaker",     "ELEC-006","0050036388123","Electronics",2999,10,"Portable waterproof speaker");
        added += saveIfAbsent("Logitech M235 Wireless Mouse",   "ELEC-007","0097855077614","Electronics", 999,20,"2.4GHz wireless mouse");
        added += saveIfAbsent("Portronics Harmonics Z5 Earbuds","ELEC-008","8906137523456","Electronics", 799,15,"True wireless earbuds");
        added += saveIfAbsent("SanDisk 64GB USB 3.0 Drive",     "ELEC-009","0619659177829","Electronics", 499,35,"High-speed flash drive");
        added += saveIfAbsent("Logitech K270 Wireless Keyboard","ELEC-010","0097855077621","Electronics",1599,14,"Full-size wireless keyboard");
        added += saveIfAbsent("boAt Airdopes 141 TWS",          "ELEC-011","8906117119988","Electronics",1199,22,"42H playback earbuds");
        added += saveIfAbsent("Anker USB-C to C Cable 1.8m",    "ELEC-012","0194644090999","Electronics", 449,40,"Braided 60W fast cable");

        // ── Groceries ─────────────────────────────────────
        added += saveIfAbsent("Tata Salt 1kg",                  "GROC-001","8901272001234","Groceries",  22,100,"Iodised table salt");
        added += saveIfAbsent("Aashirvaad Atta 5kg",            "GROC-002","8901030891234","Groceries", 285, 50,"Whole wheat flour");
        added += saveIfAbsent("Amul Butter 500g",               "GROC-003","8901396011234","Groceries", 285, 20,"Pasteurised butter");
        added += saveIfAbsent("Fortune Sunflower Oil 1L",       "GROC-004","8906001501234","Groceries", 165, 35,"Refined sunflower oil");
        added += saveIfAbsent("Tata Tea Premium 500g",          "GROC-005","8901272021234","Groceries", 215,  3,"Premium blend tea");
        added += saveIfAbsent("Daawat Basmati Rice 5kg",        "GROC-006","8901015501234","Groceries", 549, 25,"Long-grain basmati rice");
        added += saveIfAbsent("MDH Garam Masala 100g",          "GROC-007","8906001521234","Groceries",  85, 40,"Aromatic spice blend");
        added += saveIfAbsent("Kissan Mixed Fruit Jam 500g",    "GROC-008","8901030921234","Groceries", 155, 22,"Fruit preserve");
        added += saveIfAbsent("Tata Sampann Toor Dal 1kg",      "GROC-009","8901272091234","Groceries", 185, 30,"Unpolished pigeon peas");
        added += saveIfAbsent("Maggi 2-Min Noodles 4-Pack",     "GROC-010","8901058851234","Groceries",  56, 65,"Masala instant noodles");
        added += saveIfAbsent("Parrys White Sugar 1kg",         "GROC-011","8901425001234","Groceries",  54, 45,"Refined sulphur-free sugar");
        added += saveIfAbsent("Everest Turmeric Powder 200g",   "GROC-012","8901786101234","Groceries",  72, 38,"Pure haldi powder");

        // ── Beverages ─────────────────────────────────────
        added += saveIfAbsent("Coca-Cola 750ml",                "BEV-001","0049000028928","Beverages",  45, 60,"Chilled cola drink");
        added += saveIfAbsent("Tropicana Orange Juice 1L",      "BEV-002","0048500218234","Beverages", 125, 24,"100% fruit juice");
        added += saveIfAbsent("Red Bull Energy Drink 250ml",    "BEV-003","9002490100045","Beverages", 125,  2,"Energy drink with taurine");
        added += saveIfAbsent("Bisleri Mineral Water 1L",       "BEV-004","8901234567890","Beverages",  20, 80,"Packaged mineral water");
        added += saveIfAbsent("Nescafe Classic 100g",           "BEV-005","0028000589836","Beverages", 349, 15,"Instant coffee");
        added += saveIfAbsent("Paperboat Aamras 200ml",         "BEV-006","8906003181234","Beverages",  30, 48,"Mango drink");
        added += saveIfAbsent("Minute Maid Pulpy Orange 400ml", "BEV-007","0049000006672","Beverages",  40, 36,"Pulpy orange drink");
        added += saveIfAbsent("Tetley Green Tea 25 Bags",       "BEV-008","8901052101234","Beverages", 160, 25,"Lemon & honey green tea");
        added += saveIfAbsent("Sprite Lemon-Lime 750ml",        "BEV-009","0049000028997","Beverages",  45, 50,"Refreshing lemon soda");
        added += saveIfAbsent("Gatorade Blue Bolt 500ml",       "BEV-010","0052000012345","Beverages",  50, 30,"Sports electrolyte drink");
        added += saveIfAbsent("Amul Kool Badam Milk 180ml",     "BEV-011","8901396091234","Beverages",  25, 42,"Chilled almond milk");

        // ── Snacks ────────────────────────────────────────
        added += saveIfAbsent("Lay's Classic Salted 52g",       "SNCK-001","0028400339421","Snacks",    20, 55,"Potato chips");
        added += saveIfAbsent("Oreo Original 150g",             "SNCK-002","0070221004223","Snacks",    45, 40,"Chocolate sandwich cookies");
        added += saveIfAbsent("Haldiram's Bhujia 400g",         "SNCK-003","8906002340123","Snacks",   165, 22,"Spicy namkeen");
        added += saveIfAbsent("KitKat 4-finger 41.5g",          "SNCK-004","0028000215546","Snacks",    50,  0,"Chocolate wafer bar");
        added += saveIfAbsent("Britannia Good Day 100g",        "SNCK-005","8901063024123","Snacks",    30, 48,"Butter cookies");
        added += saveIfAbsent("Kurkure Masala Munch 90g",       "SNCK-006","8901491101234","Snacks",    20, 60,"Corn puff snack");
        added += saveIfAbsent("Pringles Original 107g",         "SNCK-007","0038000845376","Snacks",   185, 18,"Stackable potato crisps");
        added += saveIfAbsent("Cadbury Dairy Milk Silk 150g",   "SNCK-008","7622201451234","Snacks",   180, 28,"Smooth milk chocolate");
        added += saveIfAbsent("Happilo Roasted Almonds 200g",   "SNCK-009","8906094121234","Snacks",   295, 16,"Lightly salted California almonds");
        added += saveIfAbsent("Bingo! Mad Angles Achaari 72g",  "SNCK-010","8901725121234","Snacks",    20, 50,"Achaari masti triangle chips");
        added += saveIfAbsent("Unibic Choco Chip Cookies 150g", "SNCK-011","8906009071234","Snacks",    60, 32,"Crunchy choco chip biscuits");

        // ── Stationery ────────────────────────────────────
        added += saveIfAbsent("Classmate Notebook A4 200pg",    "STAT-001","8901233001234","Stationery", 85, 30,"Single-ruled notebook");
        added += saveIfAbsent("Cello Butterflow Pens 10pk",     "STAT-002","8901233011234","Stationery", 65,  5,"Ball-point pens");
        added += saveIfAbsent("Stapler with 1000 Pins",         "STAT-003","8901233021234","Stationery",199, 10,"Medium-duty stapler");
        added += saveIfAbsent("Scotch Tape 24mm x 66m",         "STAT-004","0051131960612","Stationery", 65, 18,"Clear adhesive tape");
        added += saveIfAbsent("Post-it Notes 3x3 100 sheets",   "STAT-005","0051141908501","Stationery",199,  1,"Self-stick notes");
        added += saveIfAbsent("Faber-Castell Colour Pencils 24","STAT-006","4005401128922","Stationery",199, 14,"Premium colour pencils");
        added += saveIfAbsent("JK Copier A4 Paper 500 Sheets",  "STAT-007","8901233091234","Stationery",320, 20,"75 GSM printing paper ream");
        added += saveIfAbsent("Camlin Whiteboard Markers 4pk",  "STAT-008","8901425091234","Stationery",120, 24,"Assorted erasable markers");
        added += saveIfAbsent("Casio fx-82MS Calculator",       "STAT-009","4971850182269","Stationery",595,  9,"Scientific 240-function calculator");

        // ── Personal Care ─────────────────────────────────
        added += saveIfAbsent("Dove Body Lotion 400ml",         "CARE-001","8901030941234","Personal Care",349,20,"Moisturising body lotion");
        added += saveIfAbsent("Head & Shoulders Shampoo 340ml", "CARE-002","8001090234567","Personal Care",299,25,"Anti-dandruff shampoo");
        added += saveIfAbsent("Colgate MaxFresh 150g",          "CARE-003","8901314900123","Personal Care", 99,45,"Whitening toothpaste");
        added += saveIfAbsent("Nivea Men Face Wash 100ml",      "CARE-004","4006000018431","Personal Care",249,16,"Oil-control face wash");
        added += saveIfAbsent("Gillette Mach3 Razor",           "CARE-005","0047400006012","Personal Care",299, 8,"3-blade razor");
        added += saveIfAbsent("Parachute Coconut Oil 500ml",    "CARE-006","8901030511234","Personal Care",199,30,"Pure coconut oil");
        added += saveIfAbsent("Dove Cream Beauty Bar 3-Pack",   "CARE-007","8901030981234","Personal Care",175,35,"Gentle moisturising soap");
        added += saveIfAbsent("Listerine Cool Mint 250ml",      "CARE-008","8901012111234","Personal Care",155,22,"Antiseptic mouthwash");
        added += saveIfAbsent("Dettol Antiseptic Liquid 250ml", "CARE-009","8901396081234","Personal Care",135,28,"First-aid disinfectant");

        // ── Dairy ─────────────────────────────────────────
        added += saveIfAbsent("Amul Dahi 400g",                 "DAIRY-001","8901396021234","Dairy",     55, 25,"Fresh natural yoghurt");
        added += saveIfAbsent("Nestle Slim Milk 1L",            "DAIRY-002","8901058861234","Dairy",     79, 20,"Toned UHT milk");
        added += saveIfAbsent("Amul Cheese Slices 200g",        "DAIRY-003","8901396031234","Dairy",    175, 12,"Processed cheese slices");
        added += saveIfAbsent("Mother Dairy Paneer 200g",       "DAIRY-004","8901735001234","Dairy",    120,  8,"Fresh cottage cheese");
        added += saveIfAbsent("Britannia Cheese Spread 180g",   "DAIRY-005","8901063541234","Dairy",    155,  3,"Creamy cheese spread");
        added += saveIfAbsent("Amul Taaza Toned Milk 1L",       "DAIRY-006","8901396061234","Dairy",     74, 40,"UHT fresh toned milk");
        added += saveIfAbsent("Amul Fresh Cream 250ml",         "DAIRY-007","8901396071234","Dairy",     68, 18,"25% milk fat cooking cream");
        added += saveIfAbsent("Epigamia Greek Yogurt 90g",      "DAIRY-008","8908005751234","Dairy",     60, 24,"High-protein natural curd");

        // ── Home Care ─────────────────────────────────────
        added += saveIfAbsent("Dettol Handwash 200ml",          "HOME-001","8901396051234","Home Care",  99, 35,"Original antibacterial soap");
        added += saveIfAbsent("Vim Dishwash Gel 250ml",         "HOME-002","8901030961234","Home Care",  65, 28,"Lemon dishwash gel");
        added += saveIfAbsent("Harpic Power Plus 500ml",        "HOME-003","8901030971234","Home Care", 165, 15,"Toilet cleaner");
        added += saveIfAbsent("Surf Excel Matic Liquid 1L",     "HOME-004","8901030991234","Home Care", 240, 22,"Top-load laundry detergent");
        added += saveIfAbsent("Colin Glass Cleaner 500ml",      "HOME-005","8901396111234","Home Care", 109, 26,"Streak-free surface spray");
        added += saveIfAbsent("Lizol Disinfectant 500ml",       "HOME-006","8901396121234","Home Care", 119, 30,"Citrus floor cleaner");

        // ── Bakery ────────────────────────────────────────
        added += saveIfAbsent("Britannia Brown Bread 400g",     "BAK-001","8901063111234","Bakery",     55, 24,"Whole wheat sliced bread");
        added += saveIfAbsent("Harvest Gold Burger Buns 4pk",   "BAK-002","8906001611234","Bakery",     45, 20,"Soft sesame burger buns");
        added += saveIfAbsent("Britannia Toastea Rusk 200g",    "BAK-003","8901063121234","Bakery",     40, 35,"Crispy elaichi milk rusk");
        added += saveIfAbsent("Fresh Butter Croissant 2pk",     "BAK-004","8906001621234","Bakery",     95, 15,"Flaky French-style pastries");
        added += saveIfAbsent("Choco Chip Muffin 2-Pack",       "BAK-005","8906001631234","Bakery",     80, 18,"Soft double chocolate muffins");

        // ── Fruits & Vegetables ───────────────────────────
        added += saveIfAbsent("Fresh Robusta Bananas 1kg",      "PROD-001","8909001001001","Fruits & Veg", 58, 30,"Sweet ripe bananas");
        added += saveIfAbsent("Shimla Royal Apples 1kg",        "PROD-002","8909001001002","Fruits & Veg",180, 20,"Crisp Himalayan apples");
        added += saveIfAbsent("Organic Hybrid Tomatoes 500g",   "PROD-003","8909001001003","Fruits & Veg", 35, 40,"Farm-fresh red tomatoes");
        added += saveIfAbsent("Red Onions 1kg",                 "PROD-004","8909001001004","Fruits & Veg", 48, 50,"Fresh Nasik red onions");
        added += saveIfAbsent("Fresh Potatoes 1kg",             "PROD-005","8909001001005","Fruits & Veg", 40, 45,"Washed cooking potatoes");
        added += saveIfAbsent("Green Capsicum 500g",            "PROD-006","8909001001006","Fruits & Veg", 52, 22,"Crunchy bell peppers");

        if (added > 0) {
            log.info("Seeded {} new products (total catalog: {}).", added, productRepository.count());
        }
    }

    // ── Coupons ───────────────────────────────────────────
    private void seedCoupons() {
        couponIfAbsent("SAVE10",    Coupon.CouponType.PERCENTAGE, 10, 500,  200,  "10% off on orders ≥ ₹500 (max ₹200)");
        couponIfAbsent("FLAT100",   Coupon.CouponType.FLAT,      100,1000, null,  "Flat ₹100 off on orders ≥ ₹1,000");
        couponIfAbsent("FLAT200",   Coupon.CouponType.FLAT,      200,2000, null,  "Flat ₹200 off on orders ≥ ₹2,000");
        couponIfAbsent("FESTIVE20", Coupon.CouponType.PERCENTAGE, 20,2000,  500,  "Festive 20% off ≥ ₹2,000 (max ₹500)");
        couponIfAbsent("NEWUSER50", Coupon.CouponType.FLAT,       50, 200, null,  "₹50 off for new users on orders ≥ ₹200");
        couponIfAbsent("SUPER15",   Coupon.CouponType.PERCENTAGE, 15,1500,  300,  "Super 15% off ≥ ₹1,500 (max ₹300)");
        couponIfAbsent("WELCOME25", Coupon.CouponType.FLAT,       25, 100, null,  "₹25 off on any order ≥ ₹100");
        couponIfAbsent("VIP500",    Coupon.CouponType.FLAT,      500,5000, null,  "Flat ₹500 off on orders ≥ ₹5,000");
    }

    // ── Helpers ───────────────────────────────────────────
    private User user(String username, String pwd, User.UserRole role, String displayName) {
        return User.builder().username(username).password(pwd)
                .role(role).displayName(displayName).active(true).build();
    }

    private int saveIfAbsent(String name, String sku, String barcode, String category,
                             int price, int stock, String desc) {
        if (productRepository.existsBySku(sku)) return 0;
        productRepository.save(Product.builder()
                .name(name).sku(sku).barcode(barcode).category(category)
                .price(new BigDecimal(price)).stock(stock).description(desc).active(true)
                .build());
        return 1;
    }

    private void couponIfAbsent(String code, Coupon.CouponType type, int value,
                                int minOrder, Integer maxDiscount, String desc) {
        if (couponRepository.existsByCodeIgnoreCase(code)) return;
        couponRepository.save(Coupon.builder()
                .code(code).type(type)
                .value(new BigDecimal(value))
                .minimumOrder(new BigDecimal(minOrder))
                .maximumDiscount(maxDiscount != null ? new BigDecimal(maxDiscount) : null)
                .description(desc).active(true)
                .expiryDate(LocalDateTime.now().plusYears(1))
                .build());
    }
}

package com.swiftbill.pos.config;

import com.swiftbill.pos.model.*;
import com.swiftbill.pos.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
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

    // ── Products (115+ items across 9 categories, no Electronics) ──
    private void seedProducts() {
        int deactivated = productRepository.deactivateByCategory("Electronics");
        if (deactivated > 0) {
            log.info("Deactivated {} Electronics items from catalog.", deactivated);
        }

        int added = 0;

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
        added += saveIfAbsent("Tata Sampann Moong Dal 1kg",     "GROC-013","8901272091241","Groceries", 175, 28,"Unpolished yellow moong dal");
        added += saveIfAbsent("Tata Sampann Chana Dal 1kg",     "GROC-014","8901272091258","Groceries", 130, 32,"Split Bengal gram");
        added += saveIfAbsent("Fortune Besan 500g",             "GROC-015","8906001501265","Groceries",  68, 40,"Fine chana gram flour");
        added += saveIfAbsent("Saffola Gold Cooking Oil 1L",    "GROC-016","8901088101234","Groceries", 195, 26,"Blended healthy cooking oil");
        added += saveIfAbsent("Dabur Pure Honey 500g",          "GROC-017","8901207001234","Groceries", 240, 20,"100% pure forest honey");
        added += saveIfAbsent("Kissan Fresh Tomato Ketchup 1kg","GROC-018","8901030921289","Groceries", 145, 34,"Rich tomato ketchup");
        added += saveIfAbsent("Everest Kashmiri Chilli 100g",   "GROC-019","8901786101296","Groceries",  95, 42,"Mild spicy red chilli powder");
        added += saveIfAbsent("India Gate Sona Masoori 5kg",    "GROC-020","8901595101234","Groceries", 385, 24,"Everyday aged white rice");
        added += saveIfAbsent("Quaker Rolled Oats 1kg",         "GROC-021","8901491501234","Groceries", 199, 25,"100% wholegrain breakfast oats");
        added += saveIfAbsent("Kellogg's Corn Flakes 475g",     "GROC-022","8901499001234","Groceries", 195, 20,"Crispy golden breakfast flakes");
        added += saveIfAbsent("Tata Sampann Rajma 1kg",         "GROC-023","8901272091301","Groceries", 168, 25,"Kashmiri red kidney beans");
        added += saveIfAbsent("Tata Sampann Kabuli Chana 1kg",  "GROC-024","8901272091302","Groceries", 178, 28,"Bold white chickpeas");
        added += saveIfAbsent("Aashirvaad Chakki Atta 10kg",    "GROC-025","8901272091303","Groceries", 520, 22,"Family pack whole wheat flour");
        added += saveIfAbsent("Fortune Kachi Ghani Mustard 1L", "GROC-026","8901272091304","Groceries", 185, 30,"Pure cold-pressed mustard oil");
        added += saveIfAbsent("MDH Chana Masala 100g",          "GROC-027","8901272091305","Groceries",  82, 36,"Authentic chickpea spice blend");
        added += saveIfAbsent("Bru Instant Coffee 100g",        "GROC-028","8901272091306","Groceries", 295, 20,"Roasted coffee & chicory blend");
        added += saveIfAbsent("Nutella Hazelnut Spread 350g",   "GROC-029","8901272091307","Groceries", 365, 16,"Creamy cocoa hazelnut spread");
        added += saveIfAbsent("Saffola Masala Oats 500g",       "GROC-030","8901272091308","Groceries", 190, 24,"Classic spiced instant oats");

        // ── Fruits & Vegetables ───────────────────────────
        added += saveIfAbsent("Fresh Robusta Bananas 1kg",      "PROD-001","8909001001001","Fruits & Veg", 58, 30,"Sweet ripe bananas");
        added += saveIfAbsent("Shimla Royal Apples 1kg",        "PROD-002","8909001001002","Fruits & Veg",180, 20,"Crisp Himalayan apples");
        added += saveIfAbsent("Organic Hybrid Tomatoes 500g",   "PROD-003","8909001001003","Fruits & Veg", 35, 40,"Farm-fresh red tomatoes");
        added += saveIfAbsent("Red Onions 1kg",                 "PROD-004","8909001001004","Fruits & Veg", 48, 50,"Fresh Nasik red onions");
        added += saveIfAbsent("Fresh Potatoes 1kg",             "PROD-005","8909001001005","Fruits & Veg", 40, 45,"Washed cooking potatoes");
        added += saveIfAbsent("Green Capsicum 500g",            "PROD-006","8909001001006","Fruits & Veg", 52, 22,"Crunchy bell peppers");
        added += saveIfAbsent("Fresh Baby Spinach 250g",        "PROD-007","8909001001007","Fruits & Veg", 30, 25,"Washed green palak leaves");
        added += saveIfAbsent("Ooty Red Carrots 500g",          "PROD-008","8909001001008","Fruits & Veg", 45, 30,"Sweet crunchy carrots");
        added += saveIfAbsent("Green Cucumber 500g",            "PROD-009","8909001001009","Fruits & Veg", 28, 35,"Cooling salad cucumber");
        added += saveIfAbsent("Fresh Garlic 250g",              "PROD-010","8909001001010","Fruits & Veg", 65, 28,"Aromatic whole garlic bulbs");
        added += saveIfAbsent("Fresh Ginger 250g",              "PROD-011","8909001001011","Fruits & Veg", 55, 28,"Organic fresh ginger root");
        added += saveIfAbsent("Juicy Nagpur Oranges 1kg",       "PROD-012","8909001001012","Fruits & Veg", 95, 24,"Sweet vitamin-C rich oranges");
        added += saveIfAbsent("Fresh Pomegranate 500g",         "PROD-013","8909001001013","Fruits & Veg",110, 18,"Ruby red anar");
        added += saveIfAbsent("Green Seedless Grapes 500g",     "PROD-014","8909001001014","Fruits & Veg", 85, 20,"Sweet Nasik green grapes");
        added += saveIfAbsent("Kiran Watermelon 1pc (~2kg)",    "PROD-015","8909001001015","Fruits & Veg", 75, 16,"Sweet juicy red watermelon");
        added += saveIfAbsent("Fresh Coriander Bunch 100g",     "PROD-016","8909001001016","Fruits & Veg", 18, 35,"Fragrant dhania leaves");
        added += saveIfAbsent("Fresh Cauliflower 1pc",          "PROD-017","8909001001017","Fruits & Veg", 42, 20,"Crisp white gobi head");
        added += saveIfAbsent("Tender Lady Finger 500g",        "PROD-018","8909001001018","Fruits & Veg", 38, 25,"Fresh green bhindi");
        added += saveIfAbsent("Yellow Lemons 6-Pack",           "PROD-019","8909001001019","Fruits & Veg", 30, 40,"Juicy fresh nimbu");
        added += saveIfAbsent("Ripe Papaya 1pc (~1kg)",         "PROD-020","8909001001020","Fruits & Veg", 65, 15,"Sweet tropical papaya");
        added += saveIfAbsent("Fresh Green Broccoli 250g",      "PROD-021","8909001001021","Fruits & Veg", 65, 20,"Crisp tender broccoli florets");
        added += saveIfAbsent("Sweet Corn Cobs 2-Pack",         "PROD-022","8909001001022","Fruits & Veg", 45, 26,"Golden juicy sweet corn");
        added += saveIfAbsent("Fresh Red Beetroot 500g",        "PROD-023","8909001001023","Fruits & Veg", 36, 30,"Earthy farm beetroot");
        added += saveIfAbsent("Fresh Green Chillies 100g",      "PROD-024","8909001001024","Fruits & Veg", 20, 45,"Spicy green hari mirch");
        added += saveIfAbsent("Alphonso Mangoes 1kg",           "PROD-025","8909001001025","Fruits & Veg",320, 14,"Sweet Ratnagiri mangoes");
        added += saveIfAbsent("Fresh Button Mushrooms 200g",    "PROD-026","8909001001026","Fruits & Veg", 58, 22,"Clean white button mushrooms");
        added += saveIfAbsent("Tender Green Coconut 1pc",       "PROD-027","8909001001027","Fruits & Veg", 55, 30,"Chilled sweet coconut water");
        added += saveIfAbsent("Fresh Mahabaleshwar Strawberries 200g","PROD-028","8909001001028","Fruits & Veg",110,16,"Sweet ruby berries");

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
        added += saveIfAbsent("Raw Pressery Tender Coconut 200ml","BEV-012","8908005411234","Beverages", 55, 28,"Natural coconut water");
        added += saveIfAbsent("Real Mixed Fruit Juice 1L",      "BEV-013","8901207041234","Beverages", 115, 22,"9-fruit blend juice");
        added += saveIfAbsent("Thums Up Cola 750ml",            "BEV-014","8901207041241","Beverages",  45, 55,"Strong fizzy cola drink");
        added += saveIfAbsent("Taj Mahal Tea Bags 25pk",        "BEV-015","8901207041242","Beverages", 140, 24,"Rich Assam black tea bags");
        added += saveIfAbsent("B Natural Guava Juice 1L",       "BEV-016","8901207041243","Beverages", 110, 20,"Thick pink guava nectar");
        added += saveIfAbsent("Frooti Mango Drink 1L",          "BEV-017","8901207041244","Beverages",  70, 32,"Refreshing ripe mango drink");
        added += saveIfAbsent("Limca Lemon Lime 750ml",         "BEV-018","8901207041245","Beverages",  45, 40,"Zingy fizzy lime soda");
        added += saveIfAbsent("Lipton Ice Tea Lemon 250g",      "BEV-019","8901207041246","Beverages", 155, 20,"Instant lemon iced tea mix");
        added += saveIfAbsent("Bournvita Health Drink 500g",    "BEV-020","8901207041247","Beverages", 245, 24,"Malted chocolate nutrition mix");
        added += saveIfAbsent("Nescafe Gold Blend 95g",         "BEV-021","8901207041248","Beverages", 545, 12,"Rich freeze-dried arabica coffee");
        added += saveIfAbsent("Monster Energy Ultra 350ml",     "BEV-022","8901207041249","Beverages", 125, 26,"Zero-sugar citrus energy drink");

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
        added += saveIfAbsent("Act II Butter Popcorn 90g",      "SNCK-012","8901512101234","Snacks",    35, 45,"Instant golden butter popcorn");
        added += saveIfAbsent("Haldiram's Khatta Meetha 400g",  "SNCK-013","8906002340999","Snacks",   110, 24,"Sweet & tangy traditional mix");
        added += saveIfAbsent("Lay's India's Magic Masala 50g", "SNCK-014","8906002341001","Snacks",    20, 60,"Spiced Indian masala chips");
        added += saveIfAbsent("Britannia Bourbon 150g",         "SNCK-015","8906002341002","Snacks",    40, 42,"Dark chocolate cream biscuits");
        added += saveIfAbsent("Cadbury 5 Star 40g",             "SNCK-016","8906002341003","Snacks",    25, 50,"Caramel & nougat chocolate bar");

        // ── Stationery ────────────────────────────────────
        added += saveIfAbsent("Classmate Notebook A4 200pg",    "STAT-001","8901233001234","Stationery", 85, 30,"Single-ruled notebook");
        added += saveIfAbsent("Cello Butterflow Pens 10pk",     "STAT-002","8901233011234","Stationery", 65,  5,"Ball-point pens");
        added += saveIfAbsent("Stapler with 1000 Pins",         "STAT-003","8901233021234","Stationery",199, 10,"Medium-duty stapler");
        added += saveIfAbsent("Scotch Tape 24mm x 66m",         "STAT-004","0051131960612","Stationery", 65, 18,"Clear adhesive tape");
        added += saveIfAbsent("Post-it Notes 3x3 100 sheets",   "STAT-005","0051141908501","Stationery",199,  1,"Self-stick notes");
        added += saveIfAbsent("Faber-Castell Colour Pencils 24","STAT-006","4005401128922","Stationery",199, 14,"Premium colour pencils");
        added += saveIfAbsent("JK Copier A4 Paper 500 Sheets",  "STAT-007","8901233091234","Stationery",320, 20,"75 GSM printing paper ream");
        added += saveIfAbsent("Camlin Whiteboard Markers 4pk",  "STAT-008","8901425091234","Stationery",120, 24,"Assorted erasable markers");
        added += saveIfAbsent("Fevicol MR Squeeze Glue 100g",   "STAT-010","8901860011234","Stationery", 55, 30,"All-purpose craft adhesive");
        added += saveIfAbsent("Apsara Platinum Pencils 10pk",   "STAT-011","8901860011241","Stationery", 60, 35,"Extra-dark graphite pencils");
        added += saveIfAbsent("Faber-Castell Highlighters 4pk", "STAT-012","8901860011242","Stationery",110, 22,"Fluorescent chisel highlighters");
        added += saveIfAbsent("Natraj Eraser & Sharpener Set",  "STAT-013","8901860011243","Stationery", 25, 45,"Dust-free eraser & metal sharpener");
        added += saveIfAbsent("Kangaro Paper Punch DP-280",     "STAT-014","8901860011244","Stationery",165, 14,"2-hole office paper punch");
        added += saveIfAbsent("Classmate Asteroid Geometry Box","STAT-015","8901860011245","Stationery",145, 18,"Complete mathematical instruments");
        added += saveIfAbsent("Faber-Castell Scissors 17cm",    "STAT-016","8901860011246","Stationery", 95, 20,"Stainless steel craft scissors");
        added += saveIfAbsent("Spiral Sketchbook A4 100pg",     "STAT-017","8901860011247","Stationery",135, 24,"140 GSM cartridge drawing pad");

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
        added += saveIfAbsent("Nivea Soft Light Cream 200ml",   "CARE-010","4005808761234","Personal Care",280,20,"Vitamin E moisturising cream");
        added += saveIfAbsent("Himalaya Neem Face Wash 150ml",  "CARE-011","8901138501234","Personal Care",185,26,"Purifying herbal face wash");
        added += saveIfAbsent("Vaseline Intensive Lotion 400ml","CARE-012","8901138501241","Personal Care",325,18,"Deep restore cocoa butter lotion");
        added += saveIfAbsent("Pears Pure & Gentle Soap 3-Pack","CARE-013","8901138501242","Personal Care",195,28,"Glycerine mild bathing bar");
        added += saveIfAbsent("Nivea Pearl Beauty Roll-On 50ml","CARE-014","8901138501243","Personal Care",215,22,"48h alcohol-free deodorant");
        added += saveIfAbsent("Clinic Plus Strong Shampoo 340ml","CARE-015","8901138501244","Personal Care",210,28,"Milk protein hair shampoo");
        added += saveIfAbsent("Sensodyne Fresh Mint 150g",      "CARE-016","8901138501245","Personal Care",225,25,"Sensitive teeth toothpaste");
        added += saveIfAbsent("Lakme Sun Expert SPF 50 50ml",   "CARE-017","8901138501246","Personal Care",310,18,"Ultra-matte UV sunscreen lotion");
        added += saveIfAbsent("Oral-B Toothbrush 3-Pack",       "CARE-018","8901138501247","Personal Care",115,32,"Soft criss-cross bristle brushes");
        added += saveIfAbsent("Santoor Sandal Soap 4-Pack",     "CARE-019","8901138501248","Personal Care",150,30,"Sandalwood & turmeric soap");

        // ── Dairy ─────────────────────────────────────────
        added += saveIfAbsent("Amul Dahi 400g",                 "DAIRY-001","8901396021234","Dairy",     55, 25,"Fresh natural yoghurt");
        added += saveIfAbsent("Nestle Slim Milk 1L",            "DAIRY-002","8901058861234","Dairy",     79, 20,"Toned UHT milk");
        added += saveIfAbsent("Amul Cheese Slices 200g",        "DAIRY-003","8901396031234","Dairy",    175, 12,"Processed cheese slices");
        added += saveIfAbsent("Mother Dairy Paneer 200g",       "DAIRY-004","8901735001234","Dairy",    120,  8,"Fresh cottage cheese");
        added += saveIfAbsent("Britannia Cheese Spread 180g",   "DAIRY-005","8901063541234","Dairy",    155,  3,"Creamy cheese spread");
        added += saveIfAbsent("Amul Taaza Toned Milk 1L",       "DAIRY-006","8901396061234","Dairy",     74, 40,"UHT fresh toned milk");
        added += saveIfAbsent("Amul Fresh Cream 250ml",         "DAIRY-007","8901396071234","Dairy",     68, 18,"25% milk fat cooking cream");
        added += saveIfAbsent("Epigamia Greek Yogurt 90g",      "DAIRY-008","8908005751234","Dairy",     60, 24,"High-protein natural curd");
        added += saveIfAbsent("Amul Pure Cow Ghee 500ml",       "DAIRY-009","8901396081235","Dairy",    335, 16,"Rich aromatic desi ghee");
        added += saveIfAbsent("Amul Buttermilk Masala 200ml",   "DAIRY-010","8901396091235","Dairy",     18, 45,"Spiced refreshing chaas");
        added += saveIfAbsent("Amul Masti Buttermilk 1L",       "DAIRY-011","8901396091241","Dairy",     70, 24,"Family pack spiced chaas");
        added += saveIfAbsent("Amul Mozzarella Diced 200g",     "DAIRY-012","8901396091242","Dairy",    145, 16,"Pizza melt mozzarella cheese");
        added += saveIfAbsent("Mother Dairy Mishti Doi 400g",   "DAIRY-013","8901396091243","Dairy",     95, 18,"Traditional sweet Bengali curd");
        added += saveIfAbsent("Amul Gold Full Cream Milk 1L",   "DAIRY-014","8901396091244","Dairy",     82, 36,"Rich creamy full-cream milk");
        added += saveIfAbsent("Amul Whipping Cream 250ml",      "DAIRY-015","8901396091245","Dairy",    110, 16,"Dessert frosting whipping cream");
        added += saveIfAbsent("Britannia Cheddar Block 200g",   "DAIRY-016","8901396091246","Dairy",    195, 14,"Aged natural cheddar block");
        added += saveIfAbsent("Amul Kool Kesar Milk 180ml",     "DAIRY-017","8901396091247","Dairy",     30, 38,"Saffron cardamom milk drink");
        added += saveIfAbsent("Epigamia Strawberry Yogurt 90g", "DAIRY-018","8901396091248","Dairy",     65, 22,"Creamy fruit Greek yogurt");
        added += saveIfAbsent("Milky Mist Malai Paneer 200g",   "DAIRY-019","8901396091249","Dairy",    125, 20,"Soft fresh malai paneer");

        // ── Home Care ─────────────────────────────────────
        added += saveIfAbsent("Dettol Handwash 200ml",          "HOME-001","8901396051234","Home Care",  99, 35,"Original antibacterial soap");
        added += saveIfAbsent("Vim Dishwash Gel 250ml",         "HOME-002","8901030961234","Home Care",  65, 28,"Lemon dishwash gel");
        added += saveIfAbsent("Harpic Power Plus 500ml",        "HOME-003","8901030971234","Home Care", 165, 15,"Toilet cleaner");
        added += saveIfAbsent("Surf Excel Matic Liquid 1L",     "HOME-004","8901030991234","Home Care", 240, 22,"Top-load laundry detergent");
        added += saveIfAbsent("Colin Glass Cleaner 500ml",      "HOME-005","8901396111234","Home Care", 109, 26,"Streak-free surface spray");
        added += saveIfAbsent("Lizol Disinfectant 500ml",       "HOME-006","8901396121234","Home Care", 119, 30,"Citrus floor cleaner");
        added += saveIfAbsent("Comfort Fabric Conditioner 860ml","HOME-007","8901030991299","Home Care", 225, 18,"Morning fresh fabric softener");
        added += saveIfAbsent("Scotch-Brite Scrub Pad 3-Pack",  "HOME-008","8901361011234","Home Care",  75, 40,"Heavy-duty dish scrubbers");
        added += saveIfAbsent("Odonil Room Freshener Block 75g","HOME-009","8901361011241","Home Care",  72, 32,"Jasmine air freshener gel");
        added += saveIfAbsent("Good Knight Gold Flash Refill",  "HOME-010","8901361011242","Home Care",  85, 30,"Liquid mosquito vaporiser refill");
        added += saveIfAbsent("Mortein Mosquito Spray 425ml",   "HOME-011","8901361011243","Home Care", 195, 18,"Fast-knockdown insect spray");
        added += saveIfAbsent("Ariel Matic Top Load 1kg",       "HOME-012","8901361011244","Home Care", 260, 24,"Deep-clean detergent powder");
        added += saveIfAbsent("Pril Tamarind Dishwash 750ml",   "HOME-013","8901361011245","Home Care", 155, 26,"Grease-cutting liquid gel");
        added += saveIfAbsent("Origami Kitchen Towels 2-Pack",  "HOME-014","8901361011246","Home Care", 140, 28,"Absorbent 2-ply paper rolls");
        added += saveIfAbsent("Gala Microfiber Mop Refill",     "HOME-015","8901361011247","Home Care", 220, 15,"Quick-dry spin mop head");

        // ── Bakery ────────────────────────────────────────
        added += saveIfAbsent("Britannia Brown Bread 400g",     "BAK-001","8901063111234","Bakery",     55, 24,"Whole wheat sliced bread");
        added += saveIfAbsent("Harvest Gold Burger Buns 4pk",   "BAK-002","8906001611234","Bakery",     45, 20,"Soft sesame burger buns");
        added += saveIfAbsent("Britannia Toastea Rusk 200g",    "BAK-003","8901063121234","Bakery",     40, 35,"Crispy elaichi milk rusk");
        added += saveIfAbsent("Fresh Butter Croissant 2pk",     "BAK-004","8906001621234","Bakery",     95, 15,"Flaky French-style pastries");
        added += saveIfAbsent("Choco Chip Muffin 2-Pack",       "BAK-005","8906001631234","Bakery",     80, 18,"Soft double chocolate muffins");
        added += saveIfAbsent("Whole Wheat Pizza Base 2pk",     "BAK-006","8906001641234","Bakery",     55, 22,"Fresh thin crust pizza bases");
        added += saveIfAbsent("Garlic Herb Bread Loaf 250g",    "BAK-007","8906001651234","Bakery",     70, 16,"Oven-fresh garlic bread");
        added += saveIfAbsent("Britannia Milk Bread 400g",      "BAK-008","8906001651241","Bakery",     45, 28,"Soft enriched milk bread");
        added += saveIfAbsent("English Oven Ladi Pav 6-Pack",   "BAK-009","8906001651242","Bakery",     38, 25,"Fresh fluffy pav rolls");
        added += saveIfAbsent("Britannia Vanilla Tea Cake 200g","BAK-010","8906001651243","Bakery",     90, 18,"Moist sliced sponge cake");
        added += saveIfAbsent("Multigrain Sourdough Loaf 350g", "BAK-011","8906001651244","Bakery",    130, 12,"Artisan seeded sourdough");
        added += saveIfAbsent("Britannia Fruit Cake 150g",      "BAK-012","8906001651245","Bakery",     60, 24,"Rich tutti-frutti loaf cake");
        added += saveIfAbsent("Fresh Cinnamon Swirl Roll 2pk",  "BAK-013","8906001651246","Bakery",    110, 14,"Warm glazed cinnamon pastries");
        added += saveIfAbsent("Choco Lava Cupcake 2-Pack",      "BAK-014","8906001651247","Bakery",     95, 18,"Gooey dark chocolate cupcakes");
        added += saveIfAbsent("Whole Wheat Breadsticks 150g",   "BAK-015","8906001651248","Bakery",     75, 20,"Crispy oven-baked grissini");
        added += saveIfAbsent("English Oven White Bread 400g",  "BAK-016","8906001651249","Bakery",     45, 30,"Classic soft sandwich slices");
        added += saveIfAbsent("Puff Jeera Khari 200g",          "BAK-017","8906001651250","Bakery",     65, 26,"Flaky cumin tea-time puffs");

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

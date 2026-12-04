package com.swiftbill.pos.config;

import com.swiftbill.pos.model.*;
import com.swiftbill.pos.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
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
        added += saveIfAbsent("Tata Sampann Urad Dal 1kg",      "GROC-031","8910600000001","Groceries", 175, 28,"Split black gram dal");
        added += saveIfAbsent("Tata Sampann Masoor Dal 1kg",    "GROC-032","8910600000002","Groceries", 145, 30,"Red split lentils");
        added += saveIfAbsent("Rajdhani Thick Poha 1kg",        "GROC-033","8910600000003","Groceries",  82, 35,"Flattened rice flakes");
        added += saveIfAbsent("Rajdhani Bombay Rava Suji 1kg",  "GROC-034","8910600000004","Groceries",  76, 36,"Fine semolina grain");
        added += saveIfAbsent("Bambino Roasted Vermicelli 400g","GROC-035","8910600000005","Groceries",  52, 40,"Pre-roasted seviyan");
        added += saveIfAbsent("Borges Extra Virgin Olive 500ml","GROC-036","8910600000006","Groceries", 645, 14,"Cold-pressed Spanish olive oil");
        added += saveIfAbsent("Idhayam Sesame Oil 500ml",       "GROC-037","8910600000007","Groceries", 265, 18,"Pure cold-pressed gingelly oil");
        added += saveIfAbsent("Del Monte Penne Pasta 500g",     "GROC-038","8910600000008","Groceries", 145, 25,"100% durum wheat pasta");
        added += saveIfAbsent("Barilla Spaghetti Pasta 500g",   "GROC-039","8910600000009","Groceries", 235, 20,"Italian classic spaghetti");
        added += saveIfAbsent("Dabur Hommade Tomato Puree 200g","GROC-040","8910600000010","Groceries",  32, 42,"Thick smooth cooking puree");
        added += saveIfAbsent("Ching's Dark Soy Sauce 200g",    "GROC-041","8910600000011","Groceries",  58, 30,"Desi Chinese soy sauce");
        added += saveIfAbsent("Ching's Red Chilli Sauce 200g",  "GROC-042","8910600000012","Groceries",  62, 28,"Spicy stir-fry condiment");
        added += saveIfAbsent("Heinz Apple Cider Vinegar 473ml","GROC-043","8910600000013","Groceries", 315, 16,"Unfiltered raw ACV");
        added += saveIfAbsent("Catch Black Pepper Whole 100g",  "GROC-044","8910600000014","Groceries", 125, 25,"Bold aromatic kali mirch");
        added += saveIfAbsent("Catch Jeera Cumin Seeds 200g",   "GROC-045","8910600000015","Groceries", 145, 28,"Clean whole cumin seeds");
        added += saveIfAbsent("Catch Rai Mustard Seeds 200g",   "GROC-046","8910600000016","Groceries",  52, 35,"Small dark tempering mustard");
        added += saveIfAbsent("Everest Green Cardamom 50g",     "GROC-047","8910600000017","Groceries", 220, 18,"Fragrant whole green elaichi");
        added += saveIfAbsent("Catch Cinnamon Dalchini 50g",    "GROC-048","8910600000018","Groceries",  75, 26,"Sweet aromatic bark sticks");
        added += saveIfAbsent("Farmley Whole Cashews 200g",     "GROC-049","8910600000019","Groceries", 295, 20,"Crunchy W320 kaju pack");
        added += saveIfAbsent("Happilo Seedless Raisins 250g",  "GROC-050","8910600000020","Groceries", 135, 24,"Sweet golden kishmish");
        added += saveIfAbsent("Organic Quinoa Grains 500g",     "GROC-051","8910600000021","Groceries", 195, 20,"High-protein white quinoa");
        added += saveIfAbsent("True Elements Chia Seeds 250g",  "GROC-052","8910600000022","Groceries", 175, 22,"Omega-3 rich raw seeds");
        added += saveIfAbsent("Veeba Classic Mayonnaise 250g",  "GROC-053","8910600000023","Groceries",  99, 28,"Creamy veg sandwich mayo");
        added += saveIfAbsent("Pintola Peanut Butter 350g",     "GROC-054","8910600000024","Groceries", 175, 22,"100% crunchy roasted peanuts");
        added += saveIfAbsent("Sundrop Lite Oil 1L",            "GROC-055","8910600000025","Groceries", 210, 24,"Light vitamin-enriched oil");

        // ── Fruits ────────────────────────────────────────
        added += saveIfAbsent("Fresh Robusta Bananas 1kg",      "PROD-001","8909001001001","Fruits", 58, 30,"Sweet ripe bananas");
        added += saveIfAbsent("Shimla Royal Apples 1kg",        "PROD-002","8909001001002","Fruits",180, 20,"Crisp Himalayan apples");
        added += saveIfAbsent("Juicy Nagpur Oranges 1kg",       "PROD-012","8909001001012","Fruits", 95, 24,"Sweet vitamin-C rich oranges");
        added += saveIfAbsent("Fresh Pomegranate 500g",         "PROD-013","8909001001013","Fruits",110, 18,"Ruby red anar");
        added += saveIfAbsent("Green Seedless Grapes 500g",     "PROD-014","8909001001014","Fruits", 85, 20,"Sweet Nasik green grapes");
        added += saveIfAbsent("Kiran Watermelon 1pc (~2kg)",    "PROD-015","8909001001015","Fruits", 75, 16,"Sweet juicy red watermelon");
        added += saveIfAbsent("Ripe Papaya 1pc (~1kg)",         "PROD-020","8909001001020","Fruits", 65, 15,"Sweet tropical papaya");
        added += saveIfAbsent("Alphonso Mangoes 1kg",           "PROD-025","8909001001025","Fruits",320, 14,"Sweet Ratnagiri mangoes");
        added += saveIfAbsent("Tender Green Coconut 1pc",       "PROD-027","8909001001027","Fruits", 55, 30,"Chilled sweet coconut water");
        added += saveIfAbsent("Fresh Mahabaleshwar Strawberries 200g","PROD-028","8909001001028","Fruits",110,16,"Sweet ruby berries");
        for (String fSku : new String[]{"PROD-001","PROD-002","PROD-012","PROD-013","PROD-014","PROD-015","PROD-020","PROD-025","PROD-027","PROD-028"}) {
            migrateCategory(fSku, "Fruits");
        }
        added += saveIfAbsent("Fresh Green Kiwi 3-Pack",        "FRT-001","8910100000001","Fruits",120, 22,"Tangy Zespri green kiwis");
        added += saveIfAbsent("Fresh Honey Pineapple 1pc",      "FRT-002","8910100000002","Fruits", 85, 18,"Sweet golden queen pineapple");
        added += saveIfAbsent("Washington Red Pears 500g",      "FRT-003","8910100000003","Fruits",160, 16,"Juicy imported crisp pears");
        added += saveIfAbsent("Sweet Lime Mosambi 1kg",         "FRT-004","8910100000004","Fruits", 80, 28,"Fresh juicy citrus mosambi");
        added += saveIfAbsent("Pink Guava Fresh 500g",          "FRT-005","8910100000005","Fruits", 60, 25,"Crisp sweet pink amrood");
        added += saveIfAbsent("Musk Melon Sunmelon 1pc",        "FRT-006","8910100000006","Fruits", 70, 18,"Fragrant sweet kharbuja");
        added += saveIfAbsent("Pink Dragon Fruit 1pc",          "FRT-007","8910100000007","Fruits",115, 15,"Antioxidant-rich pitaya");
        added += saveIfAbsent("Imported Hass Avocado 1pc",      "FRT-008","8910100000008","Fruits",145, 16,"Creamy ripe butter fruit");
        added += saveIfAbsent("Sweet Black Grapes 500g",        "FRT-009","8910100000009","Fruits", 95, 20,"Seedless dark purple grapes");
        added += saveIfAbsent("Fresh Chikoo Sapota 500g",       "FRT-010","8910100000010","Fruits", 55, 24,"Sweet grainy sapodilla");
        added += saveIfAbsent("Custard Apple Sitaphal 500g",    "FRT-011","8910100000011","Fruits", 90, 18,"Creamy sweet sugar apple");
        added += saveIfAbsent("Fresh Red Plums 250g",           "FRT-012","8910100000012","Fruits",110, 18,"Juicy Himalayan aloo bukhara");
        added += saveIfAbsent("Juicy Mountain Peaches 250g",    "FRT-013","8910100000013","Fruits",130, 16,"Velvety sweet ripe peaches");
        added += saveIfAbsent("Fresh Muzaffarpur Lychee 500g",  "FRT-014","8910100000014","Fruits",150, 15,"Sweet floral translucent lychee");
        added += saveIfAbsent("Imported Blueberries 125g",      "FRT-015","8910100000015","Fruits",240, 12,"Plump antioxidant berries");
        added += saveIfAbsent("Fresh Sweet Cherries 200g",      "FRT-016","8910100000016","Fruits",220, 12,"Crimson sweet stem cherries");
        added += saveIfAbsent("Fresh Figs Anjeer 250g",         "FRT-017","8910100000017","Fruits",140, 14,"Honey-sweet orchard figs");
        added += saveIfAbsent("Yelakki Small Bananas 500g",     "FRT-018","8910100000018","Fruits", 62, 32,"Aromatic baby elaichi bananas");
        added += saveIfAbsent("Granny Smith Green Apples 500g", "FRT-019","8910100000019","Fruits",175, 18,"Tart crunchy green apples");
        added += saveIfAbsent("Nagpur Mandarin Kinnow 1kg",     "FRT-020","8910100000020","Fruits", 85, 25,"Easy-peel sweet tangerines");
        added += saveIfAbsent("Red Globe Grapes 500g",          "FRT-021","8910100000021","Fruits",165, 16,"Large crisp ruby grapes");
        added += saveIfAbsent("Fresh Himalayan Apricots 250g",  "FRT-022","8910100000022","Fruits",135, 14,"Golden sweet khubani");
        added += saveIfAbsent("Golden Passion Fruit 250g",      "FRT-023","8910100000023","Fruits",125, 15,"Tangy tropical passion fruit");
        added += saveIfAbsent("Tender Raw Green Mango 500g",    "FRT-024","8910100000024","Fruits", 60, 24,"Crisp tangy kacchi kairi");
        added += saveIfAbsent("Fresh Sweet Mulberries 150g",    "FRT-025","8910100000025","Fruits",115, 14,"Juicy black shahtoot berries");

        // ── Vegetables ────────────────────────────────────
        added += saveIfAbsent("Organic Hybrid Tomatoes 500g",   "PROD-003","8909001001003","Vegetables", 35, 40,"Farm-fresh red tomatoes");
        added += saveIfAbsent("Red Onions 1kg",                 "PROD-004","8909001001004","Vegetables", 48, 50,"Fresh Nasik red onions");
        added += saveIfAbsent("Fresh Potatoes 1kg",             "PROD-005","8909001001005","Vegetables", 40, 45,"Washed cooking potatoes");
        added += saveIfAbsent("Green Capsicum 500g",            "PROD-006","8909001001006","Vegetables", 52, 22,"Crunchy bell peppers");
        added += saveIfAbsent("Fresh Baby Spinach 250g",        "PROD-007","8909001001007","Vegetables", 30, 25,"Washed green palak leaves");
        added += saveIfAbsent("Ooty Red Carrots 500g",          "PROD-008","8909001001008","Vegetables", 45, 30,"Sweet crunchy carrots");
        added += saveIfAbsent("Green Cucumber 500g",            "PROD-009","8909001001009","Vegetables", 28, 35,"Cooling salad cucumber");
        added += saveIfAbsent("Fresh Garlic 250g",              "PROD-010","8909001001010","Vegetables", 65, 28,"Aromatic whole garlic bulbs");
        added += saveIfAbsent("Fresh Ginger 250g",              "PROD-011","8909001001011","Vegetables", 55, 28,"Organic fresh ginger root");
        added += saveIfAbsent("Fresh Coriander Bunch 100g",     "PROD-016","8909001001016","Vegetables", 18, 35,"Fragrant dhania leaves");
        added += saveIfAbsent("Fresh Cauliflower 1pc",          "PROD-017","8909001001017","Vegetables", 42, 20,"Crisp white gobi head");
        added += saveIfAbsent("Tender Lady Finger 500g",        "PROD-018","8909001001018","Vegetables", 38, 25,"Fresh green bhindi");
        added += saveIfAbsent("Yellow Lemons 6-Pack",           "PROD-019","8909001001019","Vegetables", 30, 40,"Juicy fresh nimbu");
        added += saveIfAbsent("Fresh Green Broccoli 250g",      "PROD-021","8909001001021","Vegetables", 65, 20,"Crisp tender broccoli florets");
        added += saveIfAbsent("Sweet Corn Cobs 2-Pack",         "PROD-022","8909001001022","Vegetables", 45, 26,"Golden juicy sweet corn");
        added += saveIfAbsent("Fresh Red Beetroot 500g",        "PROD-023","8909001001023","Vegetables", 36, 30,"Earthy farm beetroot");
        added += saveIfAbsent("Fresh Green Chillies 100g",      "PROD-024","8909001001024","Vegetables", 20, 45,"Spicy green hari mirch");
        added += saveIfAbsent("Fresh Button Mushrooms 200g",    "PROD-026","8909001001026","Vegetables", 58, 22,"Clean white button mushrooms");
        for (String vSku : new String[]{"PROD-003","PROD-004","PROD-005","PROD-006","PROD-007","PROD-008","PROD-009","PROD-010","PROD-011","PROD-016","PROD-017","PROD-018","PROD-019","PROD-021","PROD-022","PROD-023","PROD-024","PROD-026"}) {
            migrateCategory(vSku, "Vegetables");
        }
        added += saveIfAbsent("Fresh Green Cabbage 1pc",        "VEG-001","8910200000001","Vegetables", 38, 28,"Crisp layered patta gobi");
        added += saveIfAbsent("Purple Brinjal Bharta 500g",     "VEG-002","8910200000002","Vegetables", 42, 24,"Glossy round eggplant");
        added += saveIfAbsent("Fresh Bottle Gourd Lauki 1pc",   "VEG-003","8910200000003","Vegetables", 40, 22,"Tender green doodhi");
        added += saveIfAbsent("Fresh Bitter Gourd Karela 500g", "VEG-004","8910200000004","Vegetables", 48, 20,"Rich green karela pods");
        added += saveIfAbsent("Fresh Ridge Gourd Turai 500g",   "VEG-005","8910200000005","Vegetables", 45, 22,"Soft tender ridge gourd");
        added += saveIfAbsent("Crisp French Beans 250g",        "VEG-006","8910200000006","Vegetables", 36, 30,"Snappy green string beans");
        added += saveIfAbsent("Fresh Green Peas Matar 500g",    "VEG-007","8910200000007","Vegetables", 75, 24,"Sweet garden green peas");
        added += saveIfAbsent("White Mooli Radish 500g",        "VEG-008","8910200000008","Vegetables", 32, 26,"Crunchy fresh white radish");
        added += saveIfAbsent("Yellow Pumpkin Kaddu 500g",      "VEG-009","8910200000009","Vegetables", 35, 22,"Sweet ripe orange pumpkin");
        added += saveIfAbsent("Fresh Green Zucchini 250g",      "VEG-010","8910200000010","Vegetables", 65, 18,"Tender exotic courgette");
        added += saveIfAbsent("Sweet Potato Shakarkandi 500g",  "VEG-011","8910200000011","Vegetables", 44, 24,"Naturally sweet tubers");
        added += saveIfAbsent("Spring Onion Bunch 250g",        "VEG-012","8910200000012","Vegetables", 28, 30,"Crisp green scallions");
        added += saveIfAbsent("Fresh Mint Leaves Pudina 100g",  "VEG-013","8910200000013","Vegetables", 20, 35,"Cooling garden mint bunch");
        added += saveIfAbsent("Fresh Curry Leaves Kadi Patta 50g","VEG-014","8910200000014","Vegetables",15,40,"Aromatic south tempering leaves");
        added += saveIfAbsent("Fresh Drumsticks Moringa 250g",  "VEG-015","8910200000015","Vegetables", 42, 22,"Tender green sambar pods");
        added += saveIfAbsent("Fresh Red Bell Pepper 1pc",      "VEG-016","8910200000016","Vegetables", 55, 18,"Sweet crisp red capsicum");
        added += saveIfAbsent("Fresh Yellow Bell Pepper 1pc",   "VEG-017","8910200000017","Vegetables", 55, 18,"Mild sweet yellow capsicum");
        added += saveIfAbsent("Sweet Cherry Tomatoes 200g",     "VEG-018","8910200000018","Vegetables", 72, 20,"Juicy bite-size salad tomatoes");
        added += saveIfAbsent("Baby Potatoes Packed 500g",      "VEG-019","8910200000019","Vegetables", 38, 28,"Smooth dum aloo potatoes");
        added += saveIfAbsent("Crisp Iceberg Lettuce 1pc",      "VEG-020","8910200000020","Vegetables", 68, 16,"Crunchy fresh burger lettuce");
        added += saveIfAbsent("Purple Red Cabbage 1pc",         "VEG-021","8910200000021","Vegetables", 58, 16,"Antioxidant salad red cabbage");
        added += saveIfAbsent("Cluster Beans Gawar Phali 250g", "VEG-022","8910200000022","Vegetables", 35, 22,"Tender crisp gawar beans");
        added += saveIfAbsent("Fresh Ivy Gourd Tindora 500g",   "VEG-023","8910200000023","Vegetables", 46, 24,"Fresh green kundru pods");
        added += saveIfAbsent("Fresh Turnip Shalgam 500g",      "VEG-024","8910200000024","Vegetables", 36, 20,"Tender purple-top turnips");
        added += saveIfAbsent("Fresh Lotus Stem 250g",          "VEG-025","8910200000025","Vegetables", 78, 14,"Crisp nadru kamal kakdi");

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
        added += saveIfAbsent("Schweppes Ginger Ale 300ml",     "BEV-023","8910300000001","Beverages",  60, 28,"Crisp dry ginger fizz");
        added += saveIfAbsent("Perrier Sparkling Water 330ml",  "BEV-024","8910300000002","Beverages", 120, 18,"Natural carbonated spring water");
        added += saveIfAbsent("Paperboat Kokum Drink 200ml",    "BEV-025","8910300000003","Beverages",  30, 36,"Tangy Konkan kokum cooler");
        added += saveIfAbsent("Paperboat Jaljeera 200ml",       "BEV-026","8910300000004","Beverages",  30, 36,"Spiced cumin mint refresher");
        added += saveIfAbsent("Sleepy Owl Cold Brew 250ml",     "BEV-027","8910300000005","Beverages",  95, 20,"Classic ready-to-drink cold coffee");
        added += saveIfAbsent("Starbucks Frappuccino 281ml",    "BEV-028","8910300000006","Beverages", 295, 14,"Creamy mocha bottled coffee");
        added += saveIfAbsent("Sting Energy Berry 250ml",       "BEV-029","8910300000007","Beverages",  20, 50,"Red berry caffeine booster");
        added += saveIfAbsent("Mountain Dew Citrus 750ml",      "BEV-030","8910300000008","Beverages",  45, 42,"Bold citrus fizz drink");
        added += saveIfAbsent("Pepsi Black Zero 330ml Can",     "BEV-031","8910300000009","Beverages",  40, 38,"Maximum taste zero sugar cola");
        added += saveIfAbsent("Maaza Mango Drink 1.2L",         "BEV-032","8910300000010","Beverages",  75, 32,"Rich Alphonso mango juice drink");
        added += saveIfAbsent("Slice Thick Mango 600ml",        "BEV-033","8910300000011","Beverages",  45, 36,"Smooth pulpy mango nectar");
        added += saveIfAbsent("Appy Fizz Sparkling Apple 600ml","BEV-034","8910300000012","Beverages",  40, 38,"Fizzy crisp apple drink");
        added += saveIfAbsent("Real Cranberry Juice 1L",        "BEV-035","8910300000013","Beverages", 145, 18,"Antioxidant tart berry juice");
        added += saveIfAbsent("Real Pomegranate Juice 1L",      "BEV-036","8910300000014","Beverages", 155, 18,"Pure ruby anar fruit juice");
        added += saveIfAbsent("Twinings Earl Grey Tea 25pk",    "BEV-037","8910300000015","Beverages", 285, 16,"Bergamot fragrant black tea");
        added += saveIfAbsent("Organic India Tulsi Tea 25pk",   "BEV-038","8910300000016","Beverages", 185, 22,"Herbal stress-relieving green tea");
        added += saveIfAbsent("Red Label Natural Care 500g",    "BEV-039","8910300000017","Beverages", 290, 24,"Ayurvedic spice-infused chai");
        added += saveIfAbsent("Tata Tea Gold 500g",             "BEV-040","8910300000018","Beverages", 265, 25,"Rich long-leaf Assam tea");
        added += saveIfAbsent("Epigamia Almond Milk 1L",        "BEV-041","8910300000019","Beverages", 245, 15,"Unsweetened plant-based milk");
        added += saveIfAbsent("Raw Pressery Sugarcane 250ml",   "BEV-042","8910300000020","Beverages",  65, 24,"Cold-pressed fresh ganna juice");
        added += saveIfAbsent("Horlicks Classic Malt 500g",     "BEV-043","8910300000021","Beverages", 265, 20,"Malted milk health nutrition");
        added += saveIfAbsent("Boost Energy Chocolate 500g",    "BEV-044","8910300000022","Beverages", 255, 22,"Stamina chocolate energy powder");
        added += saveIfAbsent("Hershey's Choco Milkshake 180ml","BEV-045","8910300000023","Beverages",  40, 34,"Rich cocoa chilled milkshake");
        added += saveIfAbsent("Cavin's Strawberry Shake 180ml", "BEV-046","8910300000024","Beverages",  35, 32,"Creamy berry dairy milkshake");
        added += saveIfAbsent("Ocean Peach Fruit Water 500ml",  "BEV-047","8910300000025","Beverages",  60, 26,"Vitamin B infused peach water");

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
        added += saveIfAbsent("Doritos Nacho Cheese 82g",       "SNCK-017","8910900000001","Snacks",    50, 38,"Bold crunchy nacho triangles");
        added += saveIfAbsent("Too Yumm Baked Multigrain 55g",  "SNCK-018","8910900000002","Snacks",    30, 35,"Roasted spicy healthy chips");
        added += saveIfAbsent("Haldiram's Aloo Bhujia 400g",    "SNCK-019","8910900000003","Snacks",   115, 28,"Tangy mint potato sev");
        added += saveIfAbsent("Bikaji Bikaneri Bhujia 400g",    "SNCK-020","8910900000004","Snacks",   120, 24,"Authentic crispy moth bean sev");
        added += saveIfAbsent("Farmley Peri Peri Makhana 65g",  "SNCK-021","8910900000005","Snacks",   115, 22,"Roasted lotus seeds snack");
        added += saveIfAbsent("Happilo Superfood Trail Mix 200g","SNCK-022","8910900000006","Snacks",  245, 18,"Roasted nuts & dried berries");
        added += saveIfAbsent("Parle-G Gold Biscuits 250g",     "SNCK-023","8910900000007","Snacks",    40, 48,"Classic glucose tea biscuits");
        added += saveIfAbsent("Britannia NutriChoice Oats 150g","SNCK-024","8910900000008","Snacks",    55, 34,"High-fibre digestive cookies");
        added += saveIfAbsent("Sunfeast Dark Fantasy 150g",     "SNCK-025","8910900000009","Snacks",    85, 30,"Molten choco-filled cookies");
        added += saveIfAbsent("Pickwick Strawberry Wafers 150g","SNCK-026","8910900000010","Snacks",    65, 28,"Crispy layered cream wafers");
        added += saveIfAbsent("Alpenliebe Juzt Jelly 140g",     "SNCK-027","8910900000011","Snacks",    55, 36,"Fruity sugar-dusted jelly bears");
        added += saveIfAbsent("Mentos Mint Rolls 3-Pack",       "SNCK-028","8910900000012","Snacks",    30, 45,"Chewy refreshing mint dragees");
        added += saveIfAbsent("Yoga Bar Protein Crunch 50g",    "SNCK-029","8910900000013","Snacks",    65, 26,"20g protein dark almond bar");
        added += saveIfAbsent("RiteBite Max Protein Choco 50g", "SNCK-030","8910900000014","Snacks",    60, 24,"No-added-sugar energy bar");
        added += saveIfAbsent("Haldiram's Salted Peanuts 200g", "SNCK-031","8910900000015","Snacks",    65, 32,"Crunchy roasted peanuts pack");
        added += saveIfAbsent("Haldiram's Moong Dal 200g",      "SNCK-032","8910900000016","Snacks",    60, 34,"Light crispy salted lentils");
        added += saveIfAbsent("Snyder's Mini Pretzels 100g",     "SNCK-033","8910900000017","Snacks",   145, 16,"Oven-baked salted pretzels");
        added += saveIfAbsent("Lindt 70% Dark Chocolate 100g",  "SNCK-034","8910900000018","Snacks",   425, 14,"Swiss smooth dark cocoa bar");
        added += saveIfAbsent("Toblerone Milk Chocolate 100g",  "SNCK-035","8910900000019","Snacks",   225, 18,"Honey & almond nougat bar");
        added += saveIfAbsent("Parle Monaco Crackers 200g",     "SNCK-036","8910900000020","Snacks",    42, 40,"Light crispy salted crackers");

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
        added += saveIfAbsent("Natraj 30cm Plastic Ruler",      "STAT-018","8911000000001","Stationery", 20, 40,"Crystal clear cm/inch scale");
        added += saveIfAbsent("Kangaro Binder Clips 19mm 12pk", "STAT-019","8911000000002","Stationery", 45, 32,"Black metal foldback clips");
        added += saveIfAbsent("Post-it Index Flags 5-Color",    "STAT-020","8911000000003","Stationery", 95, 26,"Writable page marker tabs");
        added += saveIfAbsent("Solo A4 Clear Folders 5-Pack",   "STAT-021","8911000000004","Stationery",125, 24,"Button-closure document sleeves");
        added += saveIfAbsent("Kraft Paper Envelopes A4 20pk",  "STAT-022","8911000000005","Stationery", 85, 28,"Thick brown office mailers");
        added += saveIfAbsent("Magnetic Whiteboard Duster",     "STAT-023","8911000000006","Stationery", 65, 22,"Soft felt magnetic board eraser");
        added += saveIfAbsent("Dustless White Chalk 25-Pack",   "STAT-024","8911000000007","Stationery", 40, 30,"Smooth low-dust classroom chalk");
        added += saveIfAbsent("Parker Quink Blue Ink 30ml",     "STAT-025","8911000000008","Stationery", 95, 18,"Smooth washable fountain ink");
        added += saveIfAbsent("Parker Vector Fountain Pen",     "STAT-026","8911000000009","Stationery",395, 12,"Classic stainless nib pen");
        added += saveIfAbsent("Kores Correction Tape 5mm",      "STAT-027","8911000000010","Stationery", 60, 26,"Instant dry whiteout roller");
        added += saveIfAbsent("Factor Notes Hardbound Diary A5","STAT-028","8911000000011","Stationery",220, 18,"Ruled leatherette daily journal");
        added += saveIfAbsent("Faber-Castell Sketch Pens 15pk", "STAT-029","8911000000012","Stationery", 95, 24,"Bright washable connector pens");
        added += saveIfAbsent("Camel Paint Brushes 7-Pack",     "STAT-030","8911000000013","Stationery",145, 18,"Assorted synthetic art brushes");
        added += saveIfAbsent("Camlin Watercolour Cakes 12pk",  "STAT-031","8911000000014","Stationery", 75, 24,"Vibrant student paint palette");
        added += saveIfAbsent("Play-Doh Clay Tubs 4-Pack",      "STAT-032","8911000000015","Stationery",199, 16,"Non-toxic colorful modeling clay");
        added += saveIfAbsent("Cello Desk Tape Dispenser",      "STAT-033","8911000000016","Stationery",140, 15,"Weighted non-slip cutter base");
        added += saveIfAbsent("Pilot V5 Liquid Ink Pen 2pk",    "STAT-034","8911000000017","Stationery",150, 24,"0.5mm needle-point rollerball");
        added += saveIfAbsent("Uni-ball Eye Micro Black 2pk",   "STAT-035","8911000000018","Stationery",140, 22,"Waterproof fade-proof ink pen");
        added += saveIfAbsent("Classmate Long Register 300pg",  "STAT-036","8911000000019","Stationery",115, 26,"Extra-tall ruled college register");
        added += saveIfAbsent("3M Sticky Cube 400 Sheets",      "STAT-037","8911000000020","Stationery",165, 18,"Neon multi-color memo cube");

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
        added += saveIfAbsent("Fogg Marco Body Spray 150ml",    "CARE-020","8910800000001","Personal Care",235,24,"Long-lasting no-gas perfume");
        added += saveIfAbsent("Nivea Original Lip Balm 4.8g",   "CARE-021","8910800000002","Personal Care",145,28,"24h shea butter lip care");
        added += saveIfAbsent("Cetaphil Gentle Cleanser 125ml", "CARE-022","8910800000003","Personal Care",355,16,"Dermatologist mild face cleanser");
        added += saveIfAbsent("Indulekha Bringha Oil 100ml",    "CARE-023","8910800000004","Personal Care",395,14,"Ayurvedic bhringraj hair oil");
        added += saveIfAbsent("Tresemme Keratin Conditioner 190ml","CARE-024","8910800000005","Personal Care",245,20,"Frizz-control smooth conditioner");
        added += saveIfAbsent("Minimalist Vitamin C Serum 30ml","CARE-025","8910800000006","Personal Care",665,12,"10% brightening facial serum");
        added += saveIfAbsent("Fiama Peach Shower Gel 250ml",   "CARE-026","8910800000007","Personal Care",199,22,"Avocado & peach body wash");
        added += saveIfAbsent("Dove Exfoliating Scrub 298g",    "CARE-027","8910800000008","Personal Care",599,12,"Pomegranate & shea body polish");
        added += saveIfAbsent("Johnson's Cotton Buds 200-Pack", "CARE-028","8910800000009","Personal Care", 95,30,"100% pure soft cotton swabs");
        added += saveIfAbsent("Kara Refreshing Wet Wipes 30pk", "CARE-029","8910800000010","Personal Care", 85,32,"Aloe & cucumber cleansing wipes");
        added += saveIfAbsent("Vaseline Hand & Nail Cream 75ml","CARE-030","8910800000011","Personal Care",165,24,"Non-greasy moisturizing hand cream");
        added += saveIfAbsent("Neutrogena Ultra Sheer SPF50 88ml","CARE-031","8910800000012","Personal Care",599,14,"Dry-touch broad spectrum sunblock");
        added += saveIfAbsent("Gillette Shave Foam 196g",       "CARE-032","8910800000013","Personal Care",225,20,"Rich lather classic shaving foam");
        added += saveIfAbsent("Garnier Micellar Water 125ml",   "CARE-033","8910800000014","Personal Care",225,20,"Gentle no-rinse makeup cleanser");
        added += saveIfAbsent("Himalaya Cocoa Lip Balm 4.5g",   "CARE-034","8910800000015","Personal Care",155,26,"Intensive cocoa butter lip balm");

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
        added += saveIfAbsent("Amul Lactose Free Milk 250ml",   "DAIRY-020","8910500000001","Dairy",     35, 28,"Easy-digest lactose-free milk");
        added += saveIfAbsent("Mother Dairy Toned Milk 500ml",  "DAIRY-021","8910500000002","Dairy",     29, 40,"Fresh daily polypack toned milk");
        added += saveIfAbsent("Nandini Shubham Milk 1L",        "DAIRY-022","8910500000003","Dairy",     62, 35,"Rich homogenized standardised milk");
        added += saveIfAbsent("Amul Unsalted Butter 200g",      "DAIRY-023","8910500000004","Dairy",    125, 20,"Baking unsalted white butter");
        added += saveIfAbsent("Amul Garlic Herbs Butter 100g",  "DAIRY-024","8910500000005","Dairy",     62, 24,"Savory toasted garlic herb spread");
        added += saveIfAbsent("Amul Cheese Block 400g",         "DAIRY-025","8910500000006","Dairy",    285, 16,"Family pack processed cheddar");
        added += saveIfAbsent("Go Cheese Cubes 200g",           "DAIRY-026","8910500000007","Dairy",    138, 22,"Ready-to-eat salted cheese cubes");
        added += saveIfAbsent("Dlecta Cream Cheese 150g",       "DAIRY-027","8910500000008","Dairy",    185, 14,"Rich bagel & cheesecake spread");
        added += saveIfAbsent("Kraft Parmesan Grated 85g",      "DAIRY-028","8910500000009","Dairy",    295, 12,"Italian aged pasta topping cheese");
        added += saveIfAbsent("Amul Mango Lassi 200ml",         "DAIRY-029","8910500000010","Dairy",     25, 36,"Chilled sweet mango yogurt drink");
        added += saveIfAbsent("Mother Dairy Tadka Chaas 200ml", "DAIRY-030","8910500000011","Dairy",     18, 40,"Roasted jeera spiced buttermilk");
        added += saveIfAbsent("Amul Rajbhog Shrikhand 200g",    "DAIRY-031","8910500000012","Dairy",     75, 20,"Saffron almond sweet dessert curd");
        added += saveIfAbsent("Amul Kesar Elaichi Shrikhand 200g","DAIRY-032","8910500000013","Dairy",   75, 20,"Cardamom saffron shrikhand");
        added += saveIfAbsent("Milky Mist Curd Tub 400g",       "DAIRY-033","8910500000014","Dairy",     58, 26,"Thick creamy probiotic dahi");
        added += saveIfAbsent("Danone Mango Yogurt 90g",        "DAIRY-034","8910500000015","Dairy",     40, 28,"Smooth tropical fruit cup");
        added += saveIfAbsent("Nestle Milkmaid 380g",           "DAIRY-035","8910500000016","Dairy",    144, 24,"Sweetened condensed milk tin");
        added += saveIfAbsent("Amul Mithai Mate 400g",          "DAIRY-036","8910500000017","Dairy",    136, 22,"Rich dessert condensed milk");
        added += saveIfAbsent("Amul Vanilla Magic Tub 750ml",   "DAIRY-037","8910500000018","Dairy",    165, 18,"Real milk vanilla ice cream");
        added += saveIfAbsent("Amul Choco Brownie Tub 750ml",   "DAIRY-038","8910500000019","Dairy",    210, 16,"Rich fudge brownie ice cream");
        added += saveIfAbsent("Amul Punjabi Kulfi 60ml",        "DAIRY-039","8910500000020","Dairy",     25, 35,"Traditional malai pista kulfi");
        added += saveIfAbsent("Gowardhan Cow Ghee 200ml",       "DAIRY-040","8910500000021","Dairy",    145, 20,"Pure granular golden cow ghee");
        added += saveIfAbsent("Epigamia Mango Yogurt 90g",      "DAIRY-041","8910500000022","Dairy",     65, 22,"High-protein Alphonso Greek curd");
        added += saveIfAbsent("Amul Kool Rose Shake 180ml",     "DAIRY-042","8910500000023","Dairy",     30, 32,"Refreshing rose-flavoured milk");
        added += saveIfAbsent("Milky Mist Salted Butter 500g",  "DAIRY-043","8910500000024","Dairy",    275, 16,"Creamy pasteurized table butter");
        added += saveIfAbsent("Amul Gouda Cheese Wedge 200g",   "DAIRY-044","8910500000025","Dairy",    215, 14,"Smooth semi-hard Dutch cheese");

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
        added += saveIfAbsent("Gala No Dust Soft Broom",        "HOME-016","8910700000001","Home Care", 195, 20,"Long-lasting synthetic grass jhadu");
        added += saveIfAbsent("Gala Dustpan & Brush Set",       "HOME-017","8910700000002","Home Care", 145, 22,"Snap-fit rubber lip dustpan");
        added += saveIfAbsent("Scotch-Brite Toilet Brush",      "HOME-018","8910700000003","Home Care", 215, 16,"Curved bristle brush with stand");
        added += saveIfAbsent("Cello Bucket 20L & Mug Set",     "HOME-019","8910700000004","Home Care", 340, 14,"Heavy-duty bathroom utility set");
        added += saveIfAbsent("Scotch-Brite Microfiber 3pk",    "HOME-020","8910700000005","Home Care", 199, 24,"Lint-free glass & kitchen cloths");
        added += saveIfAbsent("Rin Detergent Bar 250g 4-Pack",  "HOME-021","8910700000006","Home Care",  96, 35,"Brightening laundry soap bars");
        added += saveIfAbsent("Surf Excel 3-in-1 Pods 18pc",    "HOME-022","8910700000007","Home Care", 340, 18,"Pre-measured matic wash capsules");
        added += saveIfAbsent("Vanish Oxi Stain Remover 400ml", "HOME-023","8910700000008","Home Care", 165, 22,"Tough grease & ink remover");
        added += saveIfAbsent("Godrej Aer Musk Room Spray",     "HOME-024","8910700000009","Home Care", 175, 24,"Cool surf fragrance mist 220ml");
        added += saveIfAbsent("Domex Floor Cleaner 500ml",      "HOME-025","8910700000010","Home Care", 115, 28,"Pine germ-kill disinfectant liquid");
        added += saveIfAbsent("Clorox Liquid Bleach 500ml",     "HOME-026","8910700000011","Home Care", 145, 20,"Whitening & disinfecting bleach");
        added += saveIfAbsent("Kiwi Drain Cleaner Powder 3pk",  "HOME-027","8910700000012","Home Care", 120, 26,"Fast sink & pipe unclogger");
        added += saveIfAbsent("Scotch-Brite Heavy Sponge 3pk",  "HOME-028","8910700000013","Home Care",  85, 32,"Foam + scourer utensil sponges");
        added += saveIfAbsent("Odonil Lavender Zipper 10g",     "HOME-029","8910700000014","Home Care",  45, 38,"Wardrobe & bathroom scent pouch");
        added += saveIfAbsent("Dettol Sanitizer Spray 225ml",   "HOME-030","8910700000015","Home Care", 159, 25,"99.9% surface disinfection mist");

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
        added += saveIfAbsent("Fresh French Baguette 250g",     "BAK-018","8910400000001","Bakery",     85, 16,"Crusty artisan French loaf");
        added += saveIfAbsent("Herb & Olive Focaccia 220g",     "BAK-019","8910400000002","Bakery",    115, 14,"Rosemary sea-salt Italian bread");
        added += saveIfAbsent("Sesame New York Bagel 2pk",      "BAK-020","8910400000003","Bakery",     90, 18,"Chewy toasted sesame bagels");
        added += saveIfAbsent("Belgian Choco Donut 2-Pack",     "BAK-021","8910400000004","Bakery",    110, 20,"Glazed dark chocolate rings");
        added += saveIfAbsent("Strawberry Glaze Donut 2pk",     "BAK-022","8910400000005","Bakery",    105, 18,"Pink frosted sprinkles donuts");
        added += saveIfAbsent("Walnut Fudge Brownie 120g",      "BAK-023","8910400000006","Bakery",    135, 16,"Dense rich choco-walnut slab");
        added += saveIfAbsent("Crispy Masala Puff Patty 2pk",   "BAK-024","8910400000007","Bakery",     70, 24,"Spiced potato flaky veg puffs");
        added += saveIfAbsent("Cream Cheese Danish 2-Pack",     "BAK-025","8910400000008","Bakery",    125, 14,"Laminated sweet pastry swirls");
        added += saveIfAbsent("Blueberry Cheesecake 140g",      "BAK-026","8910400000009","Bakery",    175, 12,"Creamy chilled bakery slice");
        added += saveIfAbsent("Almond Honey Oat Cookies 150g",  "BAK-027","8910400000010","Bakery",     95, 22,"Wholesome crisp bakery cookies");
        added += saveIfAbsent("Britannia Choco Marble Cake 150g","BAK-028","8910400000011","Bakery",    65, 24,"Swirled vanilla & cocoa slice");
        added += saveIfAbsent("Harvest Gold Brown Bread 450g",  "BAK-029","8910400000012","Bakery",     52, 28,"Jumbo soft brown bread");
        added += saveIfAbsent("English Oven Whole Wheat 400g",  "BAK-030","8910400000013","Bakery",     58, 26,"Zero-maida atta bread slices");
        added += saveIfAbsent("Soft Hot Dog Rolls 4-Pack",      "BAK-031","8910400000014","Bakery",     48, 20,"Fluffy long sub & hotdog buns");
        added += saveIfAbsent("Whole Wheat Pita Bread 4-Pack",  "BAK-032","8910400000015","Bakery",     75, 22,"Pocket pita breads for wraps");
        added += saveIfAbsent("Flour Tortilla Wraps 6-Pack",    "BAK-033","8910400000016","Bakery",    120, 20,"Soft large taco & roll wraps");
        added += saveIfAbsent("Crispy Garlic Croutons 120g",    "BAK-034","8910400000017","Bakery",     65, 24,"Toasted herb soup & salad cubes");
        added += saveIfAbsent("Butter Shortbread Pack 150g",    "BAK-035","8910400000018","Bakery",    110, 18,"Pure butter crumbly biscuits");
        added += saveIfAbsent("Lemon Drizzle Loaf Cake 200g",   "BAK-036","8910400000019","Bakery",    115, 16,"Zesty glazed citrus tea cake");
        added += saveIfAbsent("Fresh Blueberry Muffin 2-Pack",  "BAK-037","8910400000020","Bakery",     95, 18,"Soft berry-burst bakery muffins");
        added += saveIfAbsent("Banana Walnut Tea Cake 200g",    "BAK-038","8910400000021","Bakery",    125, 16,"Moist spiced banana walnut loaf");
        added += saveIfAbsent("Baked Cheddar Cheese Straws 120g","BAK-039","8910400000022","Bakery",    85, 20,"Crispy twisted puff cheese sticks");
        added += saveIfAbsent("Sweet Coconut Macaroons 150g",   "BAK-040","8910400000023","Bakery",    115, 18,"Chewy golden coconut cookies");
        added += saveIfAbsent("Raisin Cinnamon Bread 350g",     "BAK-041","8910400000024","Bakery",     95, 16,"Swirled sweet breakfast bread");
        added += saveIfAbsent("Classic Apple Pie Slice 150g",   "BAK-042","8910400000025","Bakery",    130, 14,"Spiced apple lattice crust pie");

        if (added > 0) {
            log.info("Seeded {} new products (total catalog: {}).", added, productRepository.count());
        }

        int linkedImages = 0;
        for (Product p : productRepository.findAllByActiveTrue()) {
            if (p.getSku() != null && (p.getImageUrl() == null || p.getImageUrl().isBlank())) {
                String relPath = "/images/products/" + p.getSku() + ".jpg";
                if (new ClassPathResource("static" + relPath).exists()) {
                    p.setImageUrl(relPath);
                    productRepository.save(p);
                    linkedImages++;
                }
            }
        }
        if (linkedImages > 0) {
            log.info("Linked original product images for {} existing items.", linkedImages);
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

    private void migrateCategory(String sku, String newCategory) {
        productRepository.findBySkuAndActiveTrue(sku).ifPresent(p -> {
            if (!newCategory.equals(p.getCategory())) {
                p.setCategory(newCategory);
                productRepository.save(p);
            }
        });
    }

    private int saveIfAbsent(String name, String sku, String barcode, String category,
                             int price, int stock, String desc) {
        if (productRepository.existsBySku(sku)) return 0;
        String imgPath = "/images/products/" + sku + ".jpg";
        String imageUrl = new ClassPathResource("static" + imgPath).exists() ? imgPath : null;
        productRepository.save(Product.builder()
                .name(name).sku(sku).barcode(barcode).category(category)
                .price(new BigDecimal(price)).stock(stock).description(desc)
                .imageUrl(imageUrl).active(true)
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

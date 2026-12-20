
package com.example.backend;

import com.example.backend.item.*;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.example.backend.combination.CombinationService;
import com.example.backend.combination.dto.CombinationRequest;
import java.util.Arrays;
import java.util.Set;
import com.example.backend.friend.Friendship;
import com.example.backend.friend.FriendshipRepository;
import com.example.backend.friend.FriendshipStatus;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Profile;
/**
 * Initialisiert Beispieldaten für lokale Tests und Demonstrationen.
 * Wird nur mit dem Profil "testdata" ausgeführt und erstellt Benutzer,
 * Kleidungsstücke, Kombinationen und Freundschaften.
 */
@Component
@Profile("testdata")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;
    private final CombinationService combinationService; // NEU
    private final FriendshipRepository friendshipRepository;

    // Festes Passwort für das lokale Testkonto
    private final String testPassword = "Test12345";

    /**
     * Erstellt den Initializer mit den benötigten Repositories und Services.
     *
     * @param userRepository Repository für Benutzer
     * @param itemRepository Repository für Kleidungsstücke
     * @param passwordEncoder Zum Verschlüsseln der Testpasswörter
     * @param combinationService Service zum Erstellen von Kombinationen
     * @param friendshipRepository Repository für Freundschaften
     */
    public DataInitializer(
                UserRepository userRepository,
                ItemRepository itemRepository,
                PasswordEncoder passwordEncoder,
                CombinationService combinationService,
                FriendshipRepository friendshipRepository) {

        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.passwordEncoder = passwordEncoder;
        this.combinationService = combinationService;
        this.friendshipRepository = friendshipRepository;
        }
    /** Erstellt eine Testkombination aus vorhandenen Kleidungsstücken. */
    private void createTestCombination(
            User user, String name, String... itemNames) {

        List<Item> userItems = itemRepository.findByOwnerId(user.getId());

        // Ermittelt die tatsächlichen IDs anhand der Kleidungsstücknamen
        List<Long> itemIds = Arrays.stream(itemNames)
                .map(itemName -> userItems.stream()
                        .filter(item -> item.getName().equals(itemName))
                        .findFirst()
                        .orElseThrow()
                        .getId())
                .toList();

        // Verhindert Duplikate bei erneutem Backend-Start
        boolean exists = combinationService.getCombinationsByUser(user.getId())
                .stream()
                .anyMatch(existing ->
                        Set.copyOf(existing.itemIds()).equals(Set.copyOf(itemIds))
                );

        if (!exists) {
            combinationService.createCombination(
                    new CombinationRequest(name, null, null, null, itemIds),
                    user.getId()
            );
        }
    }
    private User createDemoUser(String name, String email) {

        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                        User user = new User();
                        user.setUsername(name);
                        user.setEmail(email);
                        user.setPassword(
                        passwordEncoder.encode("ModeApp2026!")
                        );

                        return userRepository.save(user);
                });
        }
        private void attachArchiveImage(Item item, String filename) {

                String path = "static/images/items/women fashion/" + filename;

                try {
                        ClassPathResource resource = new ClassPathResource(path);

                        byte[] image = resource.getInputStream().readAllBytes();

                        String lower = filename.toLowerCase();

                        String contentType;

                        if (lower.endsWith(".png")) {
                        contentType = "image/png";
                        } else if (lower.endsWith(".webp")) {
                        contentType = "image/webp";
                        } else {
                        contentType = "image/jpeg";
                        }

                        item.setImage(image);
                        item.setImageContentType(contentType);

                } catch (IOException e) {
                        throw new IllegalStateException(
                        "Archivbild nicht gefunden: " + path,
                        e
                        );
                }
        }
        private void createArchiveItem(
                User user,
                String filename,
                Occasion occasion) {

                String legacyName = filename.replaceFirst("\\.[^.]+$", "");
                String itemName = germanItemName(filename);
                String description = germanItemDescription(filename, itemName, occasion);
                BigDecimal price = archiveItemPrice(filename);
                byte[] archiveImage = readArchiveImage(filename);

                // Ein Bild/Kleidungsstück darf nur einem Demo-Nutzer gehören.
                // Falls es bereits einem anderen Nutzer zugeordnet ist, wird es
                // diesem Nutzer nicht zusätzlich zugewiesen.
                Item assignedToAnotherUser = itemRepository.findAll().stream()
                        .filter(existing -> existing.getImage() != null
                                && Arrays.equals(existing.getImage(), archiveImage))
                        .filter(existing -> existing.getOwner() != null
                                && !existing.getOwner().getId().equals(user.getId()))
                        .findFirst()
                        .orElse(null);

                if (assignedToAnotherUser != null) {
                        System.out.println("Archivbild bereits vergeben, übersprungen: " + filename);
                        return;
                }

                // Bereits angelegte Items anhand ihres alten Dateinamens oder
                // ihres Bildinhalts wiederfinden. Dadurch werden vorhandene
                // Demo-Items aktualisiert statt bei jedem Start dupliziert.
                List<Item> userItems = itemRepository.findByOwnerId(user.getId());
                Item item = userItems.stream()
                        .filter(existing ->
                                existing.getName().equals(legacyName)
                                || (existing.getImage() != null
                                    && Arrays.equals(existing.getImage(), archiveImage)))
                        .findFirst()
                        .orElse(null);

                if (item == null) {
                        item = new Item();
                        item.setOwner(user);
                        item.setBorrowed(false);
                        item.setSeason(Season.ALL_SEASONS);
                }

                item.setName(itemName);
                item.setDescription(description);
                item.setPrice(price);
                item.setOccasion(occasion);
                item.setImage(archiveImage);

                String lower = filename.toLowerCase(java.util.Locale.ROOT);

                if (lower.contains("jacket")
                        || lower.contains("blazer")
                        || lower.contains("sweater")
                        || lower.contains("top")
                        || lower.contains("trousers")) {

                        item.setCategory(Category.TOP);
                        item.setSubCategory(SubCategory.TOP);

                } else {
                        item.setCategory(Category.FULL_BODY);
                        item.setSubCategory(SubCategory.DRESS);
                }

                String contentType;
                if (lower.endsWith(".png")) {
                        contentType = "image/png";
                } else if (lower.endsWith(".webp")) {
                        contentType = "image/webp";
                } else {
                        contentType = "image/jpeg";
                }
                item.setImageContentType(contentType);

                itemRepository.save(item);
        }

        private byte[] readArchiveImage(String filename) {
                String path = "static/images/items/women fashion/" + filename;
                try {
                        ClassPathResource resource = new ClassPathResource(path);
                        return resource.getInputStream().readAllBytes();
                } catch (IOException e) {
                        throw new IllegalStateException(
                                "Archivbild nicht gefunden: " + path, e);
                }
        }

        /** Deutsche Hauptbezeichnung ohne Farbangaben. */
        private String germanItemName(String filename) {
                String value = filename.toLowerCase(java.util.Locale.ROOT);
                String base;

                if (value.contains("anarkali")) base = "Anarkali-Kleid";
                else if (value.contains("saree") || value.contains("sari")) base = "Sari";
                else if (value.contains("salwar") || value.contains("kameez")) base = "Salwar-Kameez";
                else if (value.contains("jumpsuit")) base = "Jumpsuit";
                else if (value.contains("blazer")) base = "Blazer";
                else if (value.contains("suit")) base = "Hosenanzug";
                else if (value.contains("jacket")) base = "Jacke";
                else if (value.contains("coat")) base = "Mantel";
                else if (value.contains("trousers") || value.contains("pants")) base = "Hose";
                else if (value.contains("skirt")) base = "Rock";
                else if (value.contains("bustier")) base = "Bustier";
                else if (value.contains("blouse")) base = "Bluse";
                else if (value.contains("top")) base = "Oberteil";
                else if (value.contains("sweater") || value.contains("knit")) base = "Pullover";
                else if (value.contains("gown") || value.contains("ball gown")) base = "Abendkleid";
                else if (value.contains("dress") || value.contains("party-wear")
                        || value.contains("party women") || value.contains("club-dresses")) base = "Kleid";
                else base = "Kleidungsstück";

                List<String> features = new ArrayList<>();
                if (value.contains("off-shoulder") || value.contains("off the shoulder")) {
                        features.add("mit schulterfreiem Ausschnitt");
                }
                if (value.contains("one-shoulder") || value.contains("one shoulder")) {
                        features.add("mit asymmetrischem Ausschnitt");
                }
                if (value.contains("lace")) features.add("mit Spitzendetails");
                if (value.contains("embroider") || value.contains("embellish")) {
                        features.add("mit Stickereien und Verzierungen");
                }
                if (value.contains("sequin") || value.contains("sparkling")
                        || value.contains("glitter") || value.contains("sparkly")) {
                        features.add("mit Pailletten und Glitzerdetails");
                }
                if (value.contains("floral") || value.contains("flower")) {
                        features.add("mit Blumenmuster");
                }
                if (value.contains("houndstooth")) features.add("mit Hahnentrittmuster");
                if (value.contains("gingham") || value.contains("checkered") || value.contains("plaid")) {
                        features.add("mit Karomuster");
                }
                if (value.contains("fringe")) features.add("mit Fransen");
                if (value.contains("ruched")) features.add("mit Raffungen");
                if (value.contains("strapless")) features.add("mit trägerlosem Ausschnitt");
                if (value.contains("sleeveless")) features.add("ohne Ärmel");
                if (value.contains("long sleeves") || value.contains("long-sleeve")
                        || value.contains("long sleeve")) features.add("mit langen Ärmeln");
                if (value.contains("puffed sleeves")) features.add("mit Puffärmeln");
                if (value.contains("pleated")) features.add("mit Falten");
                if (value.contains("wrap-style") || value.contains("wrap style")) {
                        features.add("in Wickeloptik");
                }
                if (value.contains("high slit")) features.add("mit Beinschlitz");
                if (value.contains("wide-leg") || value.contains("wide leg")) {
                        features.add("mit weitem Bein");
                }
                if (value.contains("high-waisted") || value.contains("high waisted")) {
                        features.add("mit hohem Bund");
                }
                if (value.contains("double-breasted")) features.add("in zweireihiger Knopfform");
                if (value.contains("belt")) features.add("mit Gürtel");
                if (value.contains("asymmetrical") || value.contains("asymmetric")) {
                        features.add("mit asymmetrischem Schnitt");
                }
                if (value.contains("midi")) features.add("in Midilänge");
                if (value.contains("knee-length")) features.add("knielang");
                if (value.contains("short")) features.add("in kurzer Länge");
                if (value.contains("long,") || value.startsWith("long ")) {
                        features.add("in langer Ausführung");
                }

                return features.isEmpty() ? base : base + " " + String.join(" ", features);
        }

        /** Deutsche Beschreibung mit konkreten, aus dem Dateinamen erkennbaren Merkmalen. */
        private String germanItemDescription(
                String filename, String itemName, Occasion occasion) {

                String value = filename.toLowerCase(java.util.Locale.ROOT);
                List<String> details = new ArrayList<>();

                if (value.contains("off-shoulder") || value.contains("off the shoulder")) {
                        details.add("Der schulterfreie Ausschnitt setzt die Schulterpartie in Szene");
                }
                if (value.contains("one-shoulder") || value.contains("one shoulder")) {
                        details.add("Der asymmetrische Ausschnitt gibt dem Design eine besondere Form");
                }
                if (value.contains("lace")) details.add("Spitzendetails sorgen für eine feine, strukturierte Optik");
                if (value.contains("embroider") || value.contains("embellish")) {
                        details.add("Stickereien und Verzierungen setzen dekorative Akzente");
                }
                if (value.contains("sequin") || value.contains("sparkling")
                        || value.contains("glitter") || value.contains("sparkly")) {
                        details.add("Pailletten und Glitzerdetails sorgen für einen auffälligen Look");
                }
                if (value.contains("floral") || value.contains("flower")) {
                        details.add("Das Blumenmuster verleiht dem Kleidungsstück eine verspielte Note");
                }
                if (value.contains("houndstooth")) details.add("Das Hahnentrittmuster wirkt klassisch und markant");
                if (value.contains("gingham") || value.contains("checkered") || value.contains("plaid")) {
                        details.add("Das Karomuster bringt eine klare grafische Struktur ins Design");
                }
                if (value.contains("fringe")) details.add("Die Fransen sorgen für Bewegung und eine auffällige Oberfläche");
                if (value.contains("ruched")) details.add("Die Raffungen bringen zusätzliche Struktur in den Schnitt");
                if (value.contains("puffed sleeves")) details.add("Die Puffärmel betonen die Form der Schultern");
                if (value.contains("wide-leg") || value.contains("wide leg")) {
                        details.add("Das weite Bein sorgt für eine lockere Silhouette");
                }
                if (value.contains("high-waisted") || value.contains("high waisted")) {
                        details.add("Der hohe Bund betont die Taille");
                }
                if (value.contains("double-breasted")) {
                        details.add("Die zweireihige Knopfleiste verleiht dem Stück einen klassischen Charakter");
                }
                if (value.contains("wrap-style") || value.contains("wrap style")) {
                        details.add("Die Wickeloptik unterstreicht die Linienführung");
                }
                if (value.contains("high slit")) details.add("Der Beinschlitz setzt einen eleganten Akzent");
                if (value.contains("metallic")) details.add("Die metallisch wirkende Oberfläche macht das Design besonders präsent");
                if (value.contains("slip dress")) details.add("Der schlichte, fließende Schnitt erinnert an klassische Slip Dresses");
                if (value.contains("corset")) details.add("Das korsettartige Oberteil gibt dem Look eine strukturierte Form");
                if (value.contains("sheer")) details.add("Transparente Partien sorgen für einen leichten Lagenlook");
                if (value.contains("velvet")) details.add("Die Samtoptik verleiht dem Kleidungsstück eine elegante Ausstrahlung");
                if (value.contains("denim")) details.add("Der Denim-Look macht das Stück vielseitig kombinierbar");
                if (value.contains("faux fur")) details.add("Die flauschige Oberfläche sorgt für eine weiche, auffällige Textur");
                if (value.contains("beret")) details.add("Die Kombination wird durch eine passende Baskenmütze ergänzt");

                String opening = itemName + ".";
                String featureText = details.isEmpty()
                        ? "Das Kleidungsstück lässt sich vielseitig mit anderen Teilen kombinieren."
                        : String.join(". ", details) + ".";

                String occasionText = switch (occasion) {
                        case WORK -> "Es eignet sich für Büro-Outfits und gepflegte Kombinationen.";
                        case DATE -> "Es lässt sich gut für ein Treffen oder einen besonderen Tageslook kombinieren.";
                        case PARTY -> "Es passt zu Feiern und ausdrucksstarken Abend-Outfits.";
                        case FORMAL -> "Es eignet sich für festliche Veranstaltungen und elegante Kombinationen.";
                        case UNI -> "Es lässt sich unkompliziert in einen alltagstauglichen Look integrieren.";
                        case OUTDOOR -> "Es passt zu entspannten Unternehmungen und Freizeit-Outfits.";
                        case SPORT -> "Es ergänzt einen sportlich geprägten und bequemen Look.";
                };

                return opening + " " + featureText + " " + occasionText;
        }

        /** Stabile, aber variierende Demo-Preise zwischen etwa 29 und 155 Euro. */
        private BigDecimal archiveItemPrice(String filename) {
                String value = filename.toLowerCase(java.util.Locale.ROOT);
                int base;
                if (value.contains("suit") || value.contains("gown")) base = 8500;
                else if (value.contains("sequined") || value.contains("sequin")
                        || value.contains("sparkling") || value.contains("glitter")) base = 5500;
                else if (value.contains("coat") || value.contains("jacket")
                        || value.contains("blazer")) base = 6500;
                else if (value.contains("saree") || value.contains("sari")
                        || value.contains("anarkali")) base = 7000;
                else base = 2900;

                int variation = Math.floorMod(filename.hashCode(), 7000);
                return BigDecimal.valueOf(base + variation, 2);
        }

                private void createDemoFriendship(User a, User b) {

        if (friendshipRepository.findRelationship(
                a, b, FriendshipStatus.ACCEPTED
        ).isPresent()) {
                return;
        }

        Friendship friendship = new Friendship();

        friendship.setRequester(a);
        friendship.setReceiver(b);
        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendship.setRespondedAt(LocalDateTime.now());

        friendshipRepository.save(friendship);
}
    /**
     * Legt die Testdaten an, sofern sie noch nicht vorhanden sind.
     * Erstellt Testbenutzer, deren Kleidungsstücke und Beispielkombinationen.
     *
     * @param args Kommandozeilenargumente beim Anwendungsstart
     */
    @Override
    @Transactional
    public void run(String... args) {
         System.out.println(">>> DATA INITIALIZER WIRD AUSGEFÜHRT <<<");
        createFourDemoUsers();
        // Erstellt einen Testbenutzer mit gehashtem Passwort
        User testUser = userRepository.findByEmail("testuser@test.de")
                .orElseGet(() -> {
                    User user = new User();
                    user.setUsername("TestUser");
                    user.setEmail("testuser@test.de");
                    user.setPassword(passwordEncoder.encode(testPassword));
                    return userRepository.save(user);
                });

            // Verhindert die Zuordnung der Testdaten zu einem anderen Benutzer
        if (!"testuser@test.de".equals(testUser.getEmail())) {
            throw new IllegalStateException("Testbenutzername bereits vergeben.");
        }
        // Aktualisiert das Passwort des Testbenutzers
        testUser.setPassword(passwordEncoder.encode(testPassword));
        userRepository.save(testUser);


        List<SeedItem> items = List.of(

            // OBERTEILE (20)
            s("Basic T-Shirt", "Weiß", "19.99", Category.TOP, SubCategory.SHIRT, Season.SUMMER, Occasion.UNI, false),
            s("Oversize T-Shirt", "Schwarz", "24.99", Category.TOP, SubCategory.SHIRT, Season.ALL_SEASONS, Occasion.UNI, false),
            s("Vintage T-Shirt", "Beige", "29.99", Category.TOP, SubCategory.SHIRT, Season.SUMMER, Occasion.OUTDOOR, false),
            s("Gestreiftes Shirt", "Blau-Weiß", "22.50", Category.TOP, SubCategory.SHIRT, Season.SPRING, Occasion.UNI, false),
            s("Crop Top", "Rosa", "15.99", Category.TOP, SubCategory.TOP, Season.SUMMER, Occasion.PARTY, false),
            s("Basic Top", "Schwarz", "12.99", Category.TOP, SubCategory.TOP, Season.SUMMER, Occasion.DATE, false),
            s("Seidentop", "Champagner", "39.99", Category.TOP, SubCategory.TOP, Season.SUMMER, Occasion.DATE, false),
            s("Spitzentop", "Weiß", "34.99", Category.TOP, SubCategory.TOP, Season.SUMMER, Occasion.PARTY, false),
            s("Leinenbluse", "Creme", "49.99", Category.TOP, SubCategory.BLOUSE, Season.SUMMER, Occasion.WORK, false),
            s("Schwarze Bluse", "Schwarz", "44.99", Category.TOP, SubCategory.BLOUSE, Season.ALL_SEASONS, Occasion.WORK, false),
            s("Blumenbluse", "Bunt", "39.99", Category.TOP, SubCategory.BLOUSE, Season.SPRING, Occasion.DATE, false),
            s("Oversize Bluse", "Hellblau", "45.00", Category.TOP, SubCategory.BLOUSE, Season.SPRING, Occasion.UNI, false),
            s("Strickpullover", "Grau", "59.99", Category.TOP, SubCategory.SWEATER, Season.WINTER, Occasion.UNI, false),
            s("Kaschmirpullover", "Beige", "129.99", Category.TOP, SubCategory.SWEATER, Season.WINTER, Occasion.WORK, false),
            s("Rollkragenpullover", "Schwarz", "49.99", Category.TOP, SubCategory.SWEATER, Season.AUTUMN, Occasion.WORK, false),
            s("Bunter Pullover", "Orange", "39.99", Category.TOP, SubCategory.SWEATER, Season.WINTER, Occasion.OUTDOOR, false),
            s("Oversize Hoodie", "Grau", "54.99", Category.TOP, SubCategory.HOODIE, Season.WINTER, Occasion.SPORT, false),
            s("Zip Hoodie", "Dunkelblau", "49.99", Category.TOP, SubCategory.HOODIE, Season.AUTUMN, Occasion.UNI, true),
            s("Sport Hoodie", "Schwarz", "44.99", Category.TOP, SubCategory.HOODIE, Season.ALL_SEASONS, Occasion.SPORT, false),
            s("Basic Sweatshirt", "Flieder", "34.99", Category.TOP, SubCategory.SWEATER, Season.AUTUMN, Occasion.UNI, false),

            // UNTERTEILE (15)
            s("Mom Jeans", "Hellblau", "69.99", Category.BOTTOM, SubCategory.JEANS, Season.ALL_SEASONS, Occasion.UNI, false),
            s("Skinny Jeans", "Schwarz", "59.99", Category.BOTTOM, SubCategory.JEANS, Season.ALL_SEASONS, Occasion.WORK, false),
            s("Wide Leg Jeans", "Dunkelblau", "79.99", Category.BOTTOM, SubCategory.JEANS, Season.ALL_SEASONS, Occasion.DATE, false),
            s("Straight Leg Jeans", "Grau", "64.99", Category.BOTTOM, SubCategory.JEANS, Season.ALL_SEASONS, Occasion.UNI, false),
            s("Leinenhose", "Beige", "49.99", Category.BOTTOM, SubCategory.TROUSERS, Season.SUMMER, Occasion.WORK, false),
            s("Stoffhose", "Schwarz", "69.99", Category.BOTTOM, SubCategory.TROUSERS, Season.ALL_SEASONS, Occasion.FORMAL, false),
            s("Jogginghose", "Grau", "39.99", Category.BOTTOM, SubCategory.TROUSERS, Season.WINTER, Occasion.SPORT, false),
            s("Cargo Hose", "Khaki", "54.99", Category.BOTTOM, SubCategory.TROUSERS, Season.AUTUMN, Occasion.OUTDOOR, false),
            s("Anzughose", "Dunkelblau", "89.99", Category.BOTTOM, SubCategory.TROUSERS, Season.ALL_SEASONS, Occasion.WORK, true),
            s("Schwarzer Minirock", "Schwarz", "34.99", Category.BOTTOM, SubCategory.SKIRT, Season.SUMMER, Occasion.PARTY, false),
            s("Plisseerock", "Beige", "39.99", Category.BOTTOM, SubCategory.SKIRT, Season.SPRING, Occasion.DATE, false),
            s("Jeansrock", "Blau", "44.99", Category.BOTTOM, SubCategory.SKIRT, Season.SUMMER, Occasion.UNI, false),
            s("Maxirock", "Olivgrün", "49.99", Category.BOTTOM, SubCategory.SKIRT, Season.SUMMER, Occasion.OUTDOOR, false),
            s("Lederhose", "Schwarz", "99.99", Category.BOTTOM, SubCategory.TROUSERS, Season.AUTUMN, Occasion.PARTY, false),
            s("Shorts", "Weiß", "29.99", Category.BOTTOM, SubCategory.TROUSERS, Season.SUMMER, Occasion.OUTDOOR, false),

            // KLEIDER & JUMPSUITS (10)
            s("Sommerkleid", "Blumenmuster", "59.99", Category.FULL_BODY, SubCategory.DRESS, Season.SUMMER, Occasion.DATE, false),
            s("Schwarzes Abendkleid", "Schwarz", "119.99", Category.FULL_BODY, SubCategory.DRESS, Season.ALL_SEASONS, Occasion.FORMAL, false),
            s("Strickkleid", "Braun", "79.99", Category.FULL_BODY, SubCategory.DRESS, Season.WINTER, Occasion.DATE, false),
            s("Midikleid", "Rot", "69.99", Category.FULL_BODY, SubCategory.DRESS, Season.SPRING, Occasion.PARTY, false),
            s("Maxikleid", "Hellblau", "89.99", Category.FULL_BODY, SubCategory.DRESS, Season.SUMMER, Occasion.PARTY, true),
            s("Jeanskleid", "Blau", "64.99", Category.FULL_BODY, SubCategory.DRESS, Season.SPRING, Occasion.UNI, false),
            s("Leinen Jumpsuit", "Beige", "74.99", Category.FULL_BODY, SubCategory.JUMPSUIT, Season.SUMMER, Occasion.DATE, false),
            s("Eleganter Jumpsuit", "Schwarz", "109.99", Category.FULL_BODY, SubCategory.JUMPSUIT, Season.ALL_SEASONS, Occasion.FORMAL, false),
            s("Casual Jumpsuit", "Khaki", "69.99", Category.FULL_BODY, SubCategory.JUMPSUIT, Season.SPRING, Occasion.OUTDOOR, false),
            s("Party Jumpsuit", "Dunkelrot", "89.99", Category.FULL_BODY, SubCategory.JUMPSUIT, Season.ALL_SEASONS, Occasion.PARTY, false),

            // SCHUHE (10)
            s("Weiße Sneaker", "Weiß", "89.99", Category.SHOES, SubCategory.SNEAKERS, Season.ALL_SEASONS, Occasion.UNI, false),
            s("Nike Sneaker", "Schwarz-Weiß", "119.99", Category.SHOES, SubCategory.SNEAKERS, Season.ALL_SEASONS, Occasion.SPORT, false),
            s("Retro Sneaker", "Beige", "99.99", Category.SHOES, SubCategory.SNEAKERS, Season.SPRING, Occasion.OUTDOOR, false),
            s("Plateau Sneaker", "Rosa", "79.99", Category.SHOES, SubCategory.SNEAKERS, Season.SUMMER, Occasion.DATE, false),
            s("Schwarze Boots", "Schwarz", "129.99", Category.SHOES, SubCategory.BOOTS, Season.WINTER, Occasion.UNI, false),
            s("Chelsea Boots", "Braun", "139.99", Category.SHOES, SubCategory.BOOTS, Season.AUTUMN, Occasion.WORK, false),
            s("Winterboots", "Grau", "149.99", Category.SHOES, SubCategory.BOOTS, Season.WINTER, Occasion.OUTDOOR, true),
            s("Ledersandalen", "Braun", "69.99", Category.SHOES, SubCategory.SANDALS, Season.SUMMER, Occasion.DATE, false),
            s("High Heels", "Schwarz", "99.99", Category.SHOES, SubCategory.SANDALS, Season.ALL_SEASONS, Occasion.PARTY, false),
            s("Flip Flops", "Rosa", "19.99", Category.SHOES, SubCategory.FLIP_FLOPS, Season.SUMMER, Occasion.OUTDOOR, false),

            // SCHMUCK (10)
            s("Goldene Creolen", "Gold", "29.99", Category.JEWELRY, SubCategory.EARRINGS, Season.ALL_SEASONS, Occasion.DATE, false),
            s("Silberne Ohrstecker", "Silber", "19.99", Category.JEWELRY, SubCategory.EARRINGS, Season.ALL_SEASONS, Occasion.WORK, false),
            s("Perlenohrringe", "Weiß", "34.99", Category.JEWELRY, SubCategory.EARRINGS, Season.ALL_SEASONS, Occasion.FORMAL, false),
            s("Goldene Halskette", "Gold", "49.99", Category.JEWELRY, SubCategory.NECKLACE, Season.ALL_SEASONS, Occasion.DATE, false),
            s("Silberkette", "Silber", "39.99", Category.JEWELRY, SubCategory.NECKLACE, Season.ALL_SEASONS, Occasion.UNI, false),
            s("Perlenkette", "Weiß", "59.99", Category.JEWELRY, SubCategory.NECKLACE, Season.ALL_SEASONS, Occasion.FORMAL, false),
            s("Armreifen", "Gold", "24.99", Category.JEWELRY, SubCategory.BRACELET, Season.SUMMER, Occasion.PARTY, true),
            s("Silberarmband", "Silber", "29.99", Category.JEWELRY, SubCategory.BRACELET, Season.ALL_SEASONS, Occasion.DATE, false),
            s("Perlenarmband", "Rosa", "22.99", Category.JEWELRY, SubCategory.BRACELET, Season.SPRING, Occasion.DATE, false),
            s("Statement Armband", "Bunt", "19.99", Category.JEWELRY, SubCategory.BRACELET, Season.SUMMER, Occasion.PARTY, false),

            // ACCESSOIRES (15)
            s("Ledergürtel", "Braun", "39.99", Category.ACCESSORIES, SubCategory.BELT, Season.ALL_SEASONS, Occasion.WORK, false),
            s("Schwarzer Gürtel", "Schwarz", "29.99", Category.ACCESSORIES, SubCategory.BELT, Season.ALL_SEASONS, Occasion.FORMAL, false),
            s("Seidenschal", "Rosa", "49.99", Category.ACCESSORIES, SubCategory.SCARF, Season.SPRING, Occasion.DATE, false),
            s("Wollschal", "Grau", "34.99", Category.ACCESSORIES, SubCategory.SCARF, Season.WINTER, Occasion.OUTDOOR, false),
            s("Karierter Schal", "Rot-Schwarz", "29.99", Category.ACCESSORIES, SubCategory.SCARF, Season.AUTUMN, Occasion.UNI, false),
            s("Beanie", "Schwarz", "19.99", Category.ACCESSORIES, SubCategory.HAT, Season.WINTER, Occasion.OUTDOOR, false),
            s("Basecap", "Beige", "24.99", Category.ACCESSORIES, SubCategory.HAT, Season.SUMMER, Occasion.SPORT, false),
            s("Sonnenhut", "Creme", "29.99", Category.ACCESSORIES, SubCategory.HAT, Season.SUMMER, Occasion.OUTDOOR, false),
            s("Schwarze Handtasche", "Schwarz", "89.99", Category.ACCESSORIES, SubCategory.CLOTH, Season.ALL_SEASONS, Occasion.WORK, false),
            s("Crossbody Bag", "Braun", "69.99", Category.ACCESSORIES, SubCategory.CLOTH, Season.ALL_SEASONS, Occasion.DATE, true),
            s("Shopper", "Beige", "49.99", Category.ACCESSORIES, SubCategory.CLOTH, Season.SUMMER, Occasion.UNI, false),
            s("Abendtasche", "Gold", "79.99", Category.ACCESSORIES, SubCategory.CLOTH, Season.ALL_SEASONS, Occasion.PARTY, false),
            s("Strickmütze", "Creme", "22.99", Category.ACCESSORIES, SubCategory.HAT, Season.WINTER, Occasion.OUTDOOR, false),
            s("Bucket Hat", "Grün", "24.99", Category.ACCESSORIES, SubCategory.HAT, Season.SUMMER, Occasion.OUTDOOR, false),
            s("Stoffgürtel", "Dunkelblau", "19.99", Category.ACCESSORIES, SubCategory.BELT, Season.ALL_SEASONS, Occasion.UNI, false),
            // ZUSÄTZLICHE TESTDATEN – DATE
            s("Elegante Bluse", "Weiß", "39.99", Category.TOP, SubCategory.BLOUSE, Season.ALL_SEASONS, Occasion.DATE, false),
            s("Satintop", "Beige", "29.99", Category.TOP, SubCategory.TOP, Season.ALL_SEASONS, Occasion.DATE, false),
            s("Elegante Stiefeletten", "Schwarz", "79.99", Category.SHOES, SubCategory.BOOTS, Season.ALL_SEASONS, Occasion.DATE, false),

            // PARTY
            s("Glitzertop", "Schwarz", "29.99", Category.TOP, SubCategory.TOP, Season.ALL_SEASONS, Occasion.PARTY, false),
            s("Partyhose", "Schwarz", "49.99", Category.BOTTOM, SubCategory.TROUSERS, Season.ALL_SEASONS, Occasion.PARTY, false),

            // WORK
            s("Businesshemd", "Weiß", "49.99", Category.TOP, SubCategory.BLOUSE, Season.ALL_SEASONS, Occasion.WORK, false),
            s("Business-Schuhe", "Schwarz", "89.99", Category.SHOES, SubCategory.BOOTS, Season.ALL_SEASONS, Occasion.WORK, false),

            // OUTDOOR
            s("Outdoor-Shirt", "Weiß", "29.99", Category.TOP, SubCategory.SHIRT, Season.ALL_SEASONS, Occasion.OUTDOOR, false),
            s("Outdoor-Pullover", "Grau", "39.99", Category.TOP, SubCategory.SWEATER, Season.ALL_SEASONS, Occasion.OUTDOOR, false),
            s("Wanderhose", "Schwarz", "59.99", Category.BOTTOM, SubCategory.TROUSERS, Season.ALL_SEASONS, Occasion.OUTDOOR, false),
            s("Wanderschuhe", "Schwarz", "99.99", Category.SHOES, SubCategory.BOOTS, Season.ALL_SEASONS, Occasion.OUTDOOR, false),

            // SPORT
            s("Fitnessshirt", "Weiß", "24.99", Category.TOP, SubCategory.SHIRT, Season.ALL_SEASONS, Occasion.SPORT, false),
            s("Sportleggings", "Schwarz", "39.99", Category.BOTTOM, SubCategory.TROUSERS, Season.ALL_SEASONS, Occasion.SPORT, false),

            // FORMAL
            s("Festliche Schuhe", "Schwarz", "89.99", Category.SHOES, SubCategory.BOOTS, Season.ALL_SEASONS, Occasion.FORMAL, false),

            // MILDE TEMPERATUREN
            s("Leichter Pullover", "Beige", "39.99", Category.TOP, SubCategory.SWEATER, Season.MODERATE, Occasion.UNI, false),
            s("Leichte Strickbluse", "Weiß", "39.99", Category.TOP, SubCategory.BLOUSE, Season.MODERATE, Occasion.DATE, false),
            s("Langarm-Partytop", "Schwarz", "34.99", Category.TOP, SubCategory.TOP, Season.MODERATE, Occasion.PARTY, false),
            s("Businesspullover", "Grau", "49.99", Category.TOP, SubCategory.SWEATER, Season.MODERATE, Occasion.WORK, false),
            s("Wanderpullover", "Beige", "49.99", Category.TOP, SubCategory.SWEATER, Season.MODERATE, Occasion.OUTDOOR, false),
            s("Trainingsshirt", "Grau", "29.99", Category.TOP, SubCategory.SHIRT, Season.MODERATE, Occasion.SPORT, false),
            s("Festliche Bluse", "Weiß", "59.99", Category.TOP, SubCategory.BLOUSE, Season.MODERATE, Occasion.FORMAL, false)
        );

        int index = 0;

        for (SeedItem data : items) {

            // Verhindert doppelte Testkleidungsstücke
            boolean exists = itemRepository.findByOwnerId(testUser.getId())
                    .stream()
                    .anyMatch(existing -> existing.getName().equals(data.name()));

            if (exists) {
                continue;
            }

            Item item = new Item();

            item.setName(data.name());
            item.setColor(data.color());
            item.setPrice(new BigDecimal(data.price()));
            item.setDescription(
                    data.name() + " in " + data.color() +
                    ". Geeignet für " + data.occasion() + "."
            );

            item.setCategory(data.category());
            item.setSubCategory(data.subCategory());
            item.setSeason(data.season());
            item.setOccasion(data.occasion());

            item.setOwner(testUser);
            item.setBorrowed(data.borrowed());

            if (data.borrowed()) {
                item.setBorrowedUntil(
                        LocalDate.now().plusDays((index % 14) + 1)
                );
            }

            itemRepository.save(item);
            index++;
        }
        // Testkombinationen für die Demonstration des OutfitChecks
        createTestCombination(testUser, "Harmonischer Look",
                "Basic T-Shirt", "Skinny Jeans", "Weiße Sneaker");

        createTestCombination(testUser, "Mutiger Farbmix",
                "Bunter Pullover", "Jeansrock", "Weiße Sneaker");

        createTestCombination(testUser, "Unvollständige Farbbewertung",
                "Schwarzes Abendkleid");

        System.out.println("Testdaten für TestUser bereitgestellt!");
    }

    private static SeedItem s(
            String name,
            String color,
            String price,
            Category category,
            SubCategory subCategory,
            Season season,
            Occasion occasion,
            boolean borrowed) {

        return new SeedItem(
                name, color, price, category,
                subCategory, season, occasion, borrowed
        );
    }

    private record SeedItem(
            String name,
            String color,
            String price,
            Category category,
            SubCategory subCategory,
            Season season,
            Occasion occasion,
            boolean borrowed
    ) {}

        private void createFourDemoUsers() {

                User clara = createDemoUser(
                        "Clara Hoffmann",
                        "clara.hoffmann@test.de"
                );

                User emilia = createDemoUser(
                        "Emilia Wagner",
                        "emilia.wagner@test.de"
                );

                User zoe = createDemoUser(
                        "Zoe Schneider",
                        "zoe.schneider@test.de"
                );

                User sophia = createDemoUser(
                        "Sophia Becker",
                        "sophia.becker@test.de"
                );

                // CLARA – MINIMALISTISCH / BUSINESS
                String[] claraImages = {
                        "beige top adorned with black dots and a green skirt.jpg",
                        "black and white gingham checkered A-line dress with a flared skirt.jpg",
                        "black double-breasted blazer with gold buttons, paired with a mid-length skirt.jpg",
                        "black top, white trousers.jpg",
                        "chic and elegant outfit consisting of a pair of high-waisted wide-leg trousers paired with a long-sleeve sheer lace top.jpg",
                        "classic black slip dress with a midi length.jpg",
                        "cream-colored, long, open-front coat with wide lapels.jpg",
                        "dark blue, knee-length dress with thin straps.jpg",
                        "dark, elegant, sleeveless dress that reaches down to about mid-calf.jpg",
                        "dress with a classic black and white houndstooth pattern.jpg",
                        "fitted black dress that reaches down to mid-calf.jpg",
                        "fitted dress with a classic black and white houndstooth pattern.webp",
                        "fitted, cream-colored dress with long sheer sleeves.jpg",
                        "fitted, off-the-shoulder white dress with horizontal ribbed texture.jpg",
                        "fluffy, possibly faux fur or eyelash knit sweater with a cropped cut top.jpg",
                        "high-waisted white trousers paired with a structured, corset-style bodice featuring mesh.jpg",
                        "light brown sleeveless double-breasted blazer paired with matching straight-leg trousers.jpg",
                        "long, flowing dress with a full skirt.jpg",
                        "long, intricately designed dress with full sleeves.jpg",
                        "short, white, sleeveless dress with thin straps.jpg",
                        "sleeveless dress with a high neckline.jpeg",
                        "solid dark blue top and a floral pattern on the bottom.jpg",
                        "well-fitted beige suit.jpg",
                        "white, intricately detailed top and a flowing dark blue skirt.jpg"
                };

                // EMILIA – VINTAGE / ROMANTIC
                String[] emiliaImages = {
                        "Anarkali suit with a modern twist.jpg",
                        "Anarkali suit with fitted bodice with a high neckline.jpg",
                        "anarkali suit with a long, olive green kurta adorned with intricate embroidery around the neckline and cuffs, paired with matching fitted trousers.jpg",
                        "anarkali suit with intricate silver embellishments on the neckline, sleeves.jpg",
                        "anarkali suit with lavender in color with intricate white patterns throughout the fabric.jpg",
                        "anarkali suit. It consists of a turquoise skirt with detailed golden embroidery, a multicolored blouse with floral patterns, and an orange dupatta with lace borders.jpg",
                        "ark green, knee-length dress with short sleeves and a white, patterned neckline.jpg",
                        "black floral saree.jpg",
                        "blue dress with a floral pattern.jpg",
                        "bright red kurta with an intricate patterned design.jpg",
                        "burnt orange long-sleeve top, a plaid skirt with brown tones, and a matching burnt orange beret.jpeg",
                        "colorful saree.jpg",
                        "floral dress with long sleeves.jpeg",
                        "flowing green off-shoulder dress.jpg",
                        "form-fitting dress with a vibrant pattern of yellow, blue, and black.jpg",
                        "green dress with a floral pattern, paired with matching green trousers.jpg",
                        "light green, short dress with lace detailing around the waist and the edges of the sleeves and hem.jpg",
                        "light peach, knee-length dress with off-the-shoulder sleeves.webp",
                        "red dress adorned with an intricate white pattern.jpg",
                        "red dress with a pattern of small white flowers.jpg",
                        "salwar kameez in a vibrant red color with detailed embroidery.jpg",
                        "short, blue floral dress with long puffed sleeves.jpg",
                        "vibrant blue and a neutral tone adorned with colorful floral patterns.jpg",
                        "yellow, intricately designed Anarkali suit.jpeg"
                };

                // ZOE – URBAN / STATEMENT
                String[] zoeImages = {
                        "black jumpsuit with a diagonal stripe of glittering material running across the body.jpg",
                        "black lace bustier top paired with high-waisted black trousers.jpg",
                        "black off-shoulder dress with belt.jpg",
                        "black top with spaghetti straps and a black skirt adorned with a fringe detail at the hem.jpg",
                        "bright red, form-fitting, strapless dress with a high slit on one side revealing part of the leg.jpg",
                        "burgundy off-the-shoulder dress with an asymmetrical hemline.jpg",
                        "deep burgundy, silky dress with long sleeves and a wrap-style front.jpg",
                        "fitted, ruched dress with a sweetheart neckline and long mesh sleeves.jpg",
                        "fitted, short, yellow dress with short sleeves.jpeg",
                        "l-htdrss7133-honky-tonky-original-imagszfhfghhs2rp.jpeg",
                        "ladies-party-wear-cotton-short-dress-full.jpg",
                        "long, elegant, teal dress with a high slit on one side.jpg",
                        "metallic-looking jacket with intricate designs and fringes hanging from the sleeves.jpg",
                        "mustard yellow fitted dress with white off-the-shoulder sleeves.webp",
                        "off-the-shoulder black ball gown.jpg",
                        "one-shoulder, black, sequined dress with fringe detailing at the hem.jpg",
                        "one-shoulder, fitted dress that features sequin embellishments and sheer panels.jpg",
                        "red velvet sheath midi dress.jpg",
                        "royal blue off-shoulder dress.jpg",
                        "shiny purple sequined dress with a one-shoulder design.jpg",
                        "shiny, silver, wrap-style dress with long sleeves.jpg",
                        "sophisticated black dress with an asymmetrical design with one sleeve and a strapless neckline on the opposite side.jpg",
                        "strapless red midi dress with a mermaid silhouette.jpg",
                        "tight-fitting, off-the-shoulder white dress 2.jpg"
                };

                // SOPHIA – GLAMOUR / ELEGANT
                String[] sophiaImages = {
                        "Latest-Party-Wear-One-Piece-Gown-For-Women.webp",
                        "Sleeveless-Ruched-Tight-Fashion-Sexy-Bodycon-Party-Women-Club-Dresses.webp",
                        "Women-off-the-shoulder-sexy-embroidery-fashion-party-dress-1.png",
                        "black dress with lace detailing.jpg",
                        "black dress with sparkling details.jpg",
                        "black, sequined dress with thin shoulder straps.jpg",
                        "bright red, sequined dress with thin shoulder straps.jpg",
                        "glamorous two-piece outfit featuring a sequined design.jpeg",
                        "light blue, sequined dress with a V-neckline, long sleeves.jpg",
                        "long, elegant blue dress with an off-the-shoulder design with sheer sleeves.jpg",
                        "long, flowing, pink dress with a sparkly texture.jpg",
                        "pink, knee-length dress that sparkles.jpg",
                        "sleeveless dress adorned with pink sequins.jpg",
                        "sparkling black dress.jpg",
                        "sparkling blue dress.jpeg",
                        "sparkling white dress with long sleeves.jpg",
                        "sparkling, fitted dress 2.jpeg",
                        "sparkling, fitted dress with long sleeves.jpg",
                        "sparkling, fitted dress.jpeg",
                        "sparkling, sequined dress.jpg",
                        "strapless, sequined dress that sparkles with multiple colors.jpg",
                        "tight-fitting, off-the-shoulder white dress.webp",
                        "white dress adorned with colorful floral patterns.jpg",
                        "white knee-length dress with a fitted design and long sleeves.webp"
                };

                for (String filename : claraImages) {
                        createArchiveItem(clara, filename, Occasion.WORK);
                }

                for (String filename : emiliaImages) {
                        createArchiveItem(emilia, filename, Occasion.DATE);
                }

                for (String filename : zoeImages) {
                        createArchiveItem(zoe, filename, Occasion.PARTY);
                }

                for (String filename : sophiaImages) {
                        createArchiveItem(sophia, filename, Occasion.FORMAL);
                }

                // Freundschaften
                createDemoFriendship(clara, emilia);
                createDemoFriendship(clara, zoe);
                createDemoFriendship(emilia, sophia);

                System.out.println("Vier Demo-Kleiderschränke erstellt.");
        }

}
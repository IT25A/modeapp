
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Profile;
@Component
@Profile("testdata")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;
    private final CombinationService combinationService; // NEU

    // Festes Passwort für das lokale Testkonto
    private final String testPassword = "Test12345";
    public DataInitializer(
            UserRepository userRepository,
            ItemRepository itemRepository,
            PasswordEncoder passwordEncoder,
            CombinationService combinationService) {

        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.passwordEncoder = passwordEncoder;
        this.combinationService = combinationService;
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

    @Override
    @Transactional
    public void run(String... args) {
         System.out.println(">>> DATA INITIALIZER WIRD AUSGEFÜHRT <<<");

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

        /** Keine Duplikate bei erneutem Start
        if (!itemRepository.findByOwnerId(anna.getId()).isEmpty()) {
            System.out.println("Testdaten existieren bereits.");
            return;
        }*/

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

        /**int index = 0;

        for (SeedItem data : items) {
            Item item = new Item();

         */
        /**
         *  Jedes Test-Item wird einzeln auf Duplikate geprüft
         *  Die bisherige Prüfung hat das Anlegen neuer Items verhindert,
         *  sobald der User bereits Kleidungsstücke besaß
         *
         */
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
}

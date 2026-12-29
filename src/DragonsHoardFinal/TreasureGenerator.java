package DragonsHoardFinal;

import java.util.Random;
import java.util.Arrays;

public class TreasureGenerator {

    // Possible adjectives for treasure names. Feel free to add more or change.
    private static final String[] ADJECTIVES = {
        "Magic", "Fire", "Celestial", "Vicious",
        "Charming", "Clockwork", "Crystal",
        "Dragon Scale", "Eldritch", "Mithral",
        "Adamantine", "Silvered", "Frost",
        "Thunder", "Shadow", "Radiant",
        "Ancient", "Cursed", "Blessed",
        "Enchanted", "Infernal", "Runic",
        "Arcane", "Dwarven", "Elven",
        "Prismatic", "Obsidian", "Golden"
    };

    // Possible item types
    private static final String[] ITEMS = {
        "Ring", "Plate Armor", "Chain Mail",
        "Leather Armor", "Wooden Armor",
        "Shield", "Longsword", "Rapier",
        "Greataxe", "Halberd", "Staff",
        "Wand", "Gauntlets", "Rod",
        "Greatsword", "Dagger", "Scimitar",
        "Glaive", "Longbow", "Crossbow",
        "Shortsword", "Battleaxe", "Spear",
        "Warhammer", "Mace", "Amulet",
        "Cloak", "Helmet", "Boots",
        "Bracers", "Crown", "Orb",
        "Scepter", "Trident"
    };
    
    // Suffix has 30% chance to roll and these are the options
    private static final String[] SUFFIXES = {
    		"of the Phoenix",
    		"of the Dragon",
    		"of the Void",
    		"of the Berserker",
    		"of the Archmage",
    		"of the Titan",
    		"of the Lich",
    		"of the Storm",
    		"of the Moon",
    		"of the Sun",
    		"of the Stars",
    		"of the Elements",
    		"of the Ancients",
    		"of the Gods",
    		"of the Solar",
    		"of the Inferno",
    		"of the Abyss",
    		"of the Fey",
    		"of the Wilds",
    		"of the Guardian",
    		"of Protection",
    		"of Power",
    		"of Speed",
    		"of Strength",
    		"of Wisdom",
    		"of Intellect",
    		"of Eternity",
    		"of Time",
    		"of Shadows",
    		"of Ice",
    		"of Lightning"
    };


    // Generate an array of random treasures
    public static Treasure[] generateTreasures(int size) {

        Random random = new Random(42);
        Treasure[] treasures = new Treasure[size];

        for (int i = 0; i < size; i++) {

            // Each treasure receives a unique ID
            int id = i + 1;

            // Select a random adjective
            String adjective =
                ADJECTIVES[random.nextInt(ADJECTIVES.length)];

            // Select a random item type
            String item =
                ITEMS[random.nextInt(ITEMS.length)];

            // Combine the adjective and item
            String name = adjective + " " + item;

            // Generate a random value from 1 to 10,000
            int value = random.nextInt(10000) + 1;
            
            // Give the treasure a 30% chance of having a suffix
            if (random.nextInt(100) < 30) {

            	String suffix =
            			SUFFIXES[random.nextInt(SUFFIXES.length)];

            	name += " " + suffix;
            }

            // Create the treasure object
            treasures[i] = new Treasure(id, name, value);
        }

        return treasures;
    }

    // Generate treasures arranged from lowest to highest value
    public static Treasure[] generateAscending(int size) {

        // Start with a randomly generated collection
        Treasure[] treasures = generateTreasures(size);

        // Arrange treasures in ascending order
        Arrays.sort(treasures, (a, b) -> {
            int result = Integer.compare(
                a.getValue(), b.getValue()
            );

            // Use ascending ID to break ties
            if (result == 0) {
                return Integer.compare(a.getId(), b.getId());
            }

            return result;
        });

        return treasures;
    }

    // Generate treasures arranged from highest to lowest value
    public static Treasure[] generateDescending(int size) {

        // Start with a randomly generated collection
        Treasure[] treasures = generateTreasures(size);

        // Arrange treasures in descending order
        Arrays.sort(treasures, (a, b) -> {
            int result = Integer.compare(
                b.getValue(), a.getValue()
            );

            // Use ascending ID to break ties
            if (result == 0) {
                return Integer.compare(a.getId(), b.getId());
            }

            return result;
        });

        return treasures;
    }

    
}

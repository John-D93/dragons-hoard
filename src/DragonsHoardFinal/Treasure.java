package DragonsHoardFinal;

public class Treasure {

    // Attributes for each treasure
    private int id;
    private String name;
    private int value;

    // Constructor to create a new treasure
    public Treasure(int id, String name, int value) {
        this.id = id;
        this.name = name;
        this.value = value;
    }

    // Returns the treasure's unique ID
    public int getId() {
        return id;
    }

    // Returns the treasure's name
    public String getName() {
        return name;
    }

    // Returns the treasure's value
    public int getValue() {
        return value;
    }
}

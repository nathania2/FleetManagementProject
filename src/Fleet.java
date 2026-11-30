import java.io.Serializable;
import java.util.ArrayList;

/**
 * All the boats owned by the Coconut Grove Sailing Club.
 * @author Mahi Dawit
 * @version 1.0
 */
public class Fleet implements Serializable {

    /**
     * The spaces in front of each line of the fleet report.
     */
    private static final String INDENT = "    ";

    /**
     * The format for the totals line of the fleet report.
     */
    private static final String TOTAL_FORMAT =
            INDENT + "%-49s : Paid $%9.2f : Spent $%9.2f";

    /**
     * The boats in the fleet.
     */
    private ArrayList<Boat> boats;

    /**
     * Makes an empty fleet.
     */
    public Fleet() {

        boats = new ArrayList<Boat>();

    } // end of constructor

    /**
     * Adds a boat to the fleet.
     * @param boat The boat to add
     */
    public void addBoat(Boat boat) {

        boats.add(boat);

    } // end of addBoat

    /**
     * Finds a boat by its name, ignoring upper and lower case.
     * @param name The name of the boat
     * @return The boat, or null if it is not in the fleet
     */
    public Boat findBoat(String name) {

        int index;

        // Look at each boat until one has that name
        for (index = 0; index < boats.size(); index++) {
            if (boats.get(index).getName().equalsIgnoreCase(name)) {
                return boats.get(index);
            }
        }
        return null;

    } // end of findBoat

    /**
     * Removes a boat by its name, ignoring upper and lower case.
     * @param name The name of the boat
     * @return True if the boat was removed, false if it was not found
     */
    public boolean removeBoat(String name) {

        Boat boat;

        boat = findBoat(name);
        if (boat == null) {
            return false;
        }
        boats.remove(boat);
        return true;

    } // end of removeBoat

    /**
     * Makes the fleet report, one line per boat and then the totals.
     * @return The fleet report
     */
    public String toString() {

        String report;
        double totalPaid;
        double totalSpent;
        int index;

        report = "";
        totalPaid = 0.0;
        totalSpent = 0.0;

        // Add a line for each boat, and add up the totals
        for (index = 0; index < boats.size(); index++) {
            report += INDENT + boats.get(index) + "\n";
            totalPaid += boats.get(index).getPurchasePrice();
            totalSpent += boats.get(index).getExpenses();
        }
        report += String.format(TOTAL_FORMAT, "Total", totalPaid,
                totalSpent);

        return report;

    } // end of toString

} // end of Fleet
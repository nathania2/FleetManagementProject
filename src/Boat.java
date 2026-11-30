import java.io.Serializable;

/**
 * One boat in the club's fleet, with the money spent maintaining it.
 * @author Mahi Dawit
 * @version 1.0
 */
public class Boat implements Serializable {

    /**
     * The character that separates the fields in a line of CSV data.
     */
    private static final String CSV_SEPARATOR = ",";

    /**
     * The position of the boat type in a line of CSV data.
     */
    private static final int TYPE_FIELD = 0;

    /**
     * The position of the name in a line of CSV data.
     */
    private static final int NAME_FIELD = 1;

    /**
     * The position of the year in a line of CSV data.
     */
    private static final int YEAR_FIELD = 2;

    /**
     * The position of the make/model in a line of CSV data.
     */
    private static final int MAKE_FIELD = 3;

    /**
     * The position of the length in a line of CSV data.
     */
    private static final int LENGTH_FIELD = 4;

    /**
     * The position of the purchase price in a line of CSV data.
     */
    private static final int PRICE_FIELD = 5;

    /**
     * The format for one line of the fleet report.
     */
    private static final String REPORT_FORMAT =
            "%-8s%-21s%4d %-11s%3d' : Paid $%9.2f : Spent $%9.2f";

    /**
     * Sailing or power.
     */
    private BoatType type;

    /**
     * The name of the boat.
     */
    private String name;

    /**
     * The year the boat was made.
     */
    private int year;

    /**
     * The make/model of the boat.
     */
    private String makeModel;

    /**
     * The length of the boat in feet, up to 100.
     */
    private int length;

    /**
     * The price paid for the boat, less than a million dollars.
     */
    private double purchasePrice;

    /**
     * The total spent maintaining the boat.
     */
    private double expenses;

    /**
     * Makes a boat that has had nothing spent on it yet.
     * @param type Sailing or power
     * @param name The name of the boat
     * @param year The year the boat was made
     * @param makeModel The make/model of the boat
     * @param length The length of the boat in feet
     * @param purchasePrice The price paid for the boat
     */
    public Boat(BoatType type, String name, int year, String makeModel,
                int length, double purchasePrice) {

        this.type = type;
        this.name = name;
        this.year = year;
        this.makeModel = makeModel;
        this.length = length;
        this.purchasePrice = purchasePrice;
        this.expenses = 0.0;

    } // end of constructor

    /**
     * Makes a boat from one line of CSV data, such as
     * SAILING,Finesse,1974,Tartan,34,9200.50
     * @param csvLine The line of CSV data
     * @return The new boat
     */
    public static Boat fromCSV(String csvLine) {

        String[] fields;

        // Split the line at the commas, then convert each field
        fields = csvLine.split(CSV_SEPARATOR);
        return new Boat(BoatType.valueOf(fields[TYPE_FIELD]),
                fields[NAME_FIELD],
                Integer.parseInt(fields[YEAR_FIELD]),
                fields[MAKE_FIELD],
                Integer.parseInt(fields[LENGTH_FIELD]),
                Double.parseDouble(fields[PRICE_FIELD]));

    } // end of fromCSV

    /**
     * Gets the name of the boat.
     * @return The name of the boat
     */
    public String getName() {

        return name;

    } // end of getName

    /**
     * Gets the price paid for the boat.
     * @return The purchase price
     */
    public double getPurchasePrice() {

        return purchasePrice;

    } // end of getPurchasePrice

    /**
     * Gets the total spent maintaining the boat.
     * @return The expenses
     */
    public double getExpenses() {

        return expenses;

    } // end of getExpenses

    /**
     * Gets how much more can be spent on the boat. The Commodore's policy
     * is that the club may not spend more on a boat than it cost to buy.
     * @return The money left to spend
     */
    public double getMoneyLeft() {

        return purchasePrice - expenses;

    } // end of getMoneyLeft

    /**
     * Spends money on the boat, if the Commodore's policy allows it.
     * @param amount The amount to spend
     * @return True if the expense was allowed, false if not
     */
    public boolean spend(double amount) {

        // Only spend if it does not go over the purchase price
        if (amount <= getMoneyLeft()) {
            expenses += amount;
            return true;
        }
        return false;

    } // end of spend

    /**
     * Makes one line of the fleet report for this boat.
     * @return The boat's details, formatted for the report
     */
    public String toString() {

        return String.format(REPORT_FORMAT, type, name, year, makeModel,
                length, purchasePrice, expenses);

    } // end of toString

} // end of Boat

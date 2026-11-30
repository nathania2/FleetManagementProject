import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;

/**
 * Keeps track of the costs of the Coconut Grove Sailing Club's boats.
 * The fleet is loaded from a CSV file on the first run, and from
 * FleetData.db after that. It is saved to FleetData.db on exit.
 * @author Mahi Dawit
 * @version 1.0
 */
public class FleetManagementSystem {

    /**
     * The name of the file the fleet is saved in.
     */
    private static final String DB_FILE_NAME = "FleetData.db";

    /**
     * The menu option to print the fleet.
     */
    private static final char PRINT = 'P';

    /**
     * The menu option to add a boat.
     */
    private static final char ADD = 'A';

    /**
     * The menu option to remove a boat.
     */
    private static final char REMOVE = 'R';

    /**
     * The menu option to spend money on a boat.
     */
    private static final char EXPENSE = 'E';

    /**
     * The menu option to exit the program.
     */
    private static final char EXIT = 'X';

    /**
     * The printf format for prompts, padded so the colons line up.
     */
    private static final String PROMPT_FORMAT = "%-44s: ";

    /**
     * Runs the Fleet Management System.
     * @param args The name of the CSV file on the first run, nothing after
     */
    public static void main(String[] args) {

        Scanner keyboard = new Scanner(System.in);
        Fleet fleet;
        char option;

        // Load from the CSV file if one is given, otherwise from the db file
        if (args.length > 0) {
            fleet = loadFromCSV(args[0]);
        } else {
            fleet = loadFromDB(DB_FILE_NAME);
        }

        // Stop if the fleet could not be loaded
        if (fleet == null) {
            return;
        }

        // Display the welcome message
        System.out.println("Welcome to the Fleet Management System");
        System.out.println("--------------------------------------");

        // Process menu options until the user chooses to exit
        do {
            System.out.println();
            option = getMenuOption(keyboard);
            switch (option) {
                case PRINT:
                    printFleet(fleet);
                    break;
                case ADD:
                    addBoat(keyboard, fleet);
                    break;
                case REMOVE:
                    removeBoat(keyboard, fleet);
                    break;
                case EXPENSE:
                    requestExpense(keyboard, fleet);
                    break;
                case EXIT:
                    System.out.println();
                    System.out.println("Exiting the Fleet Management System");
                    break;
                default:
                    // Cannot happen, getMenuOption only returns valid options
                    break;
            }
        } while (option != EXIT);

        // Save the fleet for next time
        saveToDB(fleet, DB_FILE_NAME);

    } // end of main

    /**
     * Gets a menu option, asking again until it is P, A, R, E or X.
     * Options are accepted in upper and lower case.
     * @param keyboard The Scanner to read input from
     * @return The menu option, in upper case
     */
    private static char getMenuOption(Scanner keyboard) {

        String input;
        char option;
        boolean valid;

        // Keep asking until the option is one letter: P, A, R, E or X
        do {
            System.out.print("(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it : ");
            input = keyboard.nextLine().toUpperCase();
            valid = input.length() == 1;
            option = ' ';
            if (valid) {
                option = input.charAt(0);
                valid = option == PRINT || option == ADD || option == REMOVE
                        || option == EXPENSE || option == EXIT;
            }
            if (!valid) {
                System.out.println("Invalid menu option, try again");
            }
        } while (!valid);

        return option;

    } // end of getMenuOption

    /**
     * Prints every boat in the fleet and the totals.
     * @param fleet The fleet to print
     */
    private static void printFleet(Fleet fleet) {

        System.out.println();
        System.out.println("Fleet report:");
        System.out.println(fleet);

    } // end of printFleet

    /**
     * Adds a boat, typed in by the user as one line of CSV data.
     * @param keyboard The Scanner to read input from
     * @param fleet The fleet to add the boat to
     */
    private static void addBoat(Scanner keyboard, Fleet fleet) {

        String csvLine;

        System.out.printf(PROMPT_FORMAT, "Please enter the new boat CSV data");
        csvLine = keyboard.nextLine();
        fleet.addBoat(Boat.fromCSV(csvLine));

    } // end of addBoat

    /**
     * Removes the boat the user names.
     * @param keyboard The Scanner to read input from
     * @param fleet The fleet to remove the boat from
     */
    private static void removeBoat(Scanner keyboard, Fleet fleet) {

        String name;

        System.out.printf(PROMPT_FORMAT, "Which boat do you want to remove?");
        name = keyboard.nextLine();
        if (!fleet.removeBoat(name)) {
            System.out.println("Cannot find boat " + name);
        }

    } // end of removeBoat

    /**
     * Asks which boat to spend on and how much, then allows or refuses
     * the expense using the Commodore's policy.
     * @param keyboard The Scanner to read input from
     * @param fleet The fleet the boat is in
     */
    private static void requestExpense(Scanner keyboard, Fleet fleet) {

        String name;
        Boat boat;
        double amount;

        // Find the boat
        System.out.printf(PROMPT_FORMAT, "Which boat do you want to spend on?");
        name = keyboard.nextLine();
        boat = fleet.findBoat(name);

        if (boat == null) {
            System.out.println("Cannot find boat " + name);
        } else {
            // Get the amount, then let the boat check the policy
            System.out.printf(PROMPT_FORMAT, "How much do you want to spend?");
            amount = Double.parseDouble(keyboard.nextLine());
            if (boat.spend(amount)) {
                System.out.printf("Expense authorized, $%.2f spent.\n",
                        boat.getExpenses());
            } else {
                System.out.printf("Expense not permitted, only $%.2f left to spend.\n",
                        boat.getMoneyLeft());
            }
        }

    } // end of requestExpense

    /**
     * Loads the fleet from a CSV text file, one boat per line.
     * @param fileName The name of the CSV file
     * @return The fleet, or null if the file could not be read
     */
    private static Fleet loadFromCSV(String fileName) {

        Fleet fleet;
        BufferedReader reader;
        String line;

        fleet = new Fleet();
        try {
            reader = new BufferedReader(new FileReader(fileName));

            // Read each line and make a boat from it, until the end of file
            line = reader.readLine();
            while (line != null) {
                if (line.length() > 0) {
                    fleet.addBoat(Boat.fromCSV(line));
                }
                line = reader.readLine();
            }
            reader.close();
        } catch (IOException exception) {
            System.out.println("Error reading " + fileName + " : "
                    + exception.getMessage());
            return null;
        }

        return fleet;

    } // end of loadFromCSV

    /**
     * Loads the whole fleet from the db file in one go.
     * @param fileName The name of the db file
     * @return The fleet, or null if the file could not be read
     */
    private static Fleet loadFromDB(String fileName) {

        ObjectInputStream input;
        Fleet fleet;

        try {
            input = new ObjectInputStream(new FileInputStream(fileName));
            fleet = (Fleet) input.readObject();
            input.close();
        } catch (IOException exception) {
            System.out.println("Error reading " + fileName + " : "
                    + exception.getMessage());
            return null;
        } catch (ClassNotFoundException exception) {
            System.out.println("Error reading " + fileName + " : "
                    + exception.getMessage());
            return null;
        }

        return fleet;

    } // end of loadFromDB

    /**
     * Saves the whole fleet to the db file in one go. Writing the fleet
     * also writes every boat in it.
     * @param fleet The fleet to save
     * @param fileName The name of the db file
     */
    private static void saveToDB(Fleet fleet, String fileName) {

        ObjectOutputStream output;

        try {
            output = new ObjectOutputStream(new FileOutputStream(fileName));
            output.writeObject(fleet);
            output.close();
        } catch (IOException exception) {
            System.out.println("Error writing " + fileName + " : "
                    + exception.getMessage());
        }

    } // end of saveToDB

} // end of FleetManagementSystem
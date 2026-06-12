/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.mavenproject5;

import java.util.*;
import java.io.*;

public class Mavenproject5 {

    static Scanner input = new Scanner(System.in);

    static ArrayList<Message> sentMessages = new ArrayList<>();
    static ArrayList<Message> storedMessages = new ArrayList<>();

    static int totalMessagesSent = 0;

    public static void main(String[] args) {

        String firstname, lastname, username, password, cellnumber;

        // ================= REGISTRATION =================

        System.out.print("Enter First Name: ");
        firstname = input.nextLine();

        System.out.print("Enter Last Name: ");
        lastname = input.nextLine();

        do {
            System.out.print("Enter Username (_ and max 5 chars): ");
            username = input.nextLine();

            if (!checkUsername(username)) {
                System.out.println("Invalid username.");
            }

        } while (!checkUsername(username));

        do {
            System.out.print("Enter Password (8 chars, capital, number, special): ");
            password = input.nextLine();

            if (!checkPasswordComplexity(password)) {
                System.out.println("Invalid password.");
            }

        } while (!checkPasswordComplexity(password));

        do {
            System.out.print("Enter Cell Number (+27xxxxxxxxx): ");
            cellnumber = input.nextLine();

            if (!checkCellNumber(cellnumber)) {
                System.out.println("Invalid number.");
            }

        } while (!checkCellNumber(cellnumber));

        System.out.println("Registration successful!");

        // ================= LOGIN =================

        boolean loggedIn = false;
        int attempts = 3;

        while (attempts > 0) {

            System.out.print("Username: ");
            String loginUser = input.nextLine();

            System.out.print("Password: ");
            String loginPass = input.nextLine();

            if (loginUser(username, password, loginUser, loginPass)) {

                loggedIn = true;
                System.out.println("Welcome "
                        + firstname + " "
                        + lastname);
                break;

            } else {

                attempts--;
                System.out.println("Incorrect details. Attempts left: "
                        + attempts);
            }
        }

        if (!loggedIn) {
            System.out.println("Access denied.");
            return;
        }

        // ================= QUICKCHAT =================

        int choice;

        do {

            System.out.println("\n===== QUICKCHAT =====");
            System.out.println("1. Send Message");
            System.out.println("2. Show Sent Messages");
            System.out.println("3. Stored Messages Menu");
            System.out.println("4. Total Messages Sent");
            System.out.println("5. Quit");

            choice = Integer.parseInt(input.nextLine());

            switch (choice) {

                case 1:
                    sendMessages();
                    break;

                case 2:
                    showRecentMessages();
                    break;

                case 3:
                    storedMessagesMenu();
                    break;

                case 4:
                    System.out.println("Total Sent: "
                            + totalMessagesSent);
                    break;

                case 5:
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option.");
            }

        } while (choice != 5);
    }

    // ================= VALIDATION =================

    public static boolean checkUsername(String username) {
        return username.contains("_") && username.length() <= 5;
    }

    public static boolean checkPasswordComplexity(String password) {

        boolean upper = false;
        boolean number = false;
        boolean special = false;

        for (char c : password.toCharArray()) {

            if (Character.isUpperCase(c)) {
                upper = true;
            }

            if (Character.isDigit(c)) {
                number = true;
            }

            if (!Character.isLetterOrDigit(c)) {
                special = true;
            }
        }

        return password.length() >= 8
                && upper
                && number
                && special;
    }

    public static boolean checkCellNumber(String number) {
        return number.matches("\\+27\\d{9}");
    }

    public static boolean loginUser(
            String storedUser,
            String storedPass,
            String enteredUser,
            String enteredPass) {

        return storedUser.equals(enteredUser)
                && storedPass.equals(enteredPass);
    }

    // ================= SEND MESSAGE =================

    public static void sendMessages() {

        System.out.print("Recipient (+27123456789): ");
        String recipient = input.nextLine();

        if (!recipient.matches("\\+\\d{10,12}")) {
            System.out.println("Invalid recipient.");
            return;
        }

        System.out.print("Message (max 250 chars): ");
        String messageText = input.nextLine();

        if (messageText.length() > 250) {
            System.out.println("Message too long.");
            return;
        }

        String id = generateMessageID();

        String hash = createMessageHash(
                id,
                totalMessagesSent,
                messageText);

        Message msg = new Message(
                id,
                hash,
                recipient,
                messageText,
                "Pending");

        System.out.println("\n1. Send");
        System.out.println("2. Disregard");
        System.out.println("3. Store");

        int option = Integer.parseInt(input.nextLine());

        switch (option) {

            case 1:

                msg.status = "Sent";

                sentMessages.add(msg);

                totalMessagesSent++;

                System.out.println("Message sent.");
                break;

            case 2:

                msg.status = "Disregarded";

                System.out.println("Message discarded.");
                break;

            case 3:

                msg.status = "Stored";

                storedMessages.add(msg);

                storeMessage(msg);

                System.out.println("Message stored.");
                break;

            default:

                System.out.println("Invalid option.");
        }
    }

    // ================= REPORTING =================

    public static void showRecentMessages() {

        if (sentMessages.isEmpty()) {

            System.out.println("No messages sent.");
            return;
        }

        for (Message m : sentMessages) {

            System.out.println("\nID: " + m.messageID);
            System.out.println("Hash: " + m.messageHash);
            System.out.println("Recipient: " + m.recipient);
            System.out.println("Message: " + m.messageText);
        }
    }

    public static void storedMessagesMenu() {

        System.out.println("\na. Display Sender & Recipient");
        System.out.println("b. Longest Message");
        System.out.println("c. Search By ID");
        System.out.println("d. Search By Recipient");
        System.out.println("e. Delete By Hash");
        System.out.println("f. Full Report");

        String choice = input.nextLine();

        switch (choice.toLowerCase()) {

            case "a":

                for (Message m : storedMessages) {

                    System.out.println(
                            "ID: "
                            + m.messageID
                            + " Recipient: "
                            + m.recipient);
                }
                break;

            case "b":

                Message longest = null;

                for (Message m : storedMessages) {

                    if (longest == null
                            || m.messageText.length()
                            > longest.messageText.length()) {

                        longest = m;
                    }
                }

                if (longest != null) {

                    System.out.println(
                            longest.messageText);
                }
                break;

            case "c":

                System.out.print("Enter ID: ");

                String id = input.nextLine();

                for (Message m : storedMessages) {

                    if (m.messageID.equals(id)) {

                        System.out.println(
                                m.messageText);
                    }
                }
                break;

            case "d":

                System.out.print("Recipient: ");

                String rec = input.nextLine();

                for (Message m : storedMessages) {

                    if (m.recipient.equals(rec)) {

                        System.out.println(
                                m.messageText);
                    }
                }
                break;

            case "e":

                System.out.print("Hash: ");

                String hash = input.nextLine();

                storedMessages.removeIf(
                        m -> m.messageHash.equals(hash));

                System.out.println("Deleted.");
                break;

            case "f":

                for (Message m : sentMessages) {

                    System.out.println("\n----------------");
                    System.out.println("ID: " + m.messageID);
                    System.out.println("Hash: " + m.messageHash);
                    System.out.println("Recipient: " + m.recipient);
                    System.out.println("Message: " + m.messageText);
                    System.out.println("Status: " + m.status);
                }

                for (Message m : storedMessages) {

                    System.out.println("\n----------------");
                    System.out.println("ID: " + m.messageID);
                    System.out.println("Hash: " + m.messageHash);
                    System.out.println("Recipient: " + m.recipient);
                    System.out.println("Message: " + m.messageText);
                    System.out.println("Status: " + m.status);
                }
                break;
        }
    }

    // ================= HELPERS =================

    public static String generateMessageID() {

        Random random = new Random();

        long number = 1000000000L
                + (long) (random.nextDouble()
                * 9000000000L);

        return String.valueOf(number);
    }

    public static String createMessageHash(
            String id,
            int number,
            String text) {

        String[] words = text.split(" ");

        return id.substring(0, 2)
                + ":"
                + number
                + ":"
                + words[0].toUpperCase()
                + words[words.length - 1].toUpperCase();
    }

    public static void storeMessage(Message msg) {

        try {

            FileWriter writer =
                    new FileWriter(
                            "storedMessages.txt",
                            true);

            writer.write(
                    msg.messageID
                    + "|"
                    + msg.messageHash
                    + "|"
                    + msg.recipient
                    + "|"
                    + msg.messageText
                    + "\n");

            writer.close();

        } catch (Exception e) {

            System.out.println("Error storing.");
        }
    }
}

class Message {

    String messageID;
    String messageHash;
    String recipient;
    String messageText;
    String status;

    public Message(
            String messageID,
            String messageHash,
            String recipient,
            String messageText,
            String status) {

        this.messageID = messageID;
        this.messageHash = messageHash;
        this.recipient = recipient;
        this.messageText = messageText;
        this.status = status;
    }
}

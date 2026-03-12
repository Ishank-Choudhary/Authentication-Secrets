package com.legacy.inventory.util;

import java.util.Scanner;

public class ConsoleHelper {
    private final Scanner scanner;

    public ConsoleHelper() {
        this.scanner = new Scanner(System.in);
    }

    public void printHeader(String title) {
        System.out.println("\n========================================");
        System.out.println(title);
        System.out.println("========================================");
    }

    public void printLine(String value) {
        System.out.println(value);
    }

    public String readString(String prompt) {
        System.out.print(prompt + ": ");
        return scanner.nextLine();
    }

    public int readInt(String prompt) {
        while (true) {
            try {
                String input = readString(prompt);
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printLine("Invalid integer. Please try again.");
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            try {
                String input = readString(prompt);
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                printLine("Invalid decimal number. Please try again.");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            String value = readString(prompt + " (y/n)");
            if ("y".equalsIgnoreCase(value) || "yes".equalsIgnoreCase(value)) {
                return true;
            }
            if ("n".equalsIgnoreCase(value) || "no".equalsIgnoreCase(value)) {
                return false;
            }
            printLine("Invalid answer. Enter y or n.");
        }
    }

    public void close() {
        scanner.close();
    }
}

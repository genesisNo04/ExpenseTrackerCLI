package org.example;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static ExpenseService expenseService = new ExpenseService();

    /**
     * main take in the argument and check if the option are correct
     * This is for control the main flow of the CLI app
     * @param args
     */
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: expense-tracker command --description <desc> --amount <amount>" );
            return;
        }

        String command = args[0];

        switch (command) {
            case "add":
                handleAddCommand(args);
                break;
            case "list":
                handleList();
                break;
            case "summary":
                handleSummary(args);
                break;
            case "delete":
                handleDelete(args);
                break;
            case "update":
                handleUpdate(args);
                break;
            case "help":
                System.out.println("Available commands:");
                System.out.println("  add --description <description> --amount <amount>                 - Add an expense");
                System.out.println("  list                                                              - List all expense");
                System.out.println("  update --id <id> --description <description> --amount <amount>    - List all expense");
                System.out.println("  delete --id <id>                                                  - delete an expense");
                System.out.println("  summary --month <month>                                           - total expense of a month");
                System.out.println("  summary                                                           - total expense ");
                System.out.println("  help          - Show help");
                break;
            default:
        }

    }

    /**
     * handleAddCommand take in the argument and check if the option are correct
     * If option are correct then process with checking the value for the option
     * If the value are correct then print out the current option
     * @param args
     */
    private static void handleAddCommand(String[] args) {
        String description = null;
        Double amount = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--description":
                    if (i + 1 < args.length) {
                        description = args[i + 1];
                        i++;
                    } else {
                        System.out.println("Error: missing value for --description");
                        return;
                    }
                    break;
                case "--amount":
                    if (i + 1 < args.length) {
                        try {
                            amount = Double.parseDouble(args[i + 1]);
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Invalid number for --amount");
                            return;
                        }
                        i++;
                    } else {
                        System.out.println("Error: missing value for --amount");
                        return;
                    }
                    break;
                default:
                    System.out.println("Unknown option: " + args[i]);
                    return;
            }
        }

        if (description == null || amount == null) {
            System.out.println("Error: --description and --amount are required");
            return;
        }

        Expense expense = new Expense();
        expense.setAmount(amount);
        expense.setDescription(description);
        expense.setCreatedAt(LocalDateTime.now());
        expenseService.addExpense(expense);

        System.out.println("Adding expense:");
        System.out.println("Description: " + description);
        System.out.println("Amount: " + amount);
    }

    /**
     * handleDelete take in the argument and check if the option are correct
     * If option are correct then process with checking the value for the option
     * If the value are correct then print out the current option
     * @param args
     */
    private static void handleDelete(String[] args) {
        Long id = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[1]) {
                case "--id":
                    if (i + 1 < args.length) {
                        try {
                            id = Long.parseLong(args[i + 1]);
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Invalid number for --id");
                            return;
                        }
                        i++;
                    } else {
                        System.out.println("Missing number for --id");
                        return;
                    }
                    break;
                default:
                    System.out.println("Error: there is no option: " + args[1]);
                    return;
            }
        }

        expenseService.deleteExpense(id);
    }

    /**
     * handleUpdate take in the argument and check if the option are correct
     * If option are correct then process with checking the value for the option
     * If the value are correct then print out the current option
     * id is require, and one of the two description or amount is required
     * if both description or amount is not there send error
     * @param args
     */
    private static void handleUpdate(String[] args) {
        Long id = null;
        String description = null;
        Double amount = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--id":
                    if (i + 1 < args.length) {
                        try {
                            id = Long.parseLong(args[i + 1]);
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Invalid number for --id");
                            return;
                        }
                        i++;
                    } else {
                        System.out.println("Missing number for --id");
                        return;
                    }
                    break;
                case "--description":
                    if (i + 1 < args.length) {
                        description = args[i + 1];
                        i++;
                    } else {
                        System.out.println("Missing description for --description");
                        return;
                    }
                    break;
                case "--amount":
                    if (i + 1 < args.length) {
                        try {
                            amount = Double.parseDouble(args[i + 1]);
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Invalid amount for --amount");
                            return;
                        }
                        i++;
                    } else {
                        System.out.println("Missing amount for --amount");
                        return;
                    }
                    break;
                default:
                    System.out.println("Error: there is no option: " + args[1]);
                    return;
            }
        }

        if (id == null) {
            System.out.println("Error: --id is required");
            return;
        }

        if (description == null && amount == null) {
            System.out.println("Error: You must provide at least one of --description or --amount");
            return;
        }

        expenseService.updateExpense(id, description, amount);

        System.out.println("Updating expense for ID: " + id);
        if (description != null) {
            System.out.println("New Description: " + description);
        }
        if (amount != null) {
            System.out.println("New Amount: " + amount);
        }
    }

    /**
     * handleSummary take in the argument and check if the option are correct
     * If option are correct then process with checking the value for the option
     * If the value are correct then print out the current option
     * @param args
     */
    private static void handleSummary(String[] args) {
        List<Expense> currentList = expenseService.loadExpense();

        Integer month = null;

        for (int i = 1; i < args.length; i++) {
            switch (args[1]) {
                case "--month":
                    if (i + 1 < args.length) {
                        try {
                            month = Integer.parseInt(args[i + 1]);
                        } catch (NumberFormatException e) {
                            System.out.println("Error: Invalid number for --month");
                            return;
                        }
                        i++;
                    } else {
                        System.out.println("Missing month number for --month");
                        return;
                    }
                    break;
                default:
                    System.out.println("Error: there is no option: " + args[1]);
                    return;
            }
        }

        double total = 0;

        if (month == null) {
            for (Expense expense : currentList) {
                total += expense.getAmount();
            }
            System.out.println("Total expense: " + total);
        } else {
            for (Expense expense : currentList) {
                if (expense.getCreatedAt().getMonthValue() == month) {
                    total += expense.getAmount();
                }
            }

            System.out.println("Total expense for " + Month.of(month)  + ": " + total);
        }
    }

    /**
     * handleList does not take any param
     * if user use list, print out all the current expense
     */
    private static void handleList() {
        List<Expense> currentList = expenseService.loadExpense();

        for (Expense expense : currentList) {
            System.out.println(expense);
        }

    }
}
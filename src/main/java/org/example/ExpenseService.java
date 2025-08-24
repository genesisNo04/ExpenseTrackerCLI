package org.example;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseService {

    /**
     * JSON file for persist data
     */
    private static final String JSON_FILE = "expenses.json";

    /**
     * Mapper for mapping java object to json
     */
    private static final ObjectMapper mapper;

    /**
     * Initialize the mapper for json format
     */
    static {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /**
     * LoadExpense method for loading all the record in the stored file
     * this method use the readValue method from jackson library to read the value from the file in first param
     * the second param is for telling jackson to deserialize JSON into a list of expense object, reserving generics
     * @return a List of Expense objects representing all expenses currently stored.
     *         Returns an empty list if the file does not exist, is empty, or an error occurs.
     */
    public List<Expense> loadExpense() {
        File file = new File(JSON_FILE);

        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try {
            return mapper.readValue(file, new TypeReference<List<Expense>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * addList is used to write a list of expense to json file to persist the data
     * this method use the mapper to write the object to json file
     * writerWithDefaultPrettyPrinter() will serialize the java object to JSON format and make it pretty
     * make the json object easy for reader to read
     * @param listExpense
     */
    public void addList(List<Expense> listExpense) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(JSON_FILE), listExpense);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Take in a new expense, load the current list of expense and add new expense
     * Then use addList method to persit the data
     * @param expense
     */
    public void addExpense(Expense expense) {
        List<Expense> currentList = loadExpense();
        if (currentList.isEmpty()) {
            expense.setId(1L);
        } else {
            Long id = currentList.get(currentList.size() - 1).getId();
            expense.setId(id + 1);
        }

        currentList.add(expense);
        addList(currentList);
    }

    /**
     * Take in a new description and amount of the expense and update
     * Then use addList method to persist the data
     * @param id id of the expense
     * @param description description of the expense
     * @param amount amount of the expense
     */
    public void updateExpense(Long id, String description, Double amount) {
        List<Expense> currentList = loadExpense();
        Expense expense = currentList.stream().filter(exp -> exp.getId().equals(id)).findFirst().orElse(null);
        if (expense == null) {
            System.out.println("Expense not found with id: " + id);
        } else {
            if (!(description == null)) {
                expense.setDescription(description);
            }

            if (!(amount == null)) {
                expense.setAmount(amount);
            }
        }

        addList(currentList);
    }

    /**
     * deleteExpense Take in an id, if found remove the expense
     * Then use addList method to persist the data
     * @param id id of the expense
     */
    public void deleteExpense(Long id) {
        List<Expense> currentList = loadExpense();
        Expense expense = currentList.stream().filter(exp -> exp.getId().equals(id)).findFirst().orElse(null);

        if (expense == null) {
            System.out.println("Expense not found with id: " + id);
        } else {
            currentList.remove(expense);
        }
        addList(currentList);
    }
}

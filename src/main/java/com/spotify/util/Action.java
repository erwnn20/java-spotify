package com.spotify.util;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * The {@code Action} class represents a user interface prompt that displays a message
 * and a list of options to the user, allowing them to make a selection.
 * This class provides methods to manage the list of options and retrieve the user's choice.
 */
public class Action {
    private String message;
    private List<String> list;

    /**
     * Constructs an empty {@code Action} with no message and an empty list of options.
     */
    public Action() {
        this.setList(new ArrayList<>());
    }

    /**
     * Constructs an {@code Action} with the specified message and an empty list of options.
     *
     * @param message the message to be displayed to the user
     */
    public Action(String message) {
        this.setMessage(message);
        this.setList(new ArrayList<>());
    }

    /**
     * Constructs an {@code Action} with the specified list of options and no message.
     *
     * @param list the list of options to be displayed to the user
     */
    public Action(List<String> list) {
        this.setList(list);
    }

    /**
     * Constructs an {@code Action} with the specified message and list of options.
     *
     * @param message the message to be displayed to the user
     * @param list    the list of options to be displayed to the user
     */
    public Action(String message, List<String> list) {
        this.setMessage(message);
        this.setList(list);
    }

    /**
     * @return the list of options
     */
    public List<String> getList() {
        return list;
    }

    /**
     * Sets the list of options.
     *
     * @param list the new list of options
     */
    public void setList(List<String> list) {
        this.list = list;
    }

    /**
     * @return the message to be displayed to the user
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the message to be displayed to the user.
     *
     * @param message the new message to be displayed to the user
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * @return the number of options in the list
     */
    public int size() {
        return this.getList().size();
    }

    /**
     * @param index index of the option to return
     * @return the option at the specified position in the list
     */
    public String get(int index) {
        return this.getList().get(index);
    }

    /**
     * Appends the specified option to the end of the list.
     *
     * @param item option to be appended to the list
     */
    public void add(String item) {
        this.list.add(item);
    }

    /**
     * Displays the message and the list of options to the user, prompts the user to make a selection,
     * and returns the index of the selected option.
     *
     * @return the index of the selected option
     */
    public int select() {
        int index;
        do {
            System.out.println(this.getMessage());
            for (int i = 0; i < this.size(); i++)
                System.out.println("\t" + (i + 1) + " : " + this.get(i));
            System.out.print("-> ");
            Scanner input = new Scanner(System.in);

            try {
                index = input.nextInt() - 1;
                System.out.println();

                if (index < 0 || index >= this.size()) throw new InputMismatchException();

            } catch (InputMismatchException _) {
                System.out.println("please enter a valid index, between 1 and " + this.size());
                index = -1;
            }
        } while (index == -1);
        return index;
    }

}
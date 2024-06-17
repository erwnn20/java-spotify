package com.spotify.util;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Action {
    private String message;
    private List<String> list;

    public Action() {
        this.setList(new ArrayList<>());
    }

    public Action(String message) {
        this.setMessage(message);
        this.setList(new ArrayList<>());
    }

    public Action(List<String> list) {
        this.setList(list);
    }

    public Action(String message, List<String> list) {
        this.setMessage(message);
        this.setList(list);
    }

    public List<String> getList() {
        return list;
    }

    public void setList(List<String> list) {
        this.list = list;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int size() {
        return this.getList().size();
    }

    public String get(int index) {
        return this.getList().get(index);
    }

    public void add(String item) {
        this.list.add(item);
    }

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
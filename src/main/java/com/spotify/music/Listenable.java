package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Artist;

import java.util.InputMismatchException;
import java.util.Scanner;

public interface Listenable {
    String toSelect();
    void listen(Account executor, boolean random);
}

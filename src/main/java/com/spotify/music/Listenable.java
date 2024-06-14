package com.spotify.music;

import com.spotify.user.Account;

public interface Listenable {
    String toSelect();

    void listen(Account executor, boolean random);
}

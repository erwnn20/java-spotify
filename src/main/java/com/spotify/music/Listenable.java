package com.spotify.music;

import com.spotify.user.Account;

public interface Listenable {
    void listen(Account executor, boolean random);
}

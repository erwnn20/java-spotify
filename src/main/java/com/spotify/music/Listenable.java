package com.spotify.music;

import com.spotify.user.Account;

/**
 * This interface represents an entity that can be listened to.
 * It defines methods to get a select representation and to listen to it.
 */
public interface Listenable {
    /**
     * @return a string representation suitable for selecting this entity.
     */
    String toSelect();

    /**
     * Allows an executor to listen to this entity.
     *
     * @param executor the {@link Account} attempting to listen to this entity.
     * @param random   {@code true} if the entity should be selected randomly, {@code false} otherwise.
     */
    void listen(Account executor, boolean random);
}

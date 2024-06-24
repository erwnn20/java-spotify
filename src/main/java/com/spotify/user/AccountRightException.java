package com.spotify.user;

/**
 * Exception thrown to indicate that an operation related to {@link Account} rights is invalid.
 * <p>
 * This exception is typically thrown when an {@link Account} attempts to perform an action
 * for which it does not have sufficient rights or permissions.
 * </p>
 *
 * @see Exception
 */
public class AccountRightException extends Exception {
    /**
     * Constructs an {@link AccountRightException} with the specified detail message.
     *
     * @param message the detail message (which is saved for later retrieval by the
     *                {@link #getMessage()} method)
     * @see Exception
     */
    public AccountRightException(String message) {
        super(message);
    }
}

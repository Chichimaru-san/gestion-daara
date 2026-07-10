package sn.l2gl.hejg.daara.Exception;

public class TalibeDejaExistantException extends DaaraException {
    public TalibeDejaExistantException(String matricule) {
        super("Talibe  [" + matricule + "] existant");
    }

    // msg + cause
    public TalibeDejaExistantException(String matricule, Throwable cause) {
        super("Talibe  [" + matricule + "] existant", cause);
    }
}

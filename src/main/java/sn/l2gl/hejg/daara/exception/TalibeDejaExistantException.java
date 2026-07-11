package sn.l2gl.hejg.daara.exception;

public class TalibeDejaExistantException extends DaaraException {
    public TalibeDejaExistantException(String matricule) {
        super("Talibe  [" + matricule + "] existant");
    }

}

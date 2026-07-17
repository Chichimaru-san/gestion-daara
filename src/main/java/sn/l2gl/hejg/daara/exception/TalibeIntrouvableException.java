package sn.l2gl.hejg.daara.exception;

public class TalibeIntrouvableException extends DaaraException {
    public TalibeIntrouvableException(String matricule) {
        super("Aucun talibé pour le matricule : " + matricule);
    }
}

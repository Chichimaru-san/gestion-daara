package sn.l2gl.hejg.daara.exception;

public class TalibeIntrouvableException extends DaaraException {
    public TalibeIntrouvableException(String matricule) {
        super("Aucun talibé pour le matricule : " + matricule);
    }
//    public TalibeIntrouvableException(String matricule, Throwable cause) {
//        super("Aucun talibé pour le matricule : " + matricule, cause);
//    }
}

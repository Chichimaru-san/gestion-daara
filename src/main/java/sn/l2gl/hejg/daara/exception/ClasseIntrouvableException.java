package sn.l2gl.hejg.daara.exception;

public class ClasseIntrouvableException extends DaaraException {
    public ClasseIntrouvableException(String code) {
        super("Aucune Classe pour le code : "+code);
    }
}

package sn.l2gl.hejg.daara.Exception;

public class ClasseDejaExistantException extends DaaraException {
    public ClasseDejaExistantException(String code) {
        super("Deja une Classe avec un code : "+code);
    }
}

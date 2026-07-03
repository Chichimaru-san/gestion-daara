package sn.l2gl.hejg.daara.exception;

public class SuppressionImpossibleException extends DaaraException {
    public SuppressionImpossibleException(String code) {
        super("Impossible (La Classe accueille deja des Talibes) Code : "+code);
    }
}

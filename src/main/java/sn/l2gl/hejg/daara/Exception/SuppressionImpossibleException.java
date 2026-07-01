package sn.l2gl.hejg.daara.Exception;

public class SuppressionImpossibleException extends DaaraException {
    public SuppressionImpossibleException(String code) {
        super("Impossible (La Classe accueille deja des Talibes) Code : "+code);
    }
}

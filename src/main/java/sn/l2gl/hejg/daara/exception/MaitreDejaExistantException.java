package sn.l2gl.hejg.daara.exception;

public class MaitreDejaExistantException extends DaaraException {
    public MaitreDejaExistantException (String matricule){
        super("Maitre " + matricule + "deja existant");
    }


}

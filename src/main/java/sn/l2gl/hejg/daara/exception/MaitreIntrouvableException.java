package sn.l2gl.hejg.daara.exception;

public class MaitreIntrouvableException  extends DaaraException{
    public MaitreIntrouvableException (String matricule){
        super("Le Maitre "+ matricule + "est introuvable");
    }
}

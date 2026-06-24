package sn.l2gl.hejg.daara;

import sn.l2gl.hejg.daara.util.HibernateUtil;

public class Main {
    static void main(String[] args) {
        HibernateUtil.getSessionFactory();
        System.out.println("Daara project");
    }

}

package sn.l2gl.hejg.daara.view.ui.components;

import sn.l2gl.hejg.daara.view.ui.theme.CustomColors;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class CustomBorder extends TitledBorder {
    public CustomBorder(String title){
        super(title);
        setTitleFont(new Font("Segoe UI",Font.BOLD,11));


    }
}

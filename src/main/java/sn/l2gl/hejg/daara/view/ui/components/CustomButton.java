package sn.l2gl.hejg.daara.view.ui.components;

import sn.l2gl.hejg.daara.view.ui.theme.CustomColors;

import javax.swing.*;
import java.awt.*;

public class CustomButton extends JButton {
    public CustomButton(String title){
        super(title);
        setBackground(CustomColors.PRIMARY_COLOR);
        setFont(new Font("Segoe UI",Font.PLAIN,14));
        setForeground(CustomColors.TEXT_COLOR);
    }
}

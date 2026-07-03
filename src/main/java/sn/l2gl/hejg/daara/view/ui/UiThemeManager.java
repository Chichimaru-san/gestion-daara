package sn.l2gl.hejg.daara.view.ui;


import com.github.lgooddatepicker.components.DatePicker;
import sn.l2gl.hejg.daara.view.ui.theme.CustomColors;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

    public class UiThemeManager {

        public static void appliquerPanelPrincipal(JPanel panel) {
            panel.setBackground(Color.decode(CustomColors.BACKGROUND));
        }

        public static void appliquerPanelSecondaire(JPanel panel) {
            panel.setBackground(Color.decode(CustomColors.PANEL_BG));
        }

        public static void appliquerBouton(JButton button) {
            button.setBackground(Color.decode(CustomColors.BUTTON_BG));
            button.setForeground(Color.decode(CustomColors.BUTTON_TEXT));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public static void appliquerChampTexte(JTextField field) {
            field.setBackground(Color.decode(CustomColors.INPUT_BG));
            field.setForeground(Color.decode(CustomColors.TEXT_PRIMARY));
            field.setCaretColor(Color.decode(CustomColors.TEXT_PRIMARY));
            field.setBorder(BorderFactory.createLineBorder(
                    Color.decode(CustomColors.INPUT_BORDER)
            ));
        }

        public static void appliquerComboBox(JComboBox<?> combo) {
            combo.setBackground(Color.decode(CustomColors.COMBO_BG));
            combo.setForeground(Color.decode(CustomColors.TEXT_PRIMARY));
            combo.setBorder(BorderFactory.createLineBorder(
                    Color.decode(CustomColors.COMBO_BORDER)
            ));
        }

        public static void appliquerTable(JTable table) {
            table.setBackground(Color.WHITE);
            table.setForeground(Color.decode(CustomColors.TEXT_PRIMARY));
            table.setRowHeight(24);
            table.setGridColor(Color.decode(CustomColors.BORDER));
            table.setSelectionBackground(Color.decode(CustomColors.PRIMARY));
            table.setSelectionForeground(Color.WHITE);
        }

        public static void appliquerEnteteTable(JTable table) {
            JTableHeader header = table.getTableHeader();
            header.setBackground(Color.decode(CustomColors.PANEL_SOFT));
            header.setForeground(Color.decode(CustomColors.TEXT_PRIMARY));
            header.setBorder(BorderFactory.createEmptyBorder());
        }

        public static void appliquerScrollPane(JScrollPane scroll) {
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setBackground(Color.WHITE);
        }

        public static void appliquerDatePicker(DatePicker picker) {
            picker.getComponentDateTextField().setBackground(Color.decode(CustomColors.INPUT_BG));
            picker.getComponentDateTextField().setForeground(Color.decode(CustomColors.TEXT_PRIMARY));
            picker.getComponentDateTextField().setBorder(BorderFactory.createLineBorder(
                    Color.decode(CustomColors.INPUT_BORDER)
            ));
        }

        public static void appliquerTitre(Border border) {
            if (border instanceof javax.swing.border.TitledBorder titledBorder) {
                titledBorder.setTitleColor(Color.decode(CustomColors.TEXT_SECONDARY));
            }
        }
    }



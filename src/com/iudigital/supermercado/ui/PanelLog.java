package com.iudigital.supermercado.ui;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

/**
 * Panel de log con formato coloreado.
 * Extiende JScrollPane para contener un JTextPane con estilos.
 */
public class PanelLog extends JScrollPane {
    private final JTextPane textPane;
    private final StyleContext styleContext;
    private final Style estiloNormal;
    private final Style estiloExito;
    private final Style estiloError;
    private final Style estiloInfo;

    public PanelLog() {
        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        styleContext = StyleContext.getDefaultStyleContext();
        estiloNormal = styleContext.addStyle("normal", null);
        StyleConstants.setForeground(estiloNormal, Color.BLACK);
        
        estiloExito = styleContext.addStyle("exito", null);
        StyleConstants.setForeground(estiloExito, new Color(0, 100, 0)); // Verde oscuro
        
        estiloError = styleContext.addStyle("error", null);
        StyleConstants.setForeground(estiloError, Color.RED);
        
        estiloInfo = styleContext.addStyle("info", null);
        StyleConstants.setForeground(estiloInfo, Color.BLUE);
        
        textPane.setStyledDocument(new DefaultStyledDocument());
        setViewportView(textPane);
        setBorder(BorderFactory.createTitledBorder("📋 Registro de Simulación"));
    }

    public void appendNormal(String texto) {
        appendToPane(texto, estiloNormal);
    }

    public void appendExito(String texto) {
        appendToPane(texto, estiloExito);
    }

    public void appendError(String texto) {
        appendToPane(texto, estiloError);
    }

    public void appendInfo(String texto) {
        appendToPane(texto, estiloInfo);
    }

    private void appendToPane(String texto, Style style) {
        try {
            Document doc = textPane.getDocument();
            doc.insertString(doc.getLength(), texto, style);
            // Auto-scroll al final
            textPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    public void clear() {
        textPane.setText("");
    }
}
package transformador_coordenadas;

import javax.swing.*;
import java.awt.*;

import org.geotools.api.referencing.crs.CoordinateReferenceSystem;
import org.geotools.api.referencing.operation.MathTransform;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class CalculadoraUTM extends JFrame {

    private static final long serialVersionUID = 6663898930290296945L;
    
    private final Color BG_MAIN = new Color(18, 18, 18);
    private final Color BG_CARD = new Color(30, 30, 30);
    private final Color BG_INPUT = new Color(10, 10, 10);
    private final Color COLOR_TEXTO = new Color(230, 230, 230);
    private final Color COLOR_ACENTO = new Color(0, 255, 170);
    private final Color COLOR_BORDE = new Color(60, 60, 60);

    private JComboBox<String> cbSistemaOrigen;
    private JComboBox<String> cbSistemaDestino;

    private JTextField txtInX;
    private JTextField txtInY;
    
    private JTextField txtOutX;
    private JTextField txtOutY;

    private final Map<String, String> sistemasCRS = new LinkedHashMap<>();

    public CalculadoraUTM() {
        setTitle("SISTEMA DE CONVERSIÓN GEODÉSICA");
        setSize(780, 520);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BG_MAIN);

        sistemasCRS.put("Geográficas WGS84 (Lat/Lon)", "EPSG:4326");
        sistemasCRS.put("UTM WGS84 Zona 20 Sur", "EPSG:32720");

        initUI();
    }

    private void initUI() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(0, 25));
        panelPrincipal.setBackground(BG_MAIN);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel lblTitulo = new JLabel("CONVERSOR GEODÉSICO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_ACENTO);
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new GridLayout(1, 2, 25, 0));
        panelCentro.setBackground(BG_MAIN);

        JPanel panelOrigen = crearTarjeta("DATOS DE ORIGEN");
        cbSistemaOrigen = crearComboBox();
        
        txtInX = crearTextField();
        txtInY = crearTextField();

        agregarFila(panelOrigen, "SISTEMA DE ENTRADA", cbSistemaOrigen);
        panelOrigen.add(Box.createVerticalStrut(10));
        agregarFila(panelOrigen, "COORDENADA X/LON", txtInX);
        agregarFila(panelOrigen, "COORDENADA Y/LAT", txtInY);

        JPanel panelDestino = crearTarjeta("DATOS DE SALIDA");
        cbSistemaDestino = crearComboBox();
        cbSistemaDestino.setSelectedIndex(1);
        
        txtOutX = crearTextField();
        txtOutY = crearTextField();
        txtOutX.setEditable(false);
        txtOutY.setEditable(false);
        txtOutX.setForeground(COLOR_ACENTO);
        txtOutY.setForeground(COLOR_ACENTO);

        agregarFila(panelDestino, "SISTEMA DE SALIDA", cbSistemaDestino);
        panelDestino.add(Box.createVerticalStrut(10));
        agregarFila(panelDestino, "COORDENADA X/LON", txtOutX);
        agregarFila(panelDestino, "COORDENADA Y/LAT", txtOutY);

        panelCentro.add(panelOrigen);
        panelCentro.add(panelDestino);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);

        JPanel panelAbajo = new JPanel(new BorderLayout());
        panelAbajo.setBackground(BG_MAIN);
        
        JButton btnConvertir = new JButton("EJECUTAR CONVERSIÓN");
        btnConvertir.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnConvertir.setBackground(new Color(25, 115, 210));
        btnConvertir.setForeground(Color.BLACK);
        btnConvertir.setPreferredSize(new Dimension(100, 40));
        btnConvertir.setFocusPainted(false);
        btnConvertir.setBorder(BorderFactory.createEmptyBorder());
        btnConvertir.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnConvertir.addActionListener(e -> realizarConversion());

        panelAbajo.add(btnConvertir, BorderLayout.CENTER);
        panelPrincipal.add(panelAbajo, BorderLayout.SOUTH);

        add(panelPrincipal); 
    }

    private void realizarConversion() {
        try {
            String nombreOrigen = (String) cbSistemaOrigen.getSelectedItem();
            String nombreDestino = (String) cbSistemaDestino.getSelectedItem();
            
            String epsgOrigen = sistemasCRS.get(nombreOrigen);
            String epsgDestino = sistemasCRS.get(nombreDestino);

            CoordinateReferenceSystem crsOrigen = CRS.decode(epsgOrigen, true);
            CoordinateReferenceSystem crsDestino = CRS.decode(epsgDestino, true);

            MathTransform transformacion = CRS.findMathTransform(crsOrigen, crsDestino, false);

            double x = Double.parseDouble(txtInX.getText().trim().replace(",", "."));
            double y = Double.parseDouble(txtInY.getText().trim().replace(",", "."));

            Coordinate coordEntrada = new Coordinate(x, y);
            Coordinate coordSalida = new Coordinate();

            JTS.transform(coordEntrada, coordSalida, transformacion);

            if (epsgDestino.equals("EPSG:4326")) {
                txtOutX.setText(String.format(Locale.US, "%.6f", coordSalida.x));
                txtOutY.setText(String.format(Locale.US, "%.6f", coordSalida.y));
            } else {
                txtOutX.setText(String.format(Locale.US, "%.2f", coordSalida.x));
                txtOutY.setText(String.format(Locale.US, "%.2f", coordSalida.y));
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese números válidos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error en la transformación:\n" + ex.getMessage(), "Error GeoTools", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel crearTarjeta(String titulo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Color.WHITE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Short.MAX_VALUE, 1));
        sep.setForeground(COLOR_BORDE);
        sep.setBackground(COLOR_BORDE);
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(Box.createVerticalStrut(8));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(15));
        
        return panel;
    }

    private void agregarFila(JPanel panel, String texto, JComponent comp) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(new Color(150, 150, 150));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
        
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(comp);
        panel.add(Box.createVerticalStrut(15));
    }

    private JTextField crearTextField() {
        JTextField txt = new JTextField();
        txt.setBackground(BG_INPUT);
        txt.setForeground(COLOR_TEXTO);
        txt.setFont(new Font("Consolas", Font.PLAIN, 18));
        txt.setCaretColor(COLOR_ACENTO);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return txt;
    }

    private JComboBox<String> crearComboBox() {
        JComboBox<String> cb = new JComboBox<>(sistemasCRS.keySet().toArray(new String[0]));
        cb.setBackground(BG_INPUT);
        cb.setForeground(Color.BLACK);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
        ));
        return cb;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new CalculadoraUTM().setVisible(true);
        });
    }
}
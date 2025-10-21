import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class Main extends JFrame {
    private ArrayList<Estudiante> estudiantes;
    private DefaultTableModel modeloTablaIngreso;
    private DefaultTableModel modeloTablaResultados;
    private JTable tablaIngreso;
    private JTable tablaResultados;
    private JTextField txtBuscarEstudiante;
    private JTextArea txtEstadisticas;
    private GraficoTorta graficoTorta;
    private JPanel panelGraficoLineal;

    public Main() {
        estudiantes = new ArrayList<>();
        inicializarGUI();
    }

    private void inicializarGUI() {
        setTitle("Sistema de Gestión de Notas - Programación III");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setResizable(true);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        tabbedPane.addTab("Ingreso de Datos", crearPanelIngresoDatos());
        tabbedPane.addTab("Resultados", crearPanelResultados());
        tabbedPane.addTab("Historico", crearPanelHistorico());

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel crearPanelIngresoDatos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        panelControles.setBorder(BorderFactory.createTitledBorder("Configuracion"));

        panelControles.add(new JLabel("Estudiantes:"));
        JSpinner spinEstudiantes = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
        spinEstudiantes.setPreferredSize(new Dimension(80, 30));
        panelControles.add(spinEstudiantes);

        panelControles.add(new JLabel("Notas por Estudiante:"));
        JSpinner spinNotas = new JSpinner(new SpinnerNumberModel(4, 1, 20, 1));
        spinNotas.setPreferredSize(new Dimension(80, 30));
        panelControles.add(spinNotas);

        JButton btnCrearTabla = crearBoton("Crear Tabla", new Color(52, 152, 219));
        panelControles.add(btnCrearTabla);

        JButton btnCargarCSV = crearBoton("Cargar CSV", new Color(155, 89, 182));
        panelControles.add(btnCargarCSV);

        panel.add(panelControles, BorderLayout.NORTH);

        modeloTablaIngreso = new DefaultTableModel();
        tablaIngreso = new JTable(modeloTablaIngreso);
        tablaIngreso.setRowHeight(25);
        tablaIngreso.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaIngreso.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane scrollPane = new JScrollPane(tablaIngreso);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Datos de Estudiantes"));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnProcesar = crearBoton("Procesar Datos", new Color(46, 204, 113));
        JButton btnLimpiar = crearBoton("Limpiar", new Color(231, 76, 60));
        panelBotones.add(btnProcesar);
        panelBotones.add(btnLimpiar);
        panel.add(panelBotones, BorderLayout.SOUTH);

        btnCrearTabla.addActionListener(e -> crearTablaEducador(
                (int) spinEstudiantes.getValue(),
                (int) spinNotas.getValue()
        ));
        btnProcesar.addActionListener(e -> procesarDatos());
        btnLimpiar.addActionListener(e -> limpiarTabla());
        btnCargarCSV.addActionListener(e -> cargarDesdeCSV());

        return panel;
    }

    private JPanel crearPanelResultados() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        modeloTablaResultados = new DefaultTableModel(new String[]{"Nombre", "Promedio", "Estado"}, 0);
        tablaResultados = new JTable(modeloTablaResultados);
        tablaResultados.setRowHeight(25);
        tablaResultados.setFont(new Font("Arial", Font.PLAIN, 12));
        tablaResultados.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        scrollTabla.setBorder(BorderFactory.createTitledBorder(" Resultados Finales "));
        panel.add(scrollTabla, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout(15, 15));

        JPanel panelEstadisticas = new JPanel(new BorderLayout());
        panelEstadisticas.setBorder(BorderFactory.createTitledBorder(" Estadisticas "));
        txtEstadisticas = new JTextArea(6, 25);
        txtEstadisticas.setEditable(false);
        txtEstadisticas.setFont(new Font("Arial", Font.PLAIN, 14));
        txtEstadisticas.setLineWrap(true);
        JScrollPane scrollEstadisticas = new JScrollPane(txtEstadisticas);
        panelEstadisticas.add(scrollEstadisticas, BorderLayout.CENTER);

        graficoTorta = new GraficoTorta();
        JPanel panelGrafico = new JPanel(new BorderLayout());
        panelGrafico.setBorder(BorderFactory.createTitledBorder("Grafico de Desempenio"));
        panelGrafico.add(graficoTorta, BorderLayout.CENTER);

        panelInferior.add(panelEstadisticas, BorderLayout.WEST);
        panelInferior.add(panelGrafico, BorderLayout.CENTER);

        panel.add(panelInferior, BorderLayout.SOUTH);

        JPanel panelBotonExportar = new JPanel();
        JButton btnExportarCSV = crearBoton("Exportar a CSV", new Color(230, 126, 34));
        panelBotonExportar.add(btnExportarCSV);
        panel.add(panelBotonExportar, BorderLayout.NORTH);

        btnExportarCSV.addActionListener(e -> exportarACSV());

        return panel;
    }

    private JPanel crearPanelHistorico() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Consultar notas"));
        panelBusqueda.add(new JLabel("Nombre Estudiante:"));
        txtBuscarEstudiante = new JTextField(25);
        txtBuscarEstudiante.setFont(new Font("Arial", Font.PLAIN, 12));
        panelBusqueda.add(txtBuscarEstudiante);

        JButton btnMostrarHistorico = crearBoton("Mostrar Grafica", new Color(52, 152, 219));
        panelBusqueda.add(btnMostrarHistorico);
        panel.add(panelBusqueda, BorderLayout.NORTH);

        panelGraficoLineal = new JPanel();
        panelGraficoLineal.setLayout(new BorderLayout());
        panelGraficoLineal.setBorder(BorderFactory.createTitledBorder("Grafica XY - Historico de Notas"));
        panelGraficoLineal.setBackground(Color.WHITE);
        panel.add(panelGraficoLineal, BorderLayout.CENTER);

        btnMostrarHistorico.addActionListener(e -> mostrarHistorico());

        return panel;
    }

    private void crearTablaEducador(int numEstudiantes, int numNotas) {
        modeloTablaIngreso.setRowCount(0);
        modeloTablaIngreso.setColumnCount(0);

        modeloTablaIngreso.addColumn(" Nombre ");
        for (int i = 1; i <= numNotas; i++) {
            modeloTablaIngreso.addColumn(" Nota " + i);
        }

        for (int i = 0; i < numEstudiantes; i++) {
            Object[] fila = new Object[numNotas + 1];
            fila[0] = " Estudiante " + (i + 1);
            for (int j = 1; j <= numNotas; j++) {
                fila[j] = 0.0;
            }
            modeloTablaIngreso.addRow(fila);
        }
    }

    private void procesarDatos() {
        if (modeloTablaIngreso.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, " Por favor, cree una tabla primero ", " Advertencia ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        estudiantes.clear();

        for (int i = 0; i < modeloTablaIngreso.getRowCount(); i++) {
            String nombre = (String) modeloTablaIngreso.getValueAt(i, 0);
            ArrayList<Double> notas = new ArrayList<>();

            for (int j = 1; j < modeloTablaIngreso.getColumnCount(); j++) {
                Object valor = modeloTablaIngreso.getValueAt(i, j);
                if (valor != null && !valor.toString().isEmpty()) {
                    try {
                        double nota = Double.parseDouble(valor.toString());
                        if (nota < 0 || nota > 5) {
                            JOptionPane.showMessageDialog(this, " Las notas deben estar entre 0 y 5.0", "Error de validación", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        notas.add(nota);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, " Nota invalida en " + nombre, " Error ", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
            }

            if (!notas.isEmpty()) {
                estudiantes.add(new Estudiante(nombre, notas));
            }
        }

        if (estudiantes.isEmpty()) {
            JOptionPane.showMessageDialog(this, " No hay datos ", " Advertencia ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        actualizarResultados();
        JOptionPane.showMessageDialog(this, " Datos procesados correctamente\n" + estudiantes.size() + " estudiantes cargados ", "Exito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualizarResultados() {
        modeloTablaResultados.setRowCount(0);

        int aprobados = 0, reprobados = 0;

        for (Estudiante est : estudiantes) {
            double promedio = est.calcularPromedio();
            String estado = promedio >= 3.0 ? "APROBADO" : "REPROBADO";
            if (promedio >= 3.0) aprobados++;
            else reprobados++;

            modeloTablaResultados.addRow(new Object[]{
                    est.getNombre(),
                    String.format("%.2f", promedio),
                    estado
            });
        }

        actualizarEstadisticas(aprobados, reprobados);
        graficoTorta.actualizarDatos(aprobados, reprobados);
    }

    private void actualizarEstadisticas(int aprobados, int reprobados) {
        int total = aprobados + reprobados;
        double porcentajeAprobados = (double) aprobados / total * 100;
        double porcentajeReprobados = (double) reprobados / total * 100;

        String estadisticas = String.format(
                "             ---            \n" +
                        "TOTAL ESTUDIANTES: %d\n" +
                        "     ---              \n" +
                        "APROBADOS: %.1f%% (%d)\n" +
                        "REPROBADOS: %.1f%% (%d)\n" +
                        " ",
                total, porcentajeAprobados, aprobados,
                porcentajeReprobados, reprobados
        );

        txtEstadisticas.setText(estadisticas);
    }

    private void mostrarHistorico() {
        String nombreBusqueda = txtBuscarEstudiante.getText().trim();

        if (nombreBusqueda.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese un nombre de estudiante", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Estudiante encontrado = null;
        for (Estudiante est : estudiantes) {
            if (est.getNombre().equalsIgnoreCase(nombreBusqueda)) {
                encontrado = est;
                break;
            }
        }

        if (encontrado != null) {
            panelGraficoLineal.removeAll();
            GraficoLineal grafico = new GraficoLineal(encontrado);
            panelGraficoLineal.add(grafico, BorderLayout.CENTER);
            panelGraficoLineal.revalidate();
            panelGraficoLineal.repaint();
        } else {
            JOptionPane.showMessageDialog(this, " Estudiante '" + nombreBusqueda + "' no encontrado\n\nPor favor, intente con otro nombre", "Error", JOptionPane.ERROR_MESSAGE);
            txtBuscarEstudiante.setText("");
            txtBuscarEstudiante.requestFocus();
        }
    }

    private void cargarDesdeCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int resultado = fileChooser.showOpenDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            try (BufferedReader br = new BufferedReader(new FileReader(fileChooser.getSelectedFile()))) {
                modeloTablaIngreso.setRowCount(0);
                modeloTablaIngreso.setColumnCount(0);

                String primeraLinea = br.readLine();
                if (primeraLinea == null) {
                    JOptionPane.showMessageDialog(this, " El archivo vacio ", " Error ", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String[] encabezados = primeraLinea.split(",");
                for (String encabezado : encabezados) {
                    modeloTablaIngreso.addColumn(encabezado.trim());
                }

                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] datos = linea.split(",");
                    modeloTablaIngreso.addRow(datos);
                }

                JOptionPane.showMessageDialog(this, " Archivo CSV cargado correctamente ", " Exito ", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, " Error al cargar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportarACSV() {
        if (modeloTablaResultados.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para guardar. Ingrese los datos primero.", " Advertencia ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        int resultado = fileChooser.showSaveDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < modeloTablaIngreso.getColumnCount(); i++) {
                    sb.append(modeloTablaIngreso.getColumnName(i));
                    if (i < modeloTablaIngreso.getColumnCount() - 1) sb.append(",");
                }
                writer.println(sb.toString());

                for (int i = 0; i < modeloTablaIngreso.getRowCount(); i++) {
                    sb = new StringBuilder();
                    for (int j = 0; j < modeloTablaIngreso.getColumnCount(); j++) {
                        sb.append(modeloTablaIngreso.getValueAt(i, j));
                        if (j < modeloTablaIngreso.getColumnCount() - 1) sb.append(",");
                    }
                    writer.println(sb.toString());
                }

                writer.println();
                writer.println(" NOTAS FINALES ");
                writer.println(" Nombre,Promedio,Estado ");
                for (int i = 0; i < modeloTablaResultados.getRowCount(); i++) {
                    writer.println(modeloTablaResultados.getValueAt(i, 0) + "," +
                            modeloTablaResultados.getValueAt(i, 1) + "," +
                            modeloTablaResultados.getValueAt(i, 2));
                }

                JOptionPane.showMessageDialog(this, " Notas guardadas correctamente ", " Exito ", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, " Error al guardar notas " + ex.getMessage(), " Error ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarTabla() {
        modeloTablaIngreso.setRowCount(0);
        modeloTablaIngreso.setColumnCount(0);
        modeloTablaResultados.setRowCount(0);
        estudiantes.clear();
        txtEstadisticas.setText("");
        panelGraficoLineal.removeAll();
        panelGraficoLineal.repaint();
        JOptionPane.showMessageDialog(this, "Datos limpios", " Verificación ", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 12));
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(150, 35));
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorderPainted(false);
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(color.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(color);
            }
        });
        return boton;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}

class Estudiante {
    private String nombre;
    private ArrayList<Double> notas;

    public Estudiante(String nombre, ArrayList<Double> notas) {
        this.nombre = nombre;
        this.notas = new ArrayList<>(notas);
    }

    public String getNombre() {
        return nombre;
    }

    public ArrayList<Double> getNotas() {
        return notas;
    }

    public double calcularPromedio() {
        if (notas.isEmpty()) return 0;
        double suma = 0;
        for (double nota : notas) {
            suma += nota;
        }
        return suma / notas.size();
    }
}

class GraficoLineal extends JPanel {
    private Estudiante estudiante;

    public GraficoLineal(Estudiante estudiante) {
        this.estudiante = estudiante;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ArrayList<Double> notas = estudiante.getNotas();
        if (notas.isEmpty()) return;

        int margen = 80;
        int ancho = getWidth() - 2 * margen;
        int alto = getHeight() - 2 * margen;

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        String titulo = "Historia de Notas - " + estudiante.getNombre();
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(titulo, (getWidth() - fm.stringWidth(titulo)) / 2, 35);

        g2d.setStroke(new BasicStroke(3));
        g2d.setColor(new Color(50, 50, 50));
        g2d.drawLine(margen, getHeight() - margen, getWidth() - margen, getHeight() - margen);
        g2d.drawLine(margen, margen, margen, getHeight() - margen);

        g2d.setFont(new Font("Arial", Font.BOLD, 13));
        g2d.drawString("Número de notas", getWidth() / 2 - 80, getHeight() - 30);

        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        for (int i = 0; i <= 5; i++) {
            int y = getHeight() - margen - (i * alto) / 5;
            g2d.setColor(Color.BLACK);
            g2d.drawString(String.valueOf(i), margen - 40, y + 5);
            g2d.setColor(new Color(200, 200, 200));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawLine(margen, y, getWidth() - margen, y);
        }

        g2d.setColor(new Color(50, 150, 50));
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
        int yAprobacion = getHeight() - margen - (int) ((3.0 / 5.0) * alto);
        g2d.drawLine(margen, yAprobacion, getWidth() - margen, yAprobacion);
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        g2d.drawString("Min. aprobación (3.0)", margen + 10, yAprobacion - 8);

        g2d.setColor(new Color(30, 120, 200));
        g2d.setStroke(new BasicStroke(3));
        for (int i = 0; i < notas.size() - 1; i++) {
            int x1 = margen + (i * ancho) / (notas.size() - 1 > 0 ? notas.size() - 1 : 1);
            int y1 = getHeight() - margen - (int) ((notas.get(i) / 5.0) * alto);
            int x2 = margen + ((i + 1) * ancho) / (notas.size() - 1 > 0 ? notas.size() - 1 : 1);
            int y2 = getHeight() - margen - (int) ((notas.get(i + 1) / 5.0) * alto);
            g2d.drawLine(x1, y1, x2, y2);
        }

        g2d.setColor(new Color(220, 50, 50));
        for (int i = 0; i < notas.size(); i++) {
            int x = margen + (i * ancho) / (notas.size() - 1 > 0 ? notas.size() - 1 : 1);
            int y = getHeight() - margen - (int) ((notas.get(i) / 5.0) * alto);
            g2d.fillOval(x - 6, y - 6, 12, 12);
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.drawString(String.format("%.1f", notas.get(i)), x - 15, y - 15);
            g2d.setColor(new Color(220, 50, 50));
        }

        double promedio = estudiante.calcularPromedio();
        String estado = promedio >= 3.0 ? " APROBADO " : " REPROBADO ";
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.setColor(promedio >= 3.0 ? new Color(50, 150, 50) : new Color(220, 50, 50));
        g2d.drawString("Promedio: " + String.format("%.2f", promedio) + " - " + estado,
                getWidth() - 350, getHeight() - 50);
    }
}

class GraficoTorta extends JPanel {
    private int aprobados, reprobados;

    public GraficoTorta() {
        this.aprobados = 0;
        this.reprobados = 0;
        setBackground(Color.WHITE);
    }

    public void actualizarDatos(int aprobados, int reprobados) {
        this.aprobados = aprobados;
        this.reprobados = reprobados;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int total = aprobados + reprobados;
        if (total == 0) {
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            g2d.drawString("No hay datos para mostrar", getWidth() / 2 - 50, getHeight() / 2);
            return;
        }

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2 - 30;
        int radio = Math.min(getWidth(), getHeight()) / 3;

        double angloAprobados = (360.0 * aprobados) / total;

        g2d.setColor(new Color(76, 175, 80));
        g2d.fillArc(centerX - radio, centerY - radio, 2 * radio, 2 * radio, 0, (int) angloAprobados);

        g2d.setColor(new Color(244, 67, 54));
        g2d.fillArc(centerX - radio, centerY - radio, 2 * radio, 2 * radio, (int) angloAprobados, (int) (360 - angloAprobados));

        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(centerX - radio, centerY - radio, 2 * radio, 2 * radio);

        g2d.setFont(new Font("Arial", Font.BOLD, 13));
        double porcentajeAprobados = (100.0 * aprobados) / total;
        double porcentajeReprobados = (100.0 * reprobados) / total;

        int legendaY = centerY + radio + 60;

        g2d.setColor(new Color(76, 175, 80));
        g2d.fillRect(20, legendaY, 15, 15);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Aprobado :)   : " + String.format("%.1f%%", porcentajeAprobados), 40, legendaY + 12);

        g2d.setColor(new Color(244, 67, 54));
        g2d.fillRect(20, legendaY + 25, 15, 15);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Reprobado :(  : " + String.format("%.1f%%", porcentajeReprobados), 40, legendaY + 37);
    }
}

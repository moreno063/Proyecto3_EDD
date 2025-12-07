import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AlineacionCompletaFrame extends JFrame {
    private Alineador alineador;
    private JPanel panelPrincipal;
    private CardLayout cardLayout;
    private JPanel panelCards;
    private JLabel lblFormacionActual;
    private JTextArea taEstadisticas; // Referencia directa al área de texto
    
    public AlineacionCompletaFrame(Alineador alineador) {
        this.alineador = alineador;
        
        setTitle("🎯 Alineación Visual del Equipo");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initComponents();
        generarAlineacion("4-4-2");
    }
    
    private void initComponents() {
        setLayout(new BorderLayout());
        
        // Panel superior con título y formación actual
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(new Color(0, 70, 140));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel lblTitulo = new JLabel("⚽ ALINEACIÓN VISUAL DEL EQUIPO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial Black", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        
        lblFormacionActual = new JLabel("Formación: 4-4-2", SwingConstants.RIGHT);
        lblFormacionActual.setFont(new Font("Arial", Font.BOLD, 14));
        lblFormacionActual.setForeground(new Color(255, 255, 200));
        
        panelSuperior.add(lblTitulo, BorderLayout.CENTER);
        panelSuperior.add(lblFormacionActual, BorderLayout.EAST);
        
        // Panel central con CardLayout para cambiar formaciones
        panelCards = new JPanel();
        cardLayout = new CardLayout();
        panelCards.setLayout(cardLayout);
        
        // Panel de botones de formaciones
        JPanel panelFormaciones = crearPanelFormaciones();
        
        // Panel de estadísticas
        JPanel panelEstadisticas = crearPanelEstadisticas();
        
        // Organizar layout
        panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(panelCards, BorderLayout.CENTER);
        panelPrincipal.add(panelFormaciones, BorderLayout.SOUTH);
        
        // Usar JSplitPane para dividir campo y estadísticas
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelPrincipal, panelEstadisticas);
        splitPane.setDividerLocation(800); // Ancho del campo
        splitPane.setResizeWeight(0.8); // 80% para el campo, 20% para estadísticas
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelFormaciones() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] formaciones = {"4-4-2", "4-3-3", "3-5-2", "4-2-3-1", "3-4-3"};
        String[] iconos = {"📋", "🔢", "🎯", "⚙️", "🌟"};
        
        for (int i = 0; i < formaciones.length; i++) {
            JButton btn = new JButton(iconos[i] + " " + formaciones[i]);
            btn.setFont(new Font("Arial", Font.BOLD, 12));
            btn.setBackground(new Color(230, 240, 255));
            btn.setForeground(new Color(0, 70, 140));
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 200, 230), 2),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
            ));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            final String formacion = formaciones[i];
            btn.addActionListener(e -> generarAlineacion(formacion));
            
            panel.add(btn);
        }
        
        JButton btnCerrar = new JButton("✖ Cerrar");
        btnCerrar.setBackground(new Color(200, 50, 50));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnCerrar.addActionListener(e -> dispose());
        
        panel.add(btnCerrar);
        
        return panel;
    }
    
    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBackground(new Color(245, 250, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 230, 240), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblTitulo = new JLabel("📊 ESTADÍSTICAS", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(0, 80, 160));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        taEstadisticas = new JTextArea(); // Ahora es variable de instancia
        taEstadisticas.setEditable(false);
        taEstadisticas.setFont(new Font("Monospaced", Font.PLAIN, 11));
        taEstadisticas.setBackground(new Color(255, 253, 245));
        taEstadisticas.setBorder(BorderFactory.createLineBorder(new Color(220, 230, 240)));
        taEstadisticas.setText("Selecciona una formación para ver estadísticas...");
        
        JScrollPane scroll = new JScrollPane(taEstadisticas);
        
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void generarAlineacion(String formacion) {
        List<Jugador> once = alineador.recomendarOnce(formacion);
        List<Jugador> suplentes = alineador.recomendarSuplentesBalanceados(once, 7);
        
        // Actualizar label de formación
        lblFormacionActual.setText("Formación: " + formacion);
        
        // Crear panel del campo de fútbol
        CampoFutbolPanel campoPanel = new CampoFutbolPanel(once, suplentes, formacion);
        
        // Crear panel con información detallada
        JPanel panelInfo = crearPanelInformacion(once, suplentes, formacion);
        
        // Panel principal para esta formación
        JPanel panelFormacion = new JPanel(new BorderLayout());
        panelFormacion.add(campoPanel, BorderLayout.CENTER);
        panelFormacion.add(panelInfo, BorderLayout.SOUTH);
        
        // Agregar al CardLayout
        panelCards.add(panelFormacion, formacion);
        cardLayout.show(panelCards, formacion);
        
        // Actualizar estadísticas
        actualizarEstadisticas(once, suplentes);
    }
    
    private JPanel crearPanelInformacion(List<Jugador> once, List<Jugador> suplentes, String formacion) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Información de la formación
        JLabel lblInfo = new JLabel(
            "<html><div style='text-align: center;'>" +
            "<b>Formación " + formacion + "</b> | " +
            "Titulares: " + once.size() + " | " +
            "Suplentes: " + suplentes.size() + " | " +
            "Total: " + (once.size() + suplentes.size()) + " jugadores" +
            "</div></html>"
        );
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblInfo.setForeground(new Color(100, 100, 100));
        
        // Influencia total
        int influenciaTotal = 0;
        for (Jugador j : once) {
            influenciaTotal += j.getGoles() * 3 + j.getAsistencias() * 2 + j.getPasesClave();
        }
        
        JLabel lblInfluencia = new JLabel(
            "<html><div style='text-align: center; color: #0066cc;'>" +
            "Influencia total del equipo: <b>" + influenciaTotal + " puntos</b>" +
            "</div></html>"
        );
        lblInfluencia.setFont(new Font("Arial", Font.BOLD, 12));
        
        JPanel panelInfo = new JPanel(new GridLayout(2, 1, 5, 5));
        panelInfo.setBackground(new Color(240, 248, 255));
        panelInfo.add(lblInfo);
        panelInfo.add(lblInfluencia);
        
        panel.add(panelInfo, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void actualizarEstadisticas(List<Jugador> once, List<Jugador> suplentes) {
        StringBuilder sb = new StringBuilder();
        sb.append("═ ESTADÍSTICAS DEL EQUIPO ═\n\n");
        
        // Estadísticas de titulares
        sb.append("TITULARES (").append(once.size()).append("):\n");
        sb.append("────────────────────\n");
        
        int totalGoles = 0;
        int totalAsistencias = 0;
        int totalPasesClave = 0;
        int totalPartidos = 0;
        
        for (Jugador j : once) {
            totalGoles += j.getGoles();
            totalAsistencias += j.getAsistencias();
            totalPasesClave += j.getPasesClave();
            totalPartidos += j.getPartidosJugados();
            
            sb.append(String.format("#%02d %-15s G:%2d A:%2d PC:%2d\n",
                j.getDorsal(), getNombreCorto(j.getNombre()),
                j.getGoles(), j.getAsistencias(), j.getPasesClave()));
        }
        
        sb.append("\nSUPLENTES (").append(suplentes.size()).append("):\n");
        sb.append("────────────────────\n");
        
        for (Jugador j : suplentes) {
            totalGoles += j.getGoles();
            totalAsistencias += j.getAsistencias();
            totalPasesClave += j.getPasesClave();
            totalPartidos += j.getPartidosJugados();
            
            sb.append(String.format("#%02d %-15s G:%2d A:%2d PC:%2d\n",
                j.getDorsal(), getNombreCorto(j.getNombre()),
                j.getGoles(), j.getAsistencias(), j.getPasesClave()));
        }
        
        sb.append("\n═ TOTALES ═\n");
        sb.append("────────────────────\n");
        sb.append(String.format("Goles totales:     %d\n", totalGoles));
        sb.append(String.format("Asistencias total: %d\n", totalAsistencias));
        sb.append(String.format("Pases clave:       %d\n", totalPasesClave));
        sb.append(String.format("Partidos jugados:  %d\n", totalPartidos));
        
        double promedioGoles = totalPartidos > 0 ? (double) totalGoles / totalPartidos : 0;
        double promedioAsistencias = totalPartidos > 0 ? (double) totalAsistencias / totalPartidos : 0;
        
        sb.append("\n═ PROMEDIOS ═\n");
        sb.append("────────────────────\n");
        sb.append(String.format("Goles/partido:     %.2f\n", promedioGoles));
        sb.append(String.format("Asistencias/part:  %.2f\n", promedioAsistencias));
        
        // Actualizar directamente el área de texto
        taEstadisticas.setText(sb.toString());
    }
    
    private String getNombreCorto(String nombreCompleto) {
        if (nombreCompleto.length() <= 12) return nombreCompleto;
        
        String[] partes = nombreCompleto.split(" ");
        if (partes.length > 1) {
            return partes[partes.length - 1];
        }
        return nombreCompleto.substring(0, 10) + "..";
    }
}
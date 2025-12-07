import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class CampoFutbolPanel extends JPanel {
    private List<Jugador> once;
    private List<Jugador> suplentes;
    private String formacion;
    
    // Colores - CAMBIADO: Campo vertical (porterías en laterales)
    private final Color COLOR_CAMPO = new Color(0, 120, 0);
    private final Color COLOR_LINEAS = Color.WHITE;
    private final Color COLOR_AREA = new Color(0, 100, 0);
    private final Color COLOR_CIRCULO = Color.WHITE;
    private final Color COLOR_PORTERIA = Color.WHITE;
    
    // Posiciones del campo (coordenadas normalizadas 0-1) - AHORA VERTICAL
    // Formación 4-4-2
    private final double[][] posiciones442 = {
        // Portero (centro arriba)
        {0.5, 0.1},
        // Defensas (línea de 4)
        {0.2, 0.3}, {0.35, 0.3}, {0.65, 0.3}, {0.8, 0.3},
        // Medios (línea de 4)
        {0.15, 0.55}, {0.35, 0.55}, {0.65, 0.55}, {0.85, 0.55},
        // Delanteros (línea de 2)
        {0.35, 0.8}, {0.65, 0.8}
    };
    
    // Formación 4-3-3
    private final double[][] posiciones433 = {
        // Portero
        {0.5, 0.1},
        // Defensas
        {0.2, 0.25}, {0.35, 0.25}, {0.65, 0.25}, {0.8, 0.25},
        // Medios
        {0.25, 0.5}, {0.5, 0.5}, {0.75, 0.5},
        // Delanteros
        {0.2, 0.75}, {0.5, 0.75}, {0.8, 0.75}
    };
    
    // Formación 3-5-2
    private final double[][] posiciones352 = {
        // Portero
        {0.5, 0.1},
        // Defensas (3)
        {0.25, 0.25}, {0.5, 0.25}, {0.75, 0.25},
        // Medios (5)
        {0.1, 0.45}, {0.3, 0.45}, {0.5, 0.45}, {0.7, 0.45}, {0.9, 0.45},
        // Delanteros (2)
        {0.4, 0.75}, {0.6, 0.75}
    };
    
    // Formación 4-2-3-1
    private final double[][] posiciones4231 = {
        // Portero
        {0.5, 0.1},
        // Defensas
        {0.2, 0.25}, {0.35, 0.25}, {0.65, 0.25}, {0.8, 0.25},
        // Medios defensivos (2)
        {0.3, 0.45}, {0.7, 0.45},
        // Medios ofensivos (3)
        {0.2, 0.6}, {0.5, 0.6}, {0.8, 0.6},
        // Delantero (1)
        {0.5, 0.8}
    };
    
    // Formación 3-4-3
    private final double[][] posiciones343 = {
        // Portero
        {0.5, 0.1},
        // Defensas (3)
        {0.2, 0.25}, {0.5, 0.25}, {0.8, 0.25},
        // Medios (4)
        {0.15, 0.5}, {0.4, 0.5}, {0.6, 0.5}, {0.85, 0.5},
        // Delanteros (3)
        {0.2, 0.75}, {0.5, 0.75}, {0.8, 0.75}
    };

    public CampoFutbolPanel(List<Jugador> once, List<Jugador> suplentes, String formacion) {
        this.once = once;
        this.suplentes = suplentes;
        this.formacion = formacion;
        setBackground(new Color(240, 248, 255));
        setPreferredSize(new Dimension(900, 600));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Calcular dimensiones para campo y suplentes
        int width = getWidth();
        int height = getHeight();
        
        // Área para el campo (80% del ancho)
        int campoWidth = (int)(width * 0.8);
        int campoHeight = height - 100; // Dejar espacio para estadísticas abajo
        
        // Dibujar campo vertical
        dibujarCampoVertical(g2d, 0, 0, campoWidth, campoHeight);
        
        // Dibujar jugadores en el campo
        dibujarJugadoresEnCampo(g2d, 0, 0, campoWidth, campoHeight);
        
        // Dibujar suplentes en el lateral derecho (no superpuestos)
        dibujarSuplentesLateral(g2d, campoWidth, 0, width - campoWidth, height);
    }
    
    private void dibujarCampoVertical(Graphics2D g2d, int x, int y, int width, int height) {
        // Campo principal (verde)
        g2d.setColor(COLOR_CAMPO);
        g2d.fillRect(x, y, width, height);
        
        // Líneas blancas del perímetro
        g2d.setColor(COLOR_LINEAS);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(x, y, width, height);
        
        // Línea de medio campo (vertical)
        g2d.drawLine(x + width/2, y, x + width/2, y + height);
        
        // Círculo central
        int radioCirculo = Math.min(width, height) / 10;
        g2d.setColor(COLOR_CIRCULO);
        g2d.drawOval(x + width/2 - radioCirculo, 
                     y + height/2 - radioCirculo,
                     radioCirculo * 2, radioCirculo * 2);
        
        // Punto central
        g2d.fillOval(x + width/2 - 5, y + height/2 - 5, 10, 10);
        
        // Áreas pequeñas (porterías en los lados)
        int areaAncho = width / 6;
        int areaAlto = height / 4;
        
        // Área superior (portería superior)
        g2d.setColor(COLOR_AREA);
        g2d.drawRect(x + width/2 - areaAncho/2, y, areaAncho, areaAlto);
        
        // Área inferior (portería inferior)
        g2d.drawRect(x + width/2 - areaAncho/2, y + height - areaAlto, areaAncho, areaAlto);
        
        // Porterías (en los lados superior e inferior)
        g2d.setColor(COLOR_PORTERIA);
        g2d.setStroke(new BasicStroke(2));
        int porteriaAncho = areaAncho / 2;
        int porteriaAlto = 10;
        
        // Portería superior (centrada)
        g2d.drawRect(x + width/2 - porteriaAncho/2, y - porteriaAlto, 
                    porteriaAncho, porteriaAlto);
        
        // Portería inferior (centrada)
        g2d.drawRect(x + width/2 - porteriaAncho/2, y + height, 
                    porteriaAncho, porteriaAlto);
        
        // Dibujar césped (rayitas verticales)
        g2d.setColor(new Color(0, 140, 0, 80));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 15; i++) {
            int xLinea = x + (i * width / 15);
            g2d.drawLine(xLinea, y, xLinea, y + height);
        }
        
        // Dibujar césped (rayitas horizontales)
        for (int i = 0; i < 10; i++) {
            int yLinea = y + (i * height / 10);
            g2d.drawLine(x, yLinea, x + width, yLinea);
        }
    }
    
    private void dibujarJugadoresEnCampo(Graphics2D g2d, int campoX, int campoY, int campoWidth, int campoHeight) {
        if (once == null || once.isEmpty()) return;
        
        // Obtener posiciones según formación
        double[][] posiciones = getPosicionesFormacion();
        
        for (int i = 0; i < Math.min(once.size(), posiciones.length); i++) {
            Jugador jugador = once.get(i);
            double[] pos = posiciones[i];
            
            // Calcular posición en píxeles
            int x = campoX + (int)(pos[0] * campoWidth);
            int y = campoY + (int)(pos[1] * campoHeight);
            
            // Dibujar foto del jugador (círculo con foto)
            dibujarJugadorConFoto(g2d, jugador, x, y);
        }
    }
    
    private void dibujarJugadorConFoto(Graphics2D g2d, Jugador jugador, int x, int y) {
        int radio = 35; // Radio del círculo de la foto
        
        // Intentar cargar foto del jugador
        ImageIcon fotoJugador = null;
        String rutaFoto = jugador.getRutaFoto();
        
        if (rutaFoto != null && !rutaFoto.isEmpty()) {
            try {
                fotoJugador = new ImageIcon(rutaFoto);
            } catch (Exception e) {
                fotoJugador = null;
            }
        }
        
        // Fondo circular con color según posición
        Color colorPosicion = getColorPosicion(jugador.getPosicion());
        g2d.setColor(colorPosicion);
        g2d.fillOval(x - radio, y - radio, radio * 2, radio * 2);
        
        // Borde del círculo
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(x - radio, y - radio, radio * 2, radio * 2);
        
        // Dibujar foto si existe
        if (fotoJugador != null && fotoJugador.getImage() != null) {
            Image img = fotoJugador.getImage();
            // Crear imagen circular recortada
            Image circular = crearImagenCircular(img, radio * 2 - 4);
            g2d.drawImage(circular, x - radio + 2, y - radio + 2, null);
        } else {
            // Si no hay foto, mostrar iniciales o dorsal
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial Black", Font.BOLD, 16));
            String dorsal = String.valueOf(jugador.getDorsal());
            FontMetrics fm = g2d.getFontMetrics();
            int textX = x - fm.stringWidth(dorsal) / 2;
            int textY = y + fm.getAscent() / 2 - 2;
            g2d.drawString(dorsal, textX, textY);
        }
        
        // Nombre del jugador (debajo del círculo) - EN BLANCO
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        String nombreCorto = getNombreCorto(jugador.getNombre());
        FontMetrics fm = g2d.getFontMetrics();
        
        // Fondo semitransparente para el nombre
        int nombreWidth = fm.stringWidth(nombreCorto) + 4;
        int nombreHeight = fm.getHeight();
        g2d.setColor(new Color(0, 0, 0, 180)); // Negro semitransparente
        g2d.fillRect(x - nombreWidth/2, y + radio + 2, nombreWidth, nombreHeight);
        
        // Texto del nombre
        g2d.setColor(Color.WHITE);
        int textX = x - fm.stringWidth(nombreCorto) / 2;
        int textY = y + radio + fm.getAscent() + 2;
        g2d.drawString(nombreCorto, textX, textY);
        
        // Dorsal pequeño arriba del círculo
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        String dorsal = "#" + jugador.getDorsal();
        fm = g2d.getFontMetrics();
        g2d.setColor(Color.WHITE);
        
        // Fondo para el dorsal
        int dorsalWidth = fm.stringWidth(dorsal) + 6;
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(x - dorsalWidth/2, y - radio - fm.getHeight() - 2, dorsalWidth, fm.getHeight());
        
        // Texto del dorsal
        g2d.setColor(Color.WHITE);
        textX = x - fm.stringWidth(dorsal) / 2;
        textY = y - radio - 4;
        g2d.drawString(dorsal, textX, textY);
        
        // Emoji de posición (arriba del dorsal)
        String emoji = getEmojiPosicion(jugador.getPosicion());
        g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        fm = g2d.getFontMetrics();
        textX = x - fm.stringWidth(emoji) / 2;
        textY = y - radio - fm.getHeight() - 10;
        g2d.drawString(emoji, textX, textY);
    }
    
    private Image crearImagenCircular(Image imagenOriginal, int diametro) {
        // Crear imagen circular recortada
        java.awt.image.BufferedImage circular = new java.awt.image.BufferedImage(
            diametro, diametro, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        
        Graphics2D g2d = circular.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Crear clip circular
        Shape circulo = new Ellipse2D.Float(0, 0, diametro, diametro);
        g2d.setClip(circulo);
        
        // Dibujar imagen escalada
        Image escalada = imagenOriginal.getScaledInstance(diametro, diametro, Image.SCALE_SMOOTH);
        g2d.drawImage(escalada, 0, 0, null);
        
        g2d.dispose();
        return circular;
    }
    
    private void dibujarSuplentesLateral(Graphics2D g2d, int x, int y, int width, int height) {
        if (suplentes == null || suplentes.isEmpty()) return;
        
        // Fondo del panel de suplentes
        g2d.setColor(new Color(245, 250, 255));
        g2d.fillRect(x, y, width, height);
        
        // Borde
        g2d.setColor(new Color(200, 220, 240));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, width, height);
        
        // Título
        g2d.setColor(new Color(0, 80, 160));
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        String titulo = "SUPLENTES (" + suplentes.size() + ")";
        FontMetrics fm = g2d.getFontMetrics();
        int tituloX = x + (width - fm.stringWidth(titulo)) / 2;
        g2d.drawString(titulo, tituloX, y + 30);
        
        // Lista de suplentes con scroll virtual (máximo 10 visibles)
        int maxSuplentesVisibles = Math.min(suplentes.size(), 10);
        int espacioPorSuplente = (height - 60) / maxSuplentesVisibles;
        
        int posY = y + 60;
        
        for (int i = 0; i < maxSuplentesVisibles; i++) {
            if (i >= suplentes.size()) break;
            
            Jugador jugador = suplentes.get(i);
            
            // Fondo alternado para mejor legibilidad
            if (i % 2 == 0) {
                g2d.setColor(new Color(240, 245, 255));
            } else {
                g2d.setColor(Color.WHITE);
            }
            g2d.fillRect(x + 10, posY - 20, width - 20, espacioPorSuplente - 5);
            
            // Borde del item
            g2d.setColor(new Color(220, 230, 240));
            g2d.drawRect(x + 10, posY - 20, width - 20, espacioPorSuplente - 5);
            
            // Dorsal y nombre (a la izquierda)
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            String info = String.format("#%02d %s", 
                jugador.getDorsal(), getNombreCorto(jugador.getNombre()));
            g2d.drawString(info, x + 15, posY);
            
            // Estadísticas básicas (debajo del nombre)
            g2d.setColor(new Color(100, 100, 100));
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            String stats = String.format("G:%d A:%d PC:%d", 
                jugador.getGoles(), jugador.getAsistencias(), jugador.getPasesClave());
            g2d.drawString(stats, x + 15, posY + 15);
            
            // Emoji de posición (a la derecha, separado del texto)
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
            String emoji = getEmojiPosicion(jugador.getPosicion());
            int emojiX = x + width - 40; // Posición fija para el emoji
            
            // Posición con color (a la derecha, pero antes del emoji)
            Color colorPos = getColorPosicion(jugador.getPosicion());
            g2d.setColor(colorPos);
            g2d.setFont(new Font("Arial", Font.BOLD, 11));
            String posCorta = getPosicionCorta(jugador.getPosicion());
            
            // Calcular posición del texto para que no se superponga con el emoji
            FontMetrics fmPos = g2d.getFontMetrics();
            int posTextoX = emojiX - fmPos.stringWidth(posCorta) - 5; // 5px de separación
            
            g2d.drawString(posCorta, posTextoX, posY);
            
            // Dibujar el emoji (a la derecha del texto de posición)
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
            g2d.drawString(emoji, emojiX, posY);
            
            posY += espacioPorSuplente;
        }
        
        // Si hay más suplentes de los que caben, mostrar indicador
        if (suplentes.size() > maxSuplentesVisibles) {
            g2d.setColor(new Color(150, 150, 150));
            g2d.setFont(new Font("Arial", Font.ITALIC, 11));
            String mas = "... y " + (suplentes.size() - maxSuplentesVisibles) + " más";
            g2d.drawString(mas, x + width/2 - 30, height - 10);
        }
    }
    
    private double[][] getPosicionesFormacion() {
        switch(formacion) {
            case "4-4-2": return posiciones442;
            case "4-3-3": return posiciones433;
            case "3-5-2": return posiciones352;
            case "4-2-3-1": return posiciones4231;
            case "3-4-3": return posiciones343;
            default: return posiciones442;
        }
    }
    
    private Color getColorPosicion(String posicion) {
        switch(posicion) {
            case "PORTERO": return new Color(0, 100, 200); // Azul
            case "LATERAL IZQUIERDO": 
            case "LATERAL DERECHO": 
            case "CENTRAL": return new Color(0, 150, 0); // Verde
            case "MEDIOCENTRO": 
            case "INTERIOR": return new Color(255, 140, 0); // Naranja
            case "EXTREMO": 
            case "DELANTERO CENTRO": return new Color(200, 0, 0); // Rojo
            default: return new Color(100, 100, 100); // Gris
        }
    }
    
    private String getNombreCorto(String nombreCompleto) {
        if (nombreCompleto.length() <= 12) return nombreCompleto;
        
        // Tomar solo el apellido
        String[] partes = nombreCompleto.split(" ");
        if (partes.length > 1) {
            return partes[partes.length - 1];
        }
        return nombreCompleto.substring(0, 10) + "..";
    }
    
    private String getEmojiPosicion(String posicion) {
        switch(posicion) {
            case "PORTERO": return "🧤";
            case "LATERAL IZQUIERDO": return "⬅️";
            case "LATERAL DERECHO": return "➡️";
            case "CENTRAL": return "🛡️";
            case "MEDIOCENTRO": return "⚙️";
            case "INTERIOR": return "🎯";
            case "EXTREMO": return "⚡";
            case "DELANTERO CENTRO": return "⚽";
            default: return "👤";
        }
    }
    
    private String getPosicionCorta(String posicion) {
        switch(posicion) {
            case "PORTERO": return "POR";
            case "LATERAL IZQUIERDO": return "LI";
            case "LATERAL DERECHO": return "LD";
            case "CENTRAL": return "DFC";
            case "MEDIOCENTRO": return "MC";
            case "INTERIOR": return "INT";
            case "EXTREMO": return "EXT";
            case "DELANTERO CENTRO": return "DC";
            default: return posicion.length() > 3 ? posicion.substring(0, 3) : posicion;
        }
    }
}
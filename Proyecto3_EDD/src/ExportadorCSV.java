import java.io.*;
import java.util.List;

public class ExportadorCSV {
    
    public static void exportarTop5(AnalizadorEstadistico analizador, File archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            pw.println("Categoría,Posición,Jugador,Goles,Asistencias,PasesClave,Partidos,PosiciónJugador,Edad");
            
            // Goleadores
            List<Jugador> goleadores = analizador.topNGoleadores(5);
            for (int i = 0; i < goleadores.size(); i++) {
                Jugador j = goleadores.get(i);
                pw.println(String.format("Goleadores,%d,%s,%d,%d,%d,%d,%s,%d",
                    i+1, j.getNombre(), j.getGoles(), j.getAsistencias(),
                    j.getPasesClave(), j.getPartidosJugados(), j.getPosicion(), j.getEdad()));
            }
            
            // Asistentes
            List<Jugador> asistentes = analizador.topNAsistidores(5);
            for (int i = 0; i < asistentes.size(); i++) {
                Jugador j = asistentes.get(i);
                pw.println(String.format("Asistentes,%d,%s,%d,%d,%d,%d,%s,%d",
                    i+1, j.getNombre(), j.getGoles(), j.getAsistencias(),
                    j.getPasesClave(), j.getPartidosJugados(), j.getPosicion(), j.getEdad()));
            }
        }
    }
}
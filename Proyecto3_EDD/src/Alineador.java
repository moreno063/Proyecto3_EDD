import java.util.*;

public class Alineador {
    private GestorJugadores gestor;
    private AnalizadorEstadistico analizador;
    private HashMap<String, Formacion> formaciones = new HashMap<>();

    public Alineador(GestorJugadores gestor, AnalizadorEstadistico analizador) {
        this.gestor = gestor;
        this.analizador = analizador;
        // Formaciones tácticas
        formaciones.put("4-4-2", new Formacion(1, 4, 4, 2));
        formaciones.put("4-3-3", new Formacion(1, 4, 3, 3));
        formaciones.put("4-2-3-1", new Formacion(1, 4, 5, 1));
        formaciones.put("3-5-2", new Formacion(1, 3, 5, 2));
        formaciones.put("3-4-3", new Formacion(1, 3, 4, 3));
    }

    public Formacion getFormacion(String nombre) { return formaciones.get(nombre); }
    
    // Método para calcular influencia de un jugador
    private int calcularInfluencia(Jugador j) {
        return j.getGoles() * 3 + j.getAsistencias() * 2 + j.getPasesClave();
    }

    public List<Jugador> recomendarOnce(String nombre) {
        Formacion f = formaciones.get(nombre);
        if (f == null) return new ArrayList<>();
        
        List<Jugador> todos = new ArrayList<>(gestor.listarJugadores());
        
        // CRITERIO PRINCIPAL: INFLUENCIA (para todos los jugadores)
        Comparator<Jugador> cmpInfluencia = (a, b) -> 
            Integer.compare(calcularInfluencia(b), calcularInfluencia(a));
        
        // Filtrar por posiciones específicas
        List<Jugador> porteros = filterByPos(todos, "PORTERO");
        List<Jugador> lateralesIzq = filterByPos(todos, "LATERAL IZQUIERDO");
        List<Jugador> lateralesDer = filterByPos(todos, "LATERAL DERECHO");
        List<Jugador> centrales = filterByPos(todos, "CENTRAL");
        List<Jugador> mediocentros = filterByPos(todos, "MEDIOCENTRO");
        List<Jugador> interiores = filterByPos(todos, "INTERIOR");
        List<Jugador> extremos = filterByPos(todos, "EXTREMO");
        List<Jugador> delanterosCentro = filterByPos(todos, "DELANTERO CENTRO");
        
        // Ordenar TODOS por INFLUENCIA (descendente)
        porteros.sort(cmpInfluencia);
        lateralesIzq.sort(cmpInfluencia);
        lateralesDer.sort(cmpInfluencia);
        centrales.sort(cmpInfluencia);
        mediocentros.sort(cmpInfluencia);
        interiores.sort(cmpInfluencia);
        extremos.sort(cmpInfluencia);
        delanterosCentro.sort(cmpInfluencia);
        
        // Construir alineación según formación
        List<Jugador> once = new ArrayList<>();
        
        // 1. PORTERO (siempre 1)
        if (!porteros.isEmpty() && f.porteros > 0) {
            once.add(porteros.get(0));
        }
        
        // 2. DEFENSAS - Priorizar laterales específicos primero
        int defensasSeleccionados = 0;
        
        // Laterales izquierdos (máximo 1)
        if (!lateralesIzq.isEmpty() && defensasSeleccionados < f.defensas) {
            once.add(lateralesIzq.get(0));
            defensasSeleccionados++;
        }
        
        // Laterales derechos (máximo 1)
        if (!lateralesDer.isEmpty() && defensasSeleccionados < f.defensas) {
            once.add(lateralesDer.get(0));
            defensasSeleccionados++;
        }
        
        // Centrales (completar defensas)
        int centralesNecesarios = f.defensas - defensasSeleccionados;
        for (int i = 0; i < Math.min(centralesNecesarios, centrales.size()); i++) {
            once.add(centrales.get(i));
            defensasSeleccionados++;
        }
        
        // Si aún faltan defensas, usar cualquier defensor con más influencia
        if (defensasSeleccionados < f.defensas) {
            List<Jugador> todosDefensas = new ArrayList<>();
            todosDefensas.addAll(lateralesIzq);
            todosDefensas.addAll(lateralesDer);
            todosDefensas.addAll(centrales);
            todosDefensas.sort(cmpInfluencia);
            
            for (Jugador defensor : todosDefensas) {
                if (!once.contains(defensor) && defensasSeleccionados < f.defensas) {
                    once.add(defensor);
                    defensasSeleccionados++;
                }
            }
        }
        
        // 3. MEDIOCAMPISTAS
        int mediosSeleccionados = 0;
        
        // Primero mediocentros (jugadores de contención/creación)
        int mediocentrosNecesarios = Math.min(f.medios / 2, mediocentros.size());
        for (int i = 0; i < mediocentrosNecesarios; i++) {
            once.add(mediocentros.get(i));
            mediosSeleccionados++;
        }
        
        // Luego interiores (jugadores más ofensivos)
        int interioresNecesarios = f.medios - mediosSeleccionados;
        for (int i = 0; i < Math.min(interioresNecesarios, interiores.size()); i++) {
            once.add(interiores.get(i));
            mediosSeleccionados++;
        }
        
        // Si faltan medios, completar con cualquier mediocampista
        if (mediosSeleccionados < f.medios) {
            List<Jugador> todosMedios = new ArrayList<>();
            todosMedios.addAll(mediocentros);
            todosMedios.addAll(interiores);
            todosMedios.sort(cmpInfluencia);
            
            for (Jugador medio : todosMedios) {
                if (!once.contains(medio) && mediosSeleccionados < f.medios) {
                    once.add(medio);
                    mediosSeleccionados++;
                }
            }
        }
        
        // 4. DELANTEROS
        int delanterosSeleccionados = 0;
        
        // Primero delanteros centro (máximo según formación)
        int dcNecesarios = Math.min(f.delanteros, delanterosCentro.size());
        for (int i = 0; i < dcNecesarios; i++) {
            once.add(delanterosCentro.get(i));
            delanterosSeleccionados++;
        }
        
        // Luego extremos (completar formación)
        int extremosNecesarios = f.delanteros - delanterosSeleccionados;
        for (int i = 0; i < Math.min(extremosNecesarios, extremos.size()); i++) {
            once.add(extremos.get(i));
            delanterosSeleccionados++;
        }
        
        // Si faltan delanteros, usar cualquier atacante
        if (delanterosSeleccionados < f.delanteros) {
            List<Jugador> todosAtacantes = new ArrayList<>();
            todosAtacantes.addAll(delanterosCentro);
            todosAtacantes.addAll(extremos);
            todosAtacantes.sort(cmpInfluencia);
            
            for (Jugador atacante : todosAtacantes) {
                if (!once.contains(atacante) && delanterosSeleccionados < f.delanteros) {
                    once.add(atacante);
                    delanterosSeleccionados++;
                }
            }
        }
        
        return once;
    }

    private List<Jugador> filterByPos(List<Jugador> list, String pos) {
        List<Jugador> out = new ArrayList<>();
        for (Jugador j : list) {
            if (j.getPosicion().equalsIgnoreCase(pos)) {
                out.add(j);
            }
        }
        return out;
    }
    
    // Método para mostrar influencia en la alineación
    public String getOnceConInfluencia(List<Jugador> once) {
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════════════════════════════════════\n");
        sb.append("                      ALINEACIÓN RECOMENDADA                    \n");
        sb.append("══════════════════════════════════════════════════════════════════\n\n");
        
        int totalInfluencia = 0;
        for (int i = 0; i < once.size(); i++) {
            Jugador j = once.get(i);
            int influencia = calcularInfluencia(j);
            totalInfluencia += influencia;
            
            String posicionCorta = getPosicionCorta(j.getPosicion());
            
            sb.append(String.format("%2d. %-20s %-4s | Inf:%3d | G:%2d A:%2d PC:%2d\n",
                i + 1, j.getNombre(), posicionCorta, influencia,
                j.getGoles(), j.getAsistencias(), j.getPasesClave()));
        }
        
        sb.append("\n══════════════════════════════════════════════════════════════════\n");
        sb.append(String.format("Influencia total del equipo: %d puntos\n", totalInfluencia));
        sb.append(String.format("Promedio por jugador: %.1f puntos\n", 
            once.isEmpty() ? 0 : (double) totalInfluencia / once.size()));
        
        return sb.toString();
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
            default: return posicion.substring(0, Math.min(3, posicion.length()));
        }
    }
    
    // MÉTODO CORREGIDO: Recomendar suplentes EXCLUYENDO los titulares
    public List<Jugador> recomendarSuplentes(List<Jugador> titulares, int cantidad) {
        List<Jugador> todos = new ArrayList<>(gestor.listarJugadores());
        
        // EXCLUIR a los jugadores que ya están en el once titular
        List<Jugador> candidatosSuplentes = new ArrayList<>();
        for (Jugador j : todos) {
            boolean esTitular = false;
            for (Jugador titular : titulares) {
                if (j.getId() == titular.getId()) {
                    esTitular = true;
                    break;
                }
            }
            if (!esTitular) {
                candidatosSuplentes.add(j);
            }
        }
        
        // Ordenar por influencia descendente
        candidatosSuplentes.sort((a, b) -> 
            Integer.compare(calcularInfluencia(b), calcularInfluencia(a)));
        
        // Tomar los primeros 'cantidad' jugadores
        if (candidatosSuplentes.size() > cantidad) {
            return candidatosSuplentes.subList(0, cantidad);
        }
        return candidatosSuplentes;
    }
    
    // Método adicional: Recomendar suplentes balanceados (por posición)
    public List<Jugador> recomendarSuplentesBalanceados(List<Jugador> titulares, int cantidad) {
        List<Jugador> todos = new ArrayList<>(gestor.listarJugadores());
        
        // Excluir titulares
        List<Jugador> candidatos = new ArrayList<>();
        for (Jugador j : todos) {
            boolean esTitular = false;
            for (Jugador titular : titulares) {
                if (j.getId() == titular.getId()) {
                    esTitular = true;
                    break;
                }
            }
            if (!esTitular) {
                candidatos.add(j);
            }
        }
        
        // Ordenar por influencia
        candidatos.sort((a, b) -> 
            Integer.compare(calcularInfluencia(b), calcularInfluencia(a)));
        
        // Intentar tener un mix de posiciones (simplificado)
        // Priorizar: 1 portero, 2 defensas, 2 medios, 2 delanteros
        List<Jugador> suplentes = new ArrayList<>();
        Map<String, Integer> posicionesTomadas = new HashMap<>();
        posicionesTomadas.put("PORTERO", 0);
        posicionesTomadas.put("DEFENSA", 0); // LI, LD, CENTRAL
        posicionesTomadas.put("MEDIO", 0);   // MC, INTERIOR
        posicionesTomadas.put("DELANTERO", 0); // EXTREMO, DC
        
        for (Jugador j : candidatos) {
            if (suplentes.size() >= cantidad) break;
            
            String pos = j.getPosicion();
            String categoria = getCategoriaPosicion(pos);
            
            int maxPorCategoria = getMaximoPorCategoria(cantidad, categoria);
            
            if (posicionesTomadas.get(categoria) < maxPorCategoria) {
                suplentes.add(j);
                posicionesTomadas.put(categoria, posicionesTomadas.get(categoria) + 1);
            }
        }
        
        // Si aún faltan suplentes, completar sin restricciones
        if (suplentes.size() < cantidad) {
            for (Jugador j : candidatos) {
                if (suplentes.size() >= cantidad) break;
                if (!suplentes.contains(j)) {
                    suplentes.add(j);
                }
            }
        }
        
        return suplentes;
    }
    
    private String getCategoriaPosicion(String posicion) {
        switch(posicion) {
            case "PORTERO": return "PORTERO";
            case "LATERAL IZQUIERDO":
            case "LATERAL DERECHO":
            case "CENTRAL": return "DEFENSA";
            case "MEDIOCENTRO":
            case "INTERIOR": return "MEDIO";
            case "EXTREMO":
            case "DELANTERO CENTRO": return "DELANTERO";
            default: return "OTRO";
        }
    }
    
    private int getMaximoPorCategoria(int totalSuplentes, String categoria) {
        switch(categoria) {
            case "PORTERO": return 1; // Máximo 1 portero suplente
            case "DEFENSA": return Math.min(2, totalSuplentes / 2);
            case "MEDIO": return Math.min(2, totalSuplentes / 2);
            case "DELANTERO": return Math.min(2, totalSuplentes / 2);
            default: return totalSuplentes;
        }
    }
}
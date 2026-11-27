import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class JuegoLaboratorio13 extends JFrame {
    private static final int TAM = 10;
    private final Random azar = new Random();
    private final String[] reinos = {
        "Inglaterra", "Francia", "Sacro Imperio Romano Germanico",
        "Castilla-Aragon", "Moros"
    };
    private final String[] territorios = {
        "bosque", "campo abierto", "montaña", "desierto", "playa"
    };

    private Ejercito ejercito1;
    private Ejercito ejercito2;
    private Mapa mapa;
    private JButton[][] botonesMapa = new JButton[TAM][TAM];
    private JButton botonBatalla;
    private JButton botonActualizar;
    private JButton botonBuscar;
    private JButton botonHabilidad;
    private JTextField campoNombre;
    private JTextArea areaInformacion;
    private JLabel etiquetaTurno;
    private JComboBox<String> comboEjercito;
    private JCheckBox activarHabilidad;
    private JRadioButton modoEstrategico;
    private JRadioButton modoTactico;

    private Soldado seleccionado;
    private Ejercito ejercitoTurno;
    private boolean juegoTerminado;

    public JuegoLaboratorio13() {
        setTitle("Laboratorio 13 - Juego de estrategia y tactica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        crearEjercitos();
        crearInterfaz();
        actualizarPantalla();

        setMinimumSize(new Dimension(1050, 720));
        setLocationRelativeTo(null);
    }

    private void crearEjercitos() {
        String reino1 = reinos[azar.nextInt(reinos.length)];
        String reino2;
        do {
            reino2 = reinos[azar.nextInt(reinos.length)];
        } while (reino1.equals(reino2));

        ejercito1 = new Ejercito(reino1);
        ejercito2 = new Ejercito(reino2);
        mapa = new Mapa(territorios[azar.nextInt(territorios.length)]);
        generarSoldados(ejercito1, 1);
        generarSoldados(ejercito2, 2);
        aplicarBonificacion(ejercito1);
        aplicarBonificacion(ejercito2);
        ejercitoTurno = ejercito1;
    }

    private void generarSoldados(Ejercito ejercito, int numeroEjercito) {
        int cantidad = 1 + azar.nextInt(10);
        for (int i = 0; i < cantidad; i++) {
            int fila;
            int columna;
            do {
                fila = azar.nextInt(TAM);
                columna = azar.nextInt(TAM);
            } while (!mapa.libre(fila, columna));

            Soldado soldado;
            boolean especial = (i == cantidad - 1 && azar.nextInt(4) == 0);
            if (especial) {
                soldado = crearUnidadEspecial(ejercito.getReino(), i,
                        numeroEjercito, fila, columna);
            } else {
                int tipo = azar.nextInt(4);
                String nombre = "Unidad" + i + "E" + numeroEjercito;
                if (tipo == 0) {
                    soldado = new Espadachin(nombre, ejercito.getReino(), fila, columna);
                } else if (tipo == 1) {
                    soldado = new Arquero(nombre, ejercito.getReino(), fila, columna);
                } else if (tipo == 2) {
                    soldado = new Caballero(nombre, ejercito.getReino(), fila, columna);
                } else {
                    soldado = new Lancero(nombre, ejercito.getReino(), fila, columna);
                }
            }
            ejercito.agregar(soldado);
            mapa.colocar(soldado);
        }
    }

    private Soldado crearUnidadEspecial(String reino, int indice,
            int numeroEjercito, int fila, int columna) {
        String tipo;
        String arma;
        int vida;

        if (reino.equals("Inglaterra")) {
            tipo = "Espadachin Real";
            arma = "cuchillos";
            vida = 12;
        } else if (reino.equals("Francia")) {
            tipo = "Caballero Franco";
            arma = "lanzas";
            vida = 15;
        } else if (reino.startsWith("Sacro")) {
            tipo = "Espadachin Teutonico";
            arma = "jabalina";
            vida = 13;
        } else if (reino.equals("Castilla-Aragon")) {
            tipo = "Espadachin Conquistador";
            arma = "hachas";
            vida = 14;
        } else {
            tipo = "Caballero Moro";
            arma = "flechas";
            vida = 13;
        }

        String nombre = tipo.replace(' ', '_') + indice + "E" + numeroEjercito;
        return new UnidadEspecial(nombre, reino, tipo, vida, arma, fila, columna);
    }

    private void aplicarBonificacion(Ejercito ejercito) {
        String reino = ejercito.getReino();
        String territorio = mapa.getTerritorio();
        boolean tieneBonus =
                (reino.equals("Inglaterra") && territorio.equals("bosque"))
                || (reino.equals("Francia") && territorio.equals("campo abierto"))
                || (reino.equals("Castilla-Aragon") && territorio.equals("montaña"))
                || (reino.equals("Moros") && territorio.equals("desierto"))
                || (reino.startsWith("Sacro") &&
                    (territorio.equals("bosque") || territorio.equals("playa")
                    || territorio.equals("campo abierto")));

        if (tieneBonus) {
            for (Soldado soldado : ejercito.getSoldados()) {
                soldado.recuperar(1);
            }
        }
    }

    private void crearInterfaz() {
        JPanel panelSuperior = new JPanel(new BorderLayout());
        JLabel titulo = new JLabel("VIDEOJUEGO DE ESTRATEGIA Y TACTICA", SwingConstants.CENTER);
        titulo.setForeground(new Color(25, 55, 100));
        panelSuperior.add(titulo, BorderLayout.NORTH);

        etiquetaTurno = new JLabel("Turno: " + ejercitoTurno.getReino(), SwingConstants.CENTER);
        panelSuperior.add(etiquetaTurno, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelMapa = new JPanel(new GridLayout(TAM, TAM, 2, 2));
        panelMapa.setBorder(BorderFactory.createTitledBorder(
                "Mapa de " + mapa.getTerritorio() + " - Seleccione una unidad y luego su destino"));

        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                final int f = fila;
                final int c = columna;
                JButton boton = new JButton();
                boton.setMargin(new java.awt.Insets(2, 2, 2, 2));
                boton.addActionListener(new CasillaListener(f, c));
                botonesMapa[fila][columna] = boton;
                panelMapa.add(boton);
            }
        }
        add(panelMapa, BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        panelDerecho.setPreferredSize(new Dimension(330, 500));
        panelDerecho.setBorder(BorderFactory.createTitledBorder("Informacion de los ejercitos"));

        areaInformacion = new JTextArea(18, 25);
        areaInformacion.setEditable(false);
        areaInformacion.setLineWrap(true);
        areaInformacion.setWrapStyleWord(true);
        panelDerecho.add(new JScrollPane(areaInformacion), BorderLayout.CENTER);

        JPanel panelControles = new JPanel(new GridLayout(0, 1, 4, 4));
        panelControles.add(new JLabel("Ejercito para consultar:"));
        comboEjercito = new JComboBox<String>(new String[] {
            ejercito1.getReino(), ejercito2.getReino()
        });
        comboEjercito.addActionListener(new ConsultaEjercitoListener());
        panelControles.add(comboEjercito);

        panelControles.add(new JLabel("Buscar soldado por nombre:"));
        campoNombre = new JTextField();
        panelControles.add(campoNombre);
        botonBuscar = new JButton("Buscar soldado");
        botonBuscar.addActionListener(new BuscarListener());
        panelControles.add(botonBuscar);

        modoEstrategico = new JRadioButton("Modo estrategico", true);
        modoTactico = new JRadioButton("Modo tactico");
        ButtonGroup grupoModos = new ButtonGroup();
        grupoModos.add(modoEstrategico);
        grupoModos.add(modoTactico);
        panelControles.add(modoEstrategico);
        panelControles.add(modoTactico);

        activarHabilidad = new JCheckBox("Usar habilidad al seleccionar unidad");
        panelControles.add(activarHabilidad);
        botonHabilidad = new JButton("Ejecutar habilidad");
        botonHabilidad.addActionListener(new HabilidadListener());
        panelControles.add(botonHabilidad);

        botonBatalla = new JButton("Batalla automatica");
        botonBatalla.addActionListener(new BatallaListener());
        panelControles.add(botonBatalla);

        botonActualizar = new JButton("Actualizar informacion");
        botonActualizar.addActionListener(new ActualizarListener());
        panelControles.add(botonActualizar);
        panelDerecho.add(panelControles, BorderLayout.SOUTH);
        add(panelDerecho, BorderLayout.EAST);

        JLabel instrucciones = new JLabel(
                "Estrategico: mover unidades. Tactico: al entrar en una casilla rival se realiza un duelo.",
                SwingConstants.CENTER);
        add(instrucciones, BorderLayout.SOUTH);
    }

    private void actualizarPantalla() {
        for (int fila = 0; fila < TAM; fila++) {
            for (int columna = 0; columna < TAM; columna++) {
                Soldado soldado = mapa.en(fila, columna);
                JButton boton = botonesMapa[fila][columna];
                if (soldado == null) {
                    boton.setText("");
                    boton.setBackground(Color.WHITE);
                    boton.setToolTipText("Casilla libre: " + fila + "," + columna);
                } else {
                    boton.setText(abreviar(soldado.getTipo()));
                    boton.setBackground(soldado.getReino().equals(ejercito1.getReino())
                            ? new Color(170, 205, 255) : new Color(255, 205, 170));
                    boton.setToolTipText(soldado.getNombre() + " - " + soldado.getReino()
                            + " - vida: " + soldado.getVidaActual());
                }
                if (seleccionado != null && seleccionado.getFila() == fila
                        && seleccionado.getColumna() == columna) {
                    boton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
                } else {
                    boton.setBorder(BorderFactory.createEtchedBorder());
                }
            }
        }

        etiquetaTurno.setText(juegoTerminado
                ? "Juego terminado" : "Turno: " + ejercitoTurno.getReino());
        mostrarInformacion();
    }

    private String abreviar(String tipo) {
        if (tipo.startsWith("Espadachin")) return "ESP";
        if (tipo.startsWith("Arquero")) return "ARQ";
        if (tipo.startsWith("Caballero")) return "CAB";
        if (tipo.startsWith("Lancero")) return "LAN";
        return "ESP*";
    }

    private void mostrarInformacion() {
        StringBuilder texto = new StringBuilder();
        texto.append("Territorio: ").append(mapa.getTerritorio()).append("\n\n");
        agregarResumen(texto, ejercito1);
        agregarResumen(texto, ejercito2);
        texto.append("Total de soldados creados: ")
                .append(Soldado.getTotalCreados()).append("\n");
        if (seleccionado != null) {
            texto.append("\nUnidad seleccionada:\n").append(seleccionado).append("\n");
        }
        areaInformacion.setText(texto.toString());
    }

    private void agregarResumen(StringBuilder texto, Ejercito ejercito) {
        int espadachines = 0;
        int arqueros = 0;
        int caballeros = 0;
        int lanceros = 0;
        int especiales = 0;

        for (Soldado soldado : ejercito.getSoldados()) {
            String tipo = soldado.getTipo();
            if (tipo.startsWith("Espadachin")) espadachines++;
            else if (tipo.startsWith("Arquero")) arqueros++;
            else if (tipo.startsWith("Caballero")) caballeros++;
            else if (tipo.startsWith("Lancero")) lanceros++;
            if (soldado instanceof UnidadEspecial) especiales++;
        }

        texto.append("Ejercito: ").append(ejercito.getReino()).append("\n");
        texto.append("Cantidad de soldados: ").append(ejercito.cantidad()).append("\n");
        texto.append("Espadachines: ").append(espadachines).append("\n");
        texto.append("Arqueros: ").append(arqueros).append("\n");
        texto.append("Caballeros: ").append(caballeros).append("\n");
        texto.append("Lanceros: ").append(lanceros).append("\n");
        texto.append("Unidades especiales: ").append(especiales).append("\n");
        texto.append("Vida total: ").append(ejercito.vidaTotal()).append("\n\n");
    }

    private void procesarCasilla(int fila, int columna) {
        if (juegoTerminado) return;
        Soldado soldado = mapa.en(fila, columna);

        if (seleccionado == null) {
            if (soldado == null || !soldado.getReino().equals(ejercitoTurno.getReino())) {
                JOptionPane.showMessageDialog(this, "Seleccione una unidad del ejercito que tiene el turno.");
                return;
            }
            seleccionado = soldado;
            if (activarHabilidad.isSelected()) {
                JOptionPane.showMessageDialog(this, seleccionado.habilidad());
            }
            actualizarPantalla();
            return;
        }

        if (soldado == seleccionado) {
            seleccionado = null;
            actualizarPantalla();
            return;
        }

        int distancia = Math.abs(seleccionado.getFila() - fila)
                + Math.abs(seleccionado.getColumna() - columna);
        if (distancia != 1) {
            JOptionPane.showMessageDialog(this, "Solo puede moverse una casilla por turno.");
            return;
        }

        if (soldado != null) {
            if (soldado.getReino().equals(ejercitoTurno.getReino())) {
                JOptionPane.showMessageDialog(this, "La casilla esta ocupada por un aliado.");
                return;
            }
            if (modoEstrategico.isSelected()) {
                JOptionPane.showMessageDialog(this,
                        "Casilla enemiga. Cambie al modo tactico para iniciar el duelo.");
                return;
            }
            realizarDuelo(seleccionado, soldado);
        } else {
            mapa.mover(seleccionado, fila, columna);
        }

        seleccionado = null;
        limpiarEjercitos();
        comprobarGanador();
        if (!juegoTerminado) cambiarTurno();
        actualizarPantalla();
    }

    private void realizarDuelo(Soldado atacante, Soldado defensor) {
        int vidaAtacante = atacante.getVidaActual();
        int vidaDefensor = defensor.getVidaActual();
        int suma = vidaAtacante + vidaDefensor;
        if (suma <= 0) return;

        double probabilidad = 100.0 * vidaAtacante / suma;
        Soldado ganador = azar.nextDouble() * 100 < probabilidad ? atacante : defensor;
        Soldado perdedor = ganador == atacante ? defensor : atacante;

        mapa.retirar(atacante);
        mapa.retirar(defensor);
        perdedor.morir();
        ganador.recuperar(1);
        ganador.moverA(defensor.getFila(), defensor.getColumna());
        mapa.colocar(ganador);
        ejercitoDe(perdedor).getSoldados().remove(perdedor);

        JOptionPane.showMessageDialog(this,
                "Probabilidad de " + atacante.getNombre() + ": "
                + String.format("%.2f", probabilidad) + "%\nGanador: "
                + ganador.getNombre());
    }

    private Ejercito ejercitoDe(Soldado soldado) {
        return soldado.getReino().equals(ejercito1.getReino()) ? ejercito1 : ejercito2;
    }

    private void limpiarEjercitos() {
        ejercito1.getSoldados().removeIf(soldado -> !soldado.estaVivo());
        ejercito2.getSoldados().removeIf(soldado -> !soldado.estaVivo());
    }

    private void cambiarTurno() {
        ejercitoTurno = ejercitoTurno == ejercito1 ? ejercito2 : ejercito1;
    }

    private void comprobarGanador() {
        if (ejercito1.cantidad() == 0 || ejercito2.cantidad() == 0) {
            juegoTerminado = true;
            String ganador = ejercito1.cantidad() > 0
                    ? ejercito1.getReino() : ejercito2.getReino();
            JOptionPane.showMessageDialog(this, "El ganador es: " + ganador);
        }
    }

    private void batallaAutomatica() {
        if (ejercito1.cantidad() == 0 || ejercito2.cantidad() == 0) {
            JOptionPane.showMessageDialog(this, "No hay dos ejercitos disponibles para combatir.");
            return;
        }
        int vida1 = ejercito1.vidaTotal();
        int vida2 = ejercito2.vidaTotal();
        int total = vida1 + vida2;
        if (total == 0) return;

        double probabilidad1 = 100.0 * vida1 / total;
        double sorteo = azar.nextDouble() * 100;
        Ejercito ganador = sorteo < probabilidad1 ? ejercito1 : ejercito2;
        Ejercito perdedor = ganador == ejercito1 ? ejercito2 : ejercito1;

        for (Soldado soldado : perdedor.getSoldados()) {
            mapa.retirar(soldado);
            soldado.morir();
        }
        perdedor.getSoldados().clear();
        juegoTerminado = true;
        seleccionado = null;

        JOptionPane.showMessageDialog(this,
                "Probabilidad " + ejercito1.getReino() + ": "
                + String.format("%.2f", probabilidad1) + "%\n"
                + "Probabilidad " + ejercito2.getReino() + ": "
                + String.format("%.2f", 100.0 - probabilidad1) + "%\n"
                + "Numero aleatorio: " + String.format("%.2f", sorteo)
                + "\nGanador: " + ganador.getReino());
        actualizarPantalla();
    }

    private void buscarSoldado() {
        String nombre = campoNombre.getText().trim();
        if (nombre.length() == 0) {
            JOptionPane.showMessageDialog(this, "Escriba el nombre de un soldado.");
            return;
        }
        Soldado encontrado = ejercito1.buscar(nombre);
        if (encontrado == null) encontrado = ejercito2.buscar(nombre);
        if (encontrado == null) {
            JOptionPane.showMessageDialog(this, "No se encontro el soldado.");
        } else {
            JOptionPane.showMessageDialog(this, encontrado.toString());
        }
    }

    private void ejecutarHabilidad() {
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Primero seleccione una unidad en el mapa.");
            return;
        }
        JOptionPane.showMessageDialog(this, seleccionado.habilidad());
        actualizarPantalla();
    }

    private void consultarEjercito() {
        String reino = (String) comboEjercito.getSelectedItem();
        Ejercito elegido = ejercito1.getReino().equals(reino) ? ejercito1 : ejercito2;
        StringBuilder detalle = new StringBuilder();
        detalle.append("Ejercito de ").append(elegido.getReino()).append("\n\n");
        for (Soldado soldado : elegido.getSoldados()) {
            detalle.append(soldado.toString()).append("\n");
        }
        areaInformacion.setText(detalle.toString());
    }

    private class CasillaListener implements ActionListener {
        private int fila;
        private int columna;

        public CasillaListener(int fila, int columna) {
            this.fila = fila;
            this.columna = columna;
        }

        public void actionPerformed(ActionEvent evento) {
            procesarCasilla(fila, columna);
        }
    }

    private class BatallaListener implements ActionListener {
        public void actionPerformed(ActionEvent evento) {
            batallaAutomatica();
        }
    }

    private class BuscarListener implements ActionListener {
        public void actionPerformed(ActionEvent evento) {
            buscarSoldado();
        }
    }

    private class HabilidadListener implements ActionListener {
        public void actionPerformed(ActionEvent evento) {
            ejecutarHabilidad();
        }
    }

    private class ActualizarListener implements ActionListener {
        public void actionPerformed(ActionEvent evento) {
            actualizarPantalla();
        }
    }

    private class ConsultaEjercitoListener implements ActionListener {
        public void actionPerformed(ActionEvent evento) {
            consultarEjercito();
        }
    }

    public static void main(String[] argumentos) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                JuegoLaboratorio13 ventana = new JuegoLaboratorio13();
                ventana.setVisible(true);
            }
        });
    }
}

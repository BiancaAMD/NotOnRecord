import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import util.Colores;

public class NotOnRecord {

    static BufferedReader leer = new BufferedReader(new InputStreamReader(System.in));

    // Visitante actual - todas estas variables cambian su valor en cada turno
    static boolean esImpostor;
    static boolean documentoEntregado;
    static boolean llamadaRealizada;
    static boolean convivienteEnCasa;

    //BANDERA
    static boolean partidaTerminada = false;

    //============= CONSTANTES ============================
    final static int MAX_ERRORES      = 3;
    final static int NUM_RESIDENTES   = 5;
    final static int PUNTOS_ACIERTO   = 100;
    final static int PENALIZACION     = 50;  

    //duelo
    static final int REFUERZOS_INICIALES = 1;
    static final int SALUD_INICIAL = 100;
    static final int DANO_MAX = 50; //daño max que se puede hacer
    static int saludPortero = SALUD_INICIAL;
    static int refuerzosRestantes;

    //toma de decisión
    static boolean decidido = false;
    static int errores, aciertos, puntos;


    //Array bidimensional de los residentes y sus datos
    static String[][] registro = new String[NUM_RESIDENTES][4];

    //ABECEDARIO --> nos servirá para , en el caso de que el DNI sea incorrecto, generar una letra mala
    static String[] abecedario = {"A", "B", "C", "D", "E", "F", "H"};

    // ================= ARRAYS: DATOS DEL VISITANTE ==================
    // Posiciones: [0] nombre, [1] piso, [2] DNI
    static String[] datosDeclarados = new String[3]; //array con el que tomamos datos de los arrays paralelos, con esto formamos el documento del visitante
    static String[] nombresCambiados = new String[NUM_RESIDENTES]; //esta nos ayuda a cambiar los nombres en el caso de que sea un impostor 




    public static String mostrarMenuInicio() throws IOException{
            String opcion;
            System.out.println("");
            System.out.println(Colores.NEGRITA + Colores.AMARILLO + "========== MENÚ PRINCIPAL ==========" + Colores.RESET );
            System.out.println("1. Empezar partida");
            System.out.println("2. Cómo jugar");
            System.out.println("3. Salir del juego");
            System.out.print(Colores.NEGRITA + "Opción: " + Colores.RESET);
            opcion = leer.readLine();
            return opcion;
    }

    public static void mostrarNombreJuego(){
        System.out.println("");
        System.out.println("█   █  ███  █████     ███  █   █    ████  █████  ███   ███  ████  ████  \r\n" + //
                        "██  █ █   █   █      █   █ ██  █    █   █ █     █     █   █ █   █ █   █ \r\n" + //
                        "█ █ █ █   █   █      █   █ █ █ █    ████  ████  █     █   █ ████  █   █ \r\n" + //
                        "█  ██ █   █   █      █   █ █  ██    █  █  █     █     █   █ █  █  █   █ \r\n" + //
                        "█   █  ███    █       ███  █   █    █   █ █████  ███   ███  █   █ ████  ");
                            
    }

    public static int buscarConviviente(int posResidente){
        boolean encontrado = false;
        int i = 0;
        int posConviviente = -1; // -1 significa nadie: ninguna posición de un array puede valer -1. Suponemos que vive solo porque hay casos así
        do {
            if (registro[i][1].equals(registro[posResidente][1]) && i != posResidente) { //con la segunda parte nos aseguramos de no coger al propio visitante
                posConviviente = i;
                encontrado = true;
            }
            i++;
        } while (encontrado == false && i < NUM_RESIDENTES);
        return posConviviente;
    }

    public static String[] rellenarDatosVisitante (int posResidente){
        //NOTA: [0] es nombre, [1] es piso y [2] es DNI
        for (int i = 0; i < datosDeclarados.length; i++) {
            datosDeclarados[i] = registro[posResidente][i];
        }
        return datosDeclarados;
    }

    public static int generarTipoImpostor(int posConviviente){
        int tipoImpostor = (int) (Math.random()*4); //4 tipos: 0 nombre, 1 piso, 2 DNI, 3 documento perfecto
            //un impostor puede vivir solo, por lo que la llamada puede no ayudar, hacemos que tenga una pista si o si
            if (tipoImpostor==3 && posConviviente==-1) { 
                tipoImpostor = (int)(Math.random()*3); //3 tipos que alteran el documento (0, 1 o 2)
            }
        return tipoImpostor;
    }

    public static String[] cambiarDatoImpostor(int posResidente, int posConviviente){
        switch (generarTipoImpostor(posConviviente)) { 

            case 0:
                datosDeclarados[0] = nombresCambiados[posResidente];

                break;

            case 1:
                int pisoRandom;
                do {
                    pisoRandom = (int) (Math.random() * 4); //para que salga un piso entre 0 y 3

                } while (pisoRandom == Integer.parseInt(datosDeclarados[1]));

                datosDeclarados[1] = String.valueOf(pisoRandom);
            break;
                
            case 2:
                int posicionLetraRandom = (int)(Math.random()*abecedario.length);
                datosDeclarados[2] = abecedario[posicionLetraRandom]+ registro[posResidente][2];
                break;
            case 3:
                convivienteEnCasa = true;
                break;

        }

        return datosDeclarados;
    }

    public static void dialogosInicio(){
        switch ((int)(Math.random()*4)) {
            case 0:
                System.out.println(Colores.NEGRITA + Colores.AZUL +"VISITANTE: "+ Colores.RESET+ "Buenos días señor portero, ¿me abre por favor? "+ Colores.RESET);
                break;
        
            case 1:
                System.out.println(Colores.NEGRITA + Colores.AZUL +"VISITANTE: "+ Colores.RESET+ "Hombre, cuánto tiempo, ¿me abres? "+ Colores.RESET);

                break;
            case 2:
                System.out.println(Colores.NEGRITA + Colores.AZUL +"VISITANTE: "+ Colores.RESET+ "Abre porfa "+ Colores.RESET);

                break;
            case 3:
                System.out.println(Colores.NEGRITA + Colores.AZUL +"VISITANTE: "+ Colores.RESET+ "¿Me abres? "+ Colores.RESET);

                break;
        }
    }
  
    public static void mostrarDocumento(){
        System.out.println(Colores.NEGRITA+Colores.MAGENTA+"");
        System.out.println("+---------------------------------+");
        System.out.println("|            DOCUMENTO            |");
        System.out.println("+---------------------------------+"+ Colores.RESET);
        System.out.printf("| NOMBRE: %-23s |%n", datosDeclarados[0]);
        System.out.printf("| PISO:   %-23s |%n", datosDeclarados[1]);
        System.out.printf("| DNI:    %-23s |%n", datosDeclarados[2]);
        System.out.println(Colores.NEGRITA+ "+---------------------------------+" + Colores.RESET);
    }
  
    public static String mostrarMenuOpciones() throws IOException{
        System.out.println(Colores.NEGRITA + Colores.AZUL+ "------------------------------------+"+ Colores.RESET);
        System.out.println(Colores.NEGRITA + "OPCIONES:                           |"+ Colores.RESET);
        System.out.printf("%-2s %-32s%n", "1.", "Consultar registro de residentes |");
        System.out.printf("%-2s %-32s | %n", "2.", "Pedir documento");
        System.out.printf("%-2s %-32s | %n", "3.", "Llamar al apartamento");
        System.out.printf("%-2s %-32s | %n", "4.", "Tomar decisión");
        System.out.printf("%-2s %-32s | %n", "0.", "Abandonar jornada");
        System.out.println(Colores.NEGRITA + Colores.AZUL+ "------------------------------------+"+ Colores.RESET);
        System.out.print(Colores.NEGRITA +"Opción: ");
        String opcion = leer.readLine();

        return opcion;
    }

    public static void mostrarRegistro(){
        System.out.println(Colores.NEGRITA+ Colores.AMARILLO+ "=============REGISTRO DE RESIDENTES================"+ Colores.RESET);
        System.out.print(Colores.NEGRITA);
        System.out.printf("%-20s| %-5s| %-10s| %-5s |%n", "NOMBRE", "PISO", "DNI", "TELÉFONO");
        System.out.println("---------------------------------------------------");
        System.out.print(Colores.RESET);
        for (int i = 0; i < NUM_RESIDENTES; i++) {
        System.out.printf("%-20s| %-5s| %-10s| %-8s |%n", registro[i][0], registro[i][1], registro[i][2], registro[i][3]);

        }
        System.out.print(Colores.NEGRITA);
        System.out.println("---------------------------------------------------");
        System.out.print(Colores.RESET);
        System.out.println("");
    }

    public static void entregaDocumento(){
        System.out.println(Colores.MAGENTA);
        switch ((int) (Math.random() * 2)) { //el visitante puede entregarnos el documento o no
            case 0:
                documentoEntregado = true;
                System.out.print(Colores.MAGENTA);
                System.out.printf("%s %n", "*el visitante le entrega su documento* ");
                System.out.println(Colores.NEGRITA+"");
                mostrarDocumento();

                break;
            case 1:
                System.out.printf(Colores.MAGENTA + "\s \n"+ "*El visitante no le entrega nada*" + Colores.RESET);
                break;
            }
    }

    public static void pedirDocumento(){
        if (documentoEntregado == false) {
            System.out.println(Colores.NEGRITA+ Colores.CIAN+ "PORTERO: "+ Colores.RESET +"Por favor, entrégueme su documento");
            System.out.println("");

            switch ((int)(Math.random()*3)) {
                case 0:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Perdona, aquí tiene "); 
                    System.out.println(Colores.MAGENTA+"");
                    documentoEntregado = true;
                    System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                    mostrarDocumento();
                    break;
            
                case 1:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Uy claro, toma"); 
                    System.out.println(Colores.MAGENTA+"");
                    documentoEntregado = true;
                    System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                    mostrarDocumento();
                    break;
                case 2:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Ay si perdón, se me había olvidado"); 
                    System.out.println(Colores.MAGENTA+"");
                    documentoEntregado = true;
                    System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                    mostrarDocumento();
                    break;
            }


        }else {
            switch ((int)(Math.random()*3)) {
                case 0:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Pero... Ya se lo he dado");
                    System.out.println(Colores.MAGENTA+"*el visitante le señala el documento*");
                    break;
            
                case 1:
                    System.out.println(Colores.NEGRITA + Colores.AZUL + "VISITANTE: " + Colores.RESET + "¿Cómo? Lo tienes ahí");
                    System.out.println(Colores.MAGENTA + "*el visitante le señala el documento*");
                    break;
                case 2:
                    System.out.println(Colores.NEGRITA + Colores.AZUL + "VISITANTE: " + Colores.RESET + "A alguien le faltan las gafas");
                    System.out.println(Colores.MAGENTA + "*el visitante le señala el documento*");
                    break;
            }

        }
    }

    public static void llamar(int posResidente, int posConviviente) throws IOException{
        if (llamadaRealizada==false) {
                                                    
            System.out.println("Escriba el número de teléfono del apartamento: ");
            String numeroTelefono = leer.readLine();
            System.out.println("Llamando...");

            llamadaRealizada = true;

            if (numeroTelefono.equals(registro[posResidente][3]) && convivienteEnCasa) {
                dialogosLlamada(posConviviente, posResidente);
            } else {
                System.out.println("Nadie contesta");
            }
        } else {
            System.out.println("Ya ha llamado");
        }
    }

    public static void dialogosLlamada(int posConviviente, int posResidente){
        switch ((int)(Math.random()*3)) {
            case 0:
                System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "¿Diga?");
                System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "¿Está " + registro[posResidente][0] + " en casa?");
                    
                if (esImpostor) {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Sí, aquí está.");
                } else {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "No, ha salido.");
                }
                break;
        
            case 1:
                System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Sí?");
                System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "¿Está " + registro[posResidente][0] + " en casa?");
                    
                if (esImpostor) {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Sí, te lo paso");
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posResidente][0] + ": " + Colores.RESET + "Hola, estoy en casa.");
                } else {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "No, no está , ha salido hace un rato");
                }
                break;
            case 2:
                System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Holaa, aquí "+  registro[posConviviente][0]+ ", dime");
                System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "¿Está " + registro[posResidente][0] + " en casa?");
                    
                if (esImpostor) {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Si, está duchándose ahora momento");
                } else {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Lleva fuera toda la mañana");
                }
                break;

        }

    }

    public static String tomarDecision() throws IOException{
        String decision;
        do {
            
            System.out.println("OPCIÓN A: Dejar pasar");
            System.out.println("OPCIÓN B: Rechazar entrada");
            System.out.print("Seleccione una opción: ");
            decision = leer.readLine();
            if (!decision.equalsIgnoreCase("A") && !decision.equalsIgnoreCase("B")) {
                System.out.println(Colores.ROJO+ Colores.NEGRITA+ "Tome una decisión válida"+ Colores.RESET);
            }

        } while (!decision.equalsIgnoreCase("A") && !decision.equalsIgnoreCase("B"));

        return decision;
    }

    public static void mostrarDecision() throws IOException{
        String decision = tomarDecision();
        decidido = true;
        if (decision.equalsIgnoreCase("A")) { //le da igual mayusc. que minusc.
            dejarPasar();

        }else if (decision.equalsIgnoreCase("B")) {
            rechazarVisitante(); 

        }

        if (errores==MAX_ERRORES&&saludPortero>0) { //acaba partida
            System.out.println(Colores.ROJO+"HAS COMETIDO DEMASIADOS ERRORES"+Colores.RESET);
            partidaTerminada = true;
        }
    }

    public static void duelo() throws IOException{
        int saludImpostor = SALUD_INICIAL;
        boolean haBloqueadoAnterior = false;
        int dano;
        String accionDuelo;


        System.out.println(Colores.ROJO+Colores.NEGRITA +"*EL IMPOSTOR TE ESTÁ ATACANDO*"+ Colores.RESET);
        while (saludPortero>0 && saludImpostor>0) {

            boolean bloqueando = false;

            System.out.println("VIDA: "+ saludPortero + "/"+ SALUD_INICIAL + " | VIDA IMPOSTOR: " + saludImpostor +"/"+ SALUD_INICIAL);
            System.out.println("");
            System.out.println("1. Atacar");
            System.out.println("2. Bloquear ataque");
            System.out.println("3. Pedir refuerzos ("+ refuerzosRestantes +")");
            System.out.print("Acción: ");
            accionDuelo = leer.readLine();
            System.out.println("");
            switch (accionDuelo) {
                //nuestro turno
                case "1":
                    dano = (int) (Math.random()*DANO_MAX) + 1;
                    saludImpostor = saludImpostor - dano;
                    if (saludImpostor<0) {
                        saludImpostor = 0;
                    }
                    System.out.println(Colores.CIAN+"*has golpeado al impostor*"+Colores.RESET);
                    System.out.println(Colores.ROJO + Colores.NEGRITA +"DAÑO INFLIGIDO: -"+dano + Colores.RESET);

                    break;
            
                case "2":
                    if (haBloqueadoAnterior==false) {
                        bloqueando = true;
                        System.out.println(Colores.MAGENTA+"*te proteges del siguiente golpe*"+Colores.RESET);
                        System.out.println("");
                    }else {
                        bloqueando = false;
                        System.out.println(Colores.MAGENTA+"*no puedes bloquear dos veces seguidas, te atacan*"+Colores.RESET);
                        
                    }
                    break; 
        
                case "3":
                    if (refuerzosRestantes > 0) {
                        refuerzosRestantes = refuerzosRestantes - 1; //los refuerzos van disminuyendo, son limitados
                        saludImpostor = 0;
                        System.out.println(Colores.MAGENTA+"*han llegado los refuerzos y han reducido al impostor*"+Colores.RESET); 
                    }else {
                        System.out.println(Colores.MAGENTA+"*no quedan refuerzos*"+Colores.RESET);
                    }
                    break;
                default:
                    System.out.println(Colores.MAGENTA+"*opción no válida, pierdes el turno*"+Colores.RESET);
            }

            //turno del impostor
            if (saludImpostor>0) {
                dano = (int) (Math.random()*DANO_MAX) + 1; //el daño es aleatorio, entre 1 y  50 de daño, y ponemos +1 para que el daño no sea 0
                if (bloqueando) { //no nos hacen daño
                    System.out.println(Colores.MAGENTA+"*has bloqueado el ataque del impostor*"+Colores.RESET);
                    haBloqueadoAnterior = true;
                    
                }else{
                    haBloqueadoAnterior = false;
                    saludPortero = saludPortero - dano;
                    if (saludPortero<0) {
                        saludPortero = 0;
                    }
                    System.out.println(Colores.ROJO+ "*el impostor te ha golpeado*"+ Colores.RESET);
                    System.out.println(Colores.ROJO + Colores.NEGRITA +"DAÑO RECIBIDO: -"+dano + Colores.RESET);
                }
                
            }

            haBloqueadoAnterior = bloqueando;
            
        }
    }

    public static void mostrarResultadosDuelo(){
        if (saludPortero<=0) {
            saludPortero = 0;
            sumarError();
            System.out.println("");
            System.out.println(Colores.ROJO+ "El impostor te ha derrotado"+ Colores.RESET);
            partidaTerminada = true;
        }else {
            System.out.println(Colores.VERDE+ "Has reducido al impostor"+ Colores.RESET);
            sumarAcierto();
            decidido = true;
        }

    }

    public static void mostrarEstadisticas(){
        System.out.println(Colores.NEGRITA+Colores.AMARILLO+ "========== FIN DE LA JORNADA =========="+ Colores.RESET);
        
        System.out.println("Puntos: "+ puntos);
        System.out.println("Errores: "+ errores +"/"+ MAX_ERRORES);
        System.out.println("Aciertos: "+ aciertos+"/"+ NUM_RESIDENTES);
        if (errores==MAX_ERRORES || saludPortero<=0 ) {
            System.out.println(Colores.ROJO+ Colores.NEGRITA+ "GAME OVER"+ Colores.RESET);
        }else if (puntos>=400) {
            System.out.println(Colores.VERDE+ "Valoración: EXPERTO"+ Colores.RESET); 
        }else if (puntos>=200) {
            System.out.println(Colores.AZUL+ "Valoración: PROFESIONAL"+ Colores.RESET);
        }else {
            System.out.println(Colores.AMARILLO+ "Valoración: NOVATO"+ Colores.RESET);
        }
    }

    public static void comoJugar(){
        System.out.println(Colores.CIAN + Colores.NEGRITA + "========== CÓMO JUGAR ==========" + Colores.RESET);
            System.out.println(Colores.CIAN + "Eres el portero de un edificio. Cada visitante dice vivir allí: investígalo y decide si entra o es un impostor." + Colores.RESET);
            System.out.println("");
            System.out.println(Colores.CIAN + Colores.NEGRITA + "En cada turno puedes:" + Colores.RESET);
            System.out.println(Colores.CIAN + "1. Consultar el registro de residentes y compararlo con lo que dice el visitante." + Colores.RESET);
            System.out.println(Colores.CIAN + "2. Pedir el documento, si no te lo ha entregado ya." + Colores.RESET);
            System.out.println(Colores.CIAN + "3. Llamar al apartamento (una vez por turno): si hay alguien en casa, te dirá si el residente está dentro." + Colores.RESET);
            System.out.println(Colores.CIAN + "4. Tomar una decisión: A (dejar pasar) o B (rechazar)." + Colores.RESET);
            System.out.println(Colores.CIAN + "0. Abandonar la jornada." + Colores.RESET);
            System.out.println("");
            System.out.println(Colores.CIAN + Colores.NEGRITA + "Reglas:" + Colores.RESET);
            System.out.println(Colores.CIAN + "- Acertar suma " + PUNTOS_ACIERTO + " puntos. Fallar suma un error y resta puntos de forma creciente." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Fallas si dejas pasar a un impostor o rechazas a un residente. Con " + MAX_ERRORES + " errores pierdes la jornada." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Un impostor puede falsificar algún dato del documento o presentar uno perfecto. Un mismo visitante puede volver a aparecer." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Si rechazas a un impostor, puede huir o atacarte y empezará un duelo." + Colores.RESET);
            System.out.println(Colores.CIAN + Colores.NEGRITA + "Duelo:" + Colores.RESET);
            System.out.println(Colores.CIAN + "1. Atacar: haces un daño aleatorio al impostor." + Colores.RESET);
            System.out.println(Colores.CIAN + "2. Bloquear: no recibes daño en esa ronda, pero no puedes bloquear dos veces seguidas." + Colores.RESET);
            System.out.println(Colores.CIAN + "3. Pedir refuerzos: reducen al impostor al instante, pero solo tienes " + REFUERZOS_INICIALES + " por partida." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Si tu salud llega a 0, pierdes el duelo y la partida. Cada duelo empieza con el impostor al máximo de salud, la tuya se conserva." + Colores.RESET);
    }

    public static void sumarAcierto(){
        aciertos = aciertos + 1;
        puntos = puntos + PUNTOS_ACIERTO; 
        System.out.println(Colores.VERDE + "ACIERTOS: "+ Colores.RESET + aciertos +"/"+ NUM_RESIDENTES + Colores.RESET);
  
    }

    public static void sumarError(){
        errores = errores + 1;
        puntos = puntos - PENALIZACION * errores; //la penalización es creciente
        System.out.println(Colores.ROJO + "Errores: " + errores + "/" + MAX_ERRORES + Colores.RESET);

    }

    public static void dejarPasar(){
        System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "Genial, puede pasar");
        System.out.println(Colores.MAGENTA + "*has dejado pasar al visitante*" + Colores.RESET);
        System.out.println("");
        if (esImpostor) {
            System.out.println(Colores.ROJO + "Has fallado, " + Colores.RESET + "era un impostor");
            sumarError();

        }else {
            System.out.println(Colores.VERDE + "Has acertado, " + Colores.RESET + "era un residente");
            sumarAcierto();
        }
    }

    public static void rechazarVisitante() throws IOException{
        if (esImpostor) {
            System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "¡Eres un impostor!");
            System.out.println("");

            reaccionImpostor();
        
        }else {
            System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "Lo siento, no puede pasar");
            System.out.println("");
            System.out.println(Colores.ROJO + "Has fallado, " + Colores.RESET + "era un residente");
            sumarError();
        }
    }

    public static void reaccionImpostor() throws IOException{
            switch ((int)(Math.random()*2)) {
                case 0: //huye
                    System.out.println(Colores.MAGENTA + "EL IMPOSTOR HA SALIDO CORRIENDO" + Colores.RESET);
                    sumarAcierto();

                    break;
            
                case 1: //ataca
                    duelo();
                //resultados
                    mostrarResultadosDuelo();
                break;
            }
    }

    public static void main(String[] args) throws IOException{
        //parte declarativa
        // ========================== VARIABLES ===========================

        // Visitante actual - todas estas variables cambian su valor en cada turno
        int posResidente, posConviviente;  // posición del residente del que cogemos datos (0 a NUM_RESIDENTES - 1) y saber si en el piso hay alguien más

        // Control del menú
        String opcion;

        //cuerpo del programa

        // ======== 1. CARGA DE DATOS =========
        //RESIDENTES
        //columna: 0-> nombre  1-> piso  2->  DNI  3-> teléfono
        registro[0][0]="Julián Ramírez"; 
        registro[0][1] = "3";
        registro[0][2] = "K23O45P";
        registro[0][3] = "3030";

        registro[1][0]="Karla Real"; 
        registro[1][1] = registro[0][1];
        registro[1][2] = "O13234D";
        registro[1][3] = registro[0][3];

        registro[2][0]="Sonia Doñoro"; 
        registro[2][1] = "2";
        registro[2][2] = "W24509U";
        registro[2][3] = "2020";

        registro[3][0] = "Fran Pardo";
        registro[3][1] = registro[2][1];
        registro[3][2] = "L96436N";
        registro[3][3] = registro[2][3];

        registro[4][0] = "Cristina Casado";
        registro[4][1] = "1";
        registro[4][2] = "K34424F";
        registro[4][3] = "1010";

        //NOMBRES COMO PISTAS
        nombresCambiados[0] = "Julian Ramirez";
        nombresCambiados[1] = "karla Leal";
        nombresCambiados[2] = "Sonio Doñoro";
        nombresCambiados[3] = "Fron Pardo";
        nombresCambiados[4] = "Cristian Casado";


        //============INTRO================
        mostrarNombreJuego();

        String opcionPrincipal;

        do {
            opcionPrincipal = mostrarMenuInicio();

            switch (opcionPrincipal) {
                case "1": {
                       
                        //INICIALIZO VARIABLES
                        puntos = 0;
                        errores = 0;
                        aciertos = 0;
                        saludPortero = SALUD_INICIAL;
                        partidaTerminada = false;
                        refuerzosRestantes = REFUERZOS_INICIALES;
                        

                        //============JUEGO================

                        for (int contador = 0; contador < NUM_RESIDENTES && !partidaTerminada; contador++) {

                            // GENERAR UN VISITANTE E INDICAR SI ES IMPOSTOR O NO
                            posResidente = (int) (Math.random() * NUM_RESIDENTES);
                            esImpostor = Math.random() < 0.50; // si sale un num menor que 0.5 será impostor

                            //CONDICIONES: reiniciamos para que no queden restos
                            llamadaRealizada = false;    
                            decidido = false;          
                            documentoEntregado = false;
            
                            //RELLENAMOS DATOS VISITANTE
                            datosDeclarados = rellenarDatosVisitante(posResidente);

                            //buscamos al otro residente del mismo piso y generamos si estará en casa o no
                            posConviviente = buscarConviviente(posResidente);
                            convivienteEnCasa = posConviviente != -1 && Math.random() < 0.5; //si no vive solo y el num random es menor q 0.5 hay conviviente


                            //EN EL CASO DE QUE SEA IMPOSTOR: uno de los tres datos se altera o no
                            if (esImpostor) {
                                datosDeclarados = cambiarDatoImpostor(posResidente, posConviviente );

                            }                            
                            
                                //==============TURNOS==================
                                System.out.println("");
                                System.out.println(Colores.NEGRITA +"TURNO "+ (contador+1) +Colores.RESET);
                                dialogosInicio();
                                entregaDocumento();
                                    
                                System.out.println(Colores.RESET);

                                do {

                                    opcion = mostrarMenuOpciones();

                                    System.out.print(Colores.RESET);

                                    if (!opcion.equals("0")) {
                                        switch (opcion) {
                                                case "1":
                                                    mostrarRegistro();
                                                    break;
                                            
                                                case "2":
                                                    pedirDocumento();
                                                    break;
                                                case "3":
                                                    llamar(posResidente, posConviviente);
                                                    break;
                                                case "4":
                                                    mostrarDecision();
                                                    break; 
                                                default:
                                                System.out.println(Colores.ROJO+"Elija una opción válida"+Colores.RESET);
                                                break;   
                                            }
                                    }

                                } while (!opcion.equals("0") && !decidido && partidaTerminada == false);

                                if (opcion.equals("0")) {
                                    System.out.println("Has abandonado la jornada");
                                    partidaTerminada = true; //corta el bucle de turnos
                                }

                        }
                    //RESUMEN CON ESTADISTICAS
                    mostrarEstadisticas();

                    break;
                }
                
                case "2":
                    comoJugar();
                    break;
                case "3":
                    System.out.println("Saliendo del juego.");
                    break;
                default:
                    System.out.println(Colores.ROJO+ "Opción no válida"+ Colores.RESET);
                    break;
                
            }
                
            
        } while (!opcionPrincipal.equals("3"));
        
    }
}


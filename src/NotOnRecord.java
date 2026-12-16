import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import util.Colores;
import util.Ctes;
import util.Lector;

public class NotOnRecord {

    // El estado del jugador va en un array que se pasa a los métodos (un array se comparte, un int se copia):
    // jugador[0] = puntos | jugador[1] = errores | jugador[2] = aciertos | jugador[3] = salud del portero | jugador[4] = refuerzos restantes

    public static String mostrarMenuInicio(BufferedReader leer) throws IOException{
            String opcion;
            System.out.println("");
            System.out.println(Colores.NEGRITA + Colores.AMARILLO + "========== MENÚ PRINCIPAL ==========" + Colores.RESET );
            System.out.println("1. Empezar partida");
            System.out.println("2. Cómo jugar");
            System.out.println("3. Salir del juego");
            opcion = Lector.pedirOpcion(leer, 1, 3);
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
    
    private static String[][] cargarRegistro(){
        String[][] registro = new String[Ctes.NUM_RESIDENTES][4];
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
        
        return registro;
    }

    private static void iniciarPartida(int[] jugador){
        //inicializa los datos del portero
            jugador[0] = 0;                              // puntos
            jugador[1] = 0;                              // errores
            jugador[2] = 0;                              // aciertos
            jugador[3] = Ctes.SALUD_INICIAL;             // salud del portero
            jugador[4] = Ctes.REFUERZOS_INICIALES;       // refuerzos restantes
    }

    private static boolean esFinPartida(int[] jugador){
        return jugador[1]==Ctes.MAX_ERRORES || jugador[3]<=0 ;
    }

    private static boolean hayConvivienteEnCasa(int posConviviente){
        return posConviviente != -1 && Math.random() < 0.5;
         //si no vive solo y el num random es menor q 0.5 hay conviviente
    }

    public static int buscarConviviente(int posResidente, String[][] registro){
        boolean encontrado = false;
        int i = 0;
        int posConviviente = -1; // -1 significa nadie: ninguna posición de un array puede valer -1. Suponemos que vive solo porque hay casos así
        do {
            if (registro[i][1].equals(registro[posResidente][1]) && i != posResidente) { //con la segunda parte nos aseguramos de no coger al propio visitante
                posConviviente = i;
                encontrado = true;
            }
            i++;
        } while (encontrado == false && i < Ctes.NUM_RESIDENTES);
        return posConviviente;
    }

    public static String[] rellenarDatosVisitante (int posResidente, String[][] registro){
        // Posiciones: [0] nombre, [1] piso, [2] DNI
        String[] datosDeclarados = new String[3]; //aquí formamos el documento del visitante copiando los datos del registro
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

    public static String[] cambiarDatoImpostor(int posResidente, int tipoImpostor, String[] datosDeclarados, String[][] registro){
        //ABECEDARIO --> nos servirá para, en el caso de que el DNI sea incorrecto, generar una letra mala
        String[] abecedario = {"A", "B", "C", "D", "E", "F", "H"};
        //NOMBRES COMO PISTAS (misma posición que en el registro)
        String[] nombresCambiados = {"Julian Ramirez", "karla Leal", "Sonio Doñoro", "Fron Pardo", "Cristian Casado"};

        switch (tipoImpostor) { 

            case 0:
                datosDeclarados[0] = nombresCambiados[posResidente];

                break;

            case 1:
                datosDeclarados[1] = String.valueOf(generarPisoDistinto(datosDeclarados));
            break;
                
            case 2:
                int posicionLetraRandom = (int)(Math.random()*abecedario.length);
                datosDeclarados[2] = abecedario[posicionLetraRandom]+ registro[posResidente][2];
                break;
            case 3:
                //documento perfecto: no se altera nada (el conviviente en casa se decide en el main)
                break;

        }

        return datosDeclarados;
    }

    
    private static int generarPisoDistinto(String[] datosDeclarados){
        int pisoRandom;
        do {
            pisoRandom = (int) (Math.random() * 4); //para que salga un piso entre 0 y 3

        } while (pisoRandom == Integer.parseInt(datosDeclarados[1]));

        return pisoRandom;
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
  
    public static void mostrarDocumento(String[] datosDeclarados){
        System.out.println(Colores.NEGRITA+Colores.MAGENTA+"");
        System.out.println("+---------------------------------+");
        System.out.println("|            DOCUMENTO            |");
        System.out.println("+---------------------------------+"+ Colores.RESET);
        System.out.printf("| NOMBRE: %-23s |%n", datosDeclarados[0]);
        System.out.printf("| PISO:   %-23s |%n", datosDeclarados[1]);
        System.out.printf("| DNI:    %-23s |%n", datosDeclarados[2]);
        System.out.println(Colores.NEGRITA+ "+---------------------------------+" + Colores.RESET);
    }
  
    public static String mostrarMenuOpciones(BufferedReader leer) throws IOException{
        System.out.println(Colores.NEGRITA + Colores.AZUL+ "------------------------------------+"+ Colores.RESET);
        System.out.println(Colores.NEGRITA + "OPCIONES:                           |"+ Colores.RESET);
        System.out.printf("%-2s %-32s%n", "1.", "Consultar registro de residentes |");
        System.out.printf("%-2s %-32s | %n", "2.", "Pedir documento");
        System.out.printf("%-2s %-32s | %n", "3.", "Llamar al apartamento");
        System.out.printf("%-2s %-32s | %n", "4.", "Tomar decisión");
        System.out.printf("%-2s %-32s | %n", "0.", "Abandonar jornada");
        System.out.println(Colores.NEGRITA + Colores.AZUL+ "------------------------------------+"+ Colores.RESET);
        String opcion = Lector.pedirOpcion(leer, 0, 4);

        return opcion;
    }

    public static void mostrarRegistro(String[][] registro){
        System.out.println(Colores.NEGRITA+ Colores.AMARILLO+ "=============REGISTRO DE RESIDENTES================"+ Colores.RESET);
        System.out.print(Colores.NEGRITA);
        System.out.printf("%-20s| %-5s| %-10s| %-5s |%n", "NOMBRE", "PISO", "DNI", "TELÉFONO");
        System.out.println("---------------------------------------------------");
        System.out.print(Colores.RESET);
        for (int i = 0; i < Ctes.NUM_RESIDENTES; i++) {
        System.out.printf("%-20s| %-5s| %-10s| %-8s |%n", registro[i][0], registro[i][1], registro[i][2], registro[i][3]);

        }
        System.out.print(Colores.NEGRITA);
        System.out.println("---------------------------------------------------");
        System.out.print(Colores.RESET);
        System.out.println("");
    }

    // Devuelve true si el visitante entrega el documento nada más llegar
    public static boolean entregaDocumento(String[] datosDeclarados){
        boolean documentoEntregado = false;
        System.out.println(Colores.MAGENTA);
        switch ((int) (Math.random() * 2)) { //el visitante puede entregarnos el documento o no
            case 0:
                documentoEntregado = true;
                System.out.print(Colores.MAGENTA);
                System.out.printf("%s %n", "*el visitante le entrega su documento* ");
                System.out.println(Colores.NEGRITA+"");
                mostrarDocumento(datosDeclarados);

                break;
            case 1:
                System.out.printf(Colores.MAGENTA + "\s \n"+ "*El visitante no le entrega nada*" + Colores.RESET);
                break;
            }
        return documentoEntregado;
    }

    // Devuelve si el documento ha sido entregado después de pedirlo
    public static boolean pedirDocumento(boolean documentoEntregado, String[] datosDeclarados){
        if (documentoEntregado == false) {
            System.out.println(Colores.NEGRITA+ Colores.CIAN+ "PORTERO: "+ Colores.RESET +"Por favor, entrégueme su documento");
            System.out.println("");

            switch ((int)(Math.random()*3)) {
                case 0:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Perdona, aquí tiene "); 
                    System.out.println(Colores.MAGENTA+"");
                    documentoEntregado = true;
                    System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                    mostrarDocumento(datosDeclarados);
                    break;
            
                case 1:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Uy claro, toma"); 
                    System.out.println(Colores.MAGENTA+"");
                    documentoEntregado = true;
                    System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                    mostrarDocumento(datosDeclarados);
                    break;
                case 2:
                    System.out.println(Colores.NEGRITA+ Colores.AZUL+ "VISITANTE: "+Colores.RESET +"Ay si perdón, se me había olvidado"); 
                    System.out.println(Colores.MAGENTA+"");
                    documentoEntregado = true;
                    System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                    mostrarDocumento(datosDeclarados);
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
        return documentoEntregado;
    }

    // Devuelve si la llamada ya se ha realizado en este turno
    public static boolean llamar(int posResidente, int posConviviente, String[][] registro, boolean convivienteEnCasa, boolean esImpostor, boolean llamadaRealizada, BufferedReader leer) throws IOException{
        if (llamadaRealizada==false) {
                                                    
            System.out.println("Escriba el número de teléfono del apartamento: ");
            String numeroTelefono = leer.readLine();
            System.out.println("Llamando...");

            llamadaRealizada = true;

            if (numeroTelefono.equals(registro[posResidente][3]) && convivienteEnCasa) {
                dialogosLlamada(posConviviente, posResidente, registro, esImpostor);
            } else {
                System.out.println("Nadie contesta");
            }
        } else {
            System.out.println("Ya ha llamado");
        }
        return llamadaRealizada;
    }

    public static void dialogosLlamada(int posConviviente, int posResidente, String[][] registro, boolean esImpostor){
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
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Si, está duchándose ahora mismo");
                } else {
                    System.out.println(Colores.AZUL + Colores.NEGRITA + registro[posConviviente][0] + ": " + Colores.RESET + "Lleva fuera toda la mañana");
                }
                break;

        }

    }

    public static String tomarDecision(BufferedReader leer) throws IOException{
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

    public static void mostrarDecision(boolean esImpostor, int[] jugador, BufferedReader leer) throws IOException{
        String decision = tomarDecision(leer);

        if (decision.equalsIgnoreCase("A")) { //le da igual mayusc. que minusc.
            dejarPasar(esImpostor, jugador);

        }else if (decision.equalsIgnoreCase("B")) {
            rechazarVisitante(esImpostor, jugador, leer); 

        }

        if (jugador[1]==Ctes.MAX_ERRORES && jugador[3]>0) { //acaba partida
            System.out.println(Colores.ROJO+"HAS COMETIDO DEMASIADOS ERRORES"+Colores.RESET);
        }
    }

    public static void duelo(int[] jugador, BufferedReader leer) throws IOException{
        int saludPortero = jugador[3];
        int refuerzosRestantes = jugador[4];
        int saludImpostor = Ctes.SALUD_INICIAL;
        boolean haBloqueadoAnterior = false;
        String accionDuelo;


        System.out.println(Colores.ROJO+Colores.NEGRITA +"*EL IMPOSTOR TE ESTÁ ATACANDO*"+ Colores.RESET);
        while (saludPortero>0 && saludImpostor>0) {

            boolean bloqueando = false;

            mostrarMenuDuelo(saludPortero, saludImpostor, refuerzosRestantes);
            accionDuelo = Lector.pedirOpcion(leer, 1, 3);
            
            System.out.println("");
            switch (accionDuelo) {
                //nuestro turno
                case "1":
                    saludImpostor = atacar(saludImpostor);
                    break;
            
                case "2":
                    bloqueando = bloquear(haBloqueadoAnterior);
                    break; 
        
                case "3":
                    saludImpostor = pedirRefuerzos(refuerzosRestantes, saludImpostor);
                    refuerzosRestantes = restarRefuerzo(refuerzosRestantes);
                    break;
                default:
                    System.out.println(Colores.MAGENTA+"*opción no válida, pierdes el turno*"+Colores.RESET);
            }

            //turno del impostor
            saludPortero = ataqueImpostor(saludImpostor, saludPortero, haBloqueadoAnterior, bloqueando);

            haBloqueadoAnterior = bloqueando;
            
        }

        //guardamos en el array del jugador cómo ha quedado tras el duelo
        jugador[3] = saludPortero;
        jugador[4] = refuerzosRestantes;
    }

    private static void mostrarMenuDuelo(int saludPortero, int saludImpostor, int refuerzosRestantes){
            System.out.println("VIDA: "+ saludPortero + "/"+ Ctes.SALUD_INICIAL + " | VIDA IMPOSTOR: " + saludImpostor +"/"+ Ctes.SALUD_INICIAL);
            System.out.println("");
            System.out.println("1. Atacar");
            System.out.println("2. Bloquear ataque");
            System.out.println("3. Pedir refuerzos ("+ refuerzosRestantes +")");     
    }


    public static int atacar(int saludImpostor){
        int dano = (int) (Math.random()*Ctes.DANO_MAX) + 1;
        saludImpostor = saludImpostor - dano;
        if (saludImpostor<0) {
            saludImpostor = 0;
        }
        System.out.println(Colores.CIAN+"*has golpeado al impostor*"+Colores.RESET);
        System.out.println(Colores.ROJO + Colores.NEGRITA +"DAÑO INFLIGIDO: -"+dano + Colores.RESET);

        return saludImpostor;
    }

    private static int ataqueImpostor(int saludImpostor, int saludPortero, boolean haBloqueadoAnterior, boolean bloqueando){
            if (saludImpostor>0) {
                int dano = (int) (Math.random()*Ctes.DANO_MAX) + 1; //el daño es aleatorio, entre 1 y  50 de daño, y ponemos +1 para que el daño no sea 0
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
        return saludPortero;      
    }

    public static boolean bloquear(boolean haBloqueadoAnterior){
        boolean bloqueando;
        if (haBloqueadoAnterior==false) {
        bloqueando = true;
        System.out.println(Colores.MAGENTA+"*te proteges del siguiente golpe*"+Colores.RESET);
        System.out.println("");
        }else {
            bloqueando = false;
            System.out.println(Colores.MAGENTA+"*no puedes bloquear dos veces seguidas, te atacan*"+Colores.RESET);
            
        }
        return bloqueando;
    }

    private static int pedirRefuerzos(int refuerzosRestantes, int saludImpostor){
            if (refuerzosRestantes > 0) {
                saludImpostor = 0;
                System.out.println(Colores.MAGENTA+"*han llegado los refuerzos y han reducido al impostor*"+Colores.RESET); 
            }else {
                System.out.println(Colores.MAGENTA+"*no quedan refuerzos*"+Colores.RESET);
            } 
        return saludImpostor;       
    }

    private static int restarRefuerzo(int refuerzosRestantes){
        if (refuerzosRestantes>0) {
            refuerzosRestantes = refuerzosRestantes - 1;
        }
        return refuerzosRestantes;
    }

    public static void mostrarResultadosDuelo(int[] jugador){
        if (jugador[3]<=0) {
            jugador[3] = 0;
            sumarError(jugador);
            System.out.println("");
            System.out.println(Colores.ROJO+ "El impostor te ha derrotado"+ Colores.RESET);
        }else {
            System.out.println(Colores.VERDE+ "Has reducido al impostor"+ Colores.RESET);
            sumarAcierto(jugador);
        }

    }



    
    public static void mostrarEstadisticas(int[] jugador){
        System.out.println(Colores.NEGRITA+Colores.AMARILLO+ "========== FIN DE LA JORNADA =========="+ Colores.RESET);
        
        System.out.println("Puntos: "+ jugador[0]);
        System.out.println("Errores: "+ jugador[1] +"/"+ Ctes.MAX_ERRORES);
        System.out.println("Aciertos: "+ jugador[2]+"/"+ Ctes.NUM_RESIDENTES);
        if (esFinPartida(jugador)) {
            System.out.println(Colores.ROJO+ Colores.NEGRITA+ "GAME OVER"+ Colores.RESET);
        }else if (jugador[0]>=400) {
            System.out.println(Colores.VERDE+ "Valoración: EXPERTO"+ Colores.RESET); 
        }else if (jugador[0]>=200) {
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
            System.out.println(Colores.CIAN + "- Acertar suma " + Ctes.PUNTOS_ACIERTO + " puntos. Fallar suma un error y resta puntos de forma creciente." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Fallas si dejas pasar a un impostor o rechazas a un residente. Con " + Ctes.MAX_ERRORES + " errores pierdes la jornada." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Un impostor puede falsificar algún dato del documento o presentar uno perfecto. Un mismo visitante puede volver a aparecer." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Si rechazas a un impostor, puede huir o atacarte y empezará un duelo." + Colores.RESET);
            System.out.println(Colores.CIAN + Colores.NEGRITA + "Duelo:" + Colores.RESET);
            System.out.println(Colores.CIAN + "1. Atacar: haces un daño aleatorio al impostor." + Colores.RESET);
            System.out.println(Colores.CIAN + "2. Bloquear: no recibes daño en esa ronda, pero no puedes bloquear dos veces seguidas." + Colores.RESET);
            System.out.println(Colores.CIAN + "3. Pedir refuerzos: reducen al impostor al instante, pero solo tienes " + Ctes.REFUERZOS_INICIALES + " por partida." + Colores.RESET);
            System.out.println(Colores.CIAN + "- Si tu salud llega a 0, pierdes el duelo y la partida. Cada duelo empieza con el impostor al máximo de salud, la tuya se conserva." + Colores.RESET);
    }

    public static void sumarAcierto(int[] jugador){
        jugador[2] = jugador[2] + 1;
        jugador[0] = jugador[0] + Ctes.PUNTOS_ACIERTO; 
        System.out.println(Colores.VERDE + "ACIERTOS: "+ Colores.RESET + jugador[2] +"/"+ Ctes.NUM_RESIDENTES + Colores.RESET);
  
    }

    public static void sumarError(int[] jugador){
        jugador[1] = jugador[1] + 1;
        jugador[0] = jugador[0] - Ctes.PENALIZACION * jugador[1]; //la penalización es creciente
        System.out.println(Colores.ROJO + "Errores: " + jugador[1] + "/" + Ctes.MAX_ERRORES + Colores.RESET);

    }

    public static void dejarPasar(boolean esImpostor, int[] jugador){
        System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "Genial, puede pasar");
        System.out.println(Colores.MAGENTA + "*has dejado pasar al visitante*" + Colores.RESET);
        System.out.println("");
        if (esImpostor) {
            System.out.println(Colores.ROJO + "Has fallado, " + Colores.RESET + "era un impostor");
            sumarError(jugador);

        }else {
            System.out.println(Colores.VERDE + "Has acertado, " + Colores.RESET + "era un residente");
            sumarAcierto(jugador);
        }
    }

    public static void rechazarVisitante(boolean esImpostor, int[] jugador, BufferedReader leer) throws IOException{
        if (esImpostor) {
            System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "¡Eres un impostor!");
            System.out.println("");

            reaccionImpostor(jugador, leer);
        
        }else {
            System.out.println(Colores.CIAN + Colores.NEGRITA + "PORTERO: " + Colores.RESET + "Lo siento, no puede pasar");
            System.out.println("");
            System.out.println(Colores.ROJO + "Has fallado, " + Colores.RESET + "era un residente");
            sumarError(jugador);
        }
    }

    public static void reaccionImpostor(int[] jugador, BufferedReader leer) throws IOException{
            switch ((int)(Math.random()*2)) {
                case 0: //huye
                    System.out.println(Colores.MAGENTA + "EL IMPOSTOR HA SALIDO CORRIENDO" + Colores.RESET);
                    sumarAcierto(jugador);

                    break;
            
                case 1: //ataca
                    duelo(jugador, leer);
                //resultados
                    mostrarResultadosDuelo(jugador);
                break;
            }
    }

    public static void main(String[] args) throws IOException{
        //parte declarativa: solo lo imprescindible, el resto va dentro de los métodos o del turno que lo usa
        BufferedReader leer = new BufferedReader(new InputStreamReader(System.in));

        //Array bidimensional de los residentes y sus datos
        String[][] registro = cargarRegistro();

        //Estado del jugador: [0] puntos, [1] errores, [2] aciertos, [3] salud del portero, [4] refuerzos restantes
        int[] jugador = new int[5];

        String opcionPrincipal;

        //cuerpo del programa


        //============INTRO================
        mostrarNombreJuego();

        do {
            opcionPrincipal = mostrarMenuInicio(leer);

            switch (opcionPrincipal) {
                case "1": {
                       
                        //INICIALIZO LA PARTIDA 
                        iniciarPartida(jugador); //cargo los datos del jugador 

                        boolean partidaTerminada = false;
                        

                        //============JUEGO================

                        for (int contador = 0; contador < Ctes.NUM_RESIDENTES && !partidaTerminada; contador++) {

                            // GENERAR UN VISITANTE E INDICAR SI ES IMPOSTOR O NO
                            // (estas variables se crean en cada turno, así que no hay que reiniciarlas)
                            int posResidente = (int) (Math.random() * Ctes.NUM_RESIDENTES);
                            boolean esImpostor = Math.random() < 0.50; // si sale un num menor que 0.5 será impostor
                            boolean llamadaRealizada = false;
            
                            //RELLENAMOS DATOS VISITANTE
                            String[] datosDeclarados = rellenarDatosVisitante(posResidente, registro);

                            //buscamos al otro residente del mismo piso y generamos si estará en casa o no
                            int posConviviente = buscarConviviente(posResidente, registro);
                            boolean convivienteEnCasa = hayConvivienteEnCasa(posConviviente);


                            //EN EL CASO DE QUE SEA IMPOSTOR: uno de los tres datos se altera o no
                            if (esImpostor) {
                                int tipoImpostor = generarTipoImpostor(posConviviente);
                                datosDeclarados = cambiarDatoImpostor(posResidente, tipoImpostor, datosDeclarados, registro);
                                if (tipoImpostor == 3) { //documento perfecto: el conviviente siempre en casa para tener pistas
                                    convivienteEnCasa = true;
                                }
                            }                            
                            
                                //==============TURNOS==================
                                System.out.println("");
                                System.out.println(Colores.NEGRITA +"TURNO "+ (contador+1) +Colores.RESET);
                                dialogosInicio();
                                boolean documentoEntregado = entregaDocumento(datosDeclarados);
                                    
                                System.out.println(Colores.RESET);

                                String opcion;
                                do {

                                    opcion = mostrarMenuOpciones(leer);

                                    System.out.print(Colores.RESET);

                                    if (!opcion.equals("0")) {
                                        switch (opcion) {
                                                case "1":
                                                    mostrarRegistro(registro);
                                                    break;
                                            
                                                case "2":
                                                    documentoEntregado = pedirDocumento(documentoEntregado, datosDeclarados);
                                                    break;
                                                case "3":
                                                    llamadaRealizada = llamar(posResidente, posConviviente, registro, convivienteEnCasa, esImpostor, llamadaRealizada, leer);
                                                    break;
                                                case "4":
                                                    mostrarDecision(esImpostor, jugador, leer);
                                                    break; 
                                                default:
                                                System.out.println(Colores.ROJO+"Elija una opción válida"+Colores.RESET);
                                                break;   
                                            }
                                    }

                                // el turno acaba al abandonar (0) o al tomar una decisión (4)
                                } while (!opcion.equals("0") && !opcion.equals("4"));

                                if (opcion.equals("0")) {
                                    System.out.println("Has abandonado la jornada");
                                    partidaTerminada = true; //corta el bucle de turnos
                                }else {
                                    //la partida termina por demasiados errores o por perder el duelo
                                    partidaTerminada = esFinPartida(jugador);
                                }

                        }
                    //RESUMEN CON ESTADISTICAS
                    mostrarEstadisticas(jugador);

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
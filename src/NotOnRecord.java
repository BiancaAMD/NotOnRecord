import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class NotOnRecord {

    static BufferedReader leer = new BufferedReader(new InputStreamReader(System.in));

    //Array bidimensional de los residentes y sus datos
    static String[][] registro = new String[5][4];


    //=============== COLORES ==============================
    final static String RESET = "\u001B[0m";
    final static String ROJO  = "\u001B[31m";
    final static String VERDE = "\u001B[32m";
    final static String AMARILLO = "\u001B[33m";
    final static String AZUL     = "\u001B[34m";
    final static String MAGENTA  = "\u001B[35m";
    final static String CIAN     = "\u001B[36m";
    final static String NEGRITA  = "\u001B[1m";

    //============= CONSTANTES ============================
    final static int MAX_ERRORES      = 3;
    final static int NUM_RESIDENTES   = 5;
    final static int PUNTOS_ACIERTO   = 100;
    final static int PENALIZACION     = 50;  

    public static String mostrarMenuInicio(BufferedReader leer) throws IOException{
            String opcion;
            System.out.println("");
            System.out.println(NEGRITA + AMARILLO + "========== MENÚ PRINCIPAL ==========" + RESET );
            System.out.println("1. Empezar partida");
            System.out.println("2. Cómo jugar");
            System.out.println("3. Salir del juego");
            System.out.print(NEGRITA + "Opción: " + RESET);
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

    public static int posicionDelConviviente(int posResidente){
        boolean encontrado = false;
        int i = 0;
        int posConviviente = -1; // -1 significa nadie: ninguna posición de un array puede valer -1. Suponemos que vive solo porque hay casos así
        do {
            if (registro[i][1].equals(registro[posResidente][1]) && i != posResidente) { //con la segunda parte nos aseguramos de no coger al propio visitante
                posConviviente = i;
                encontrado = true;
            }
            i++;
        } while (encontrado == false || i < NUM_RESIDENTES);
        return posConviviente;
    }

    public static void main(String[] args) throws IOException{
        //parte declarativa
        // ========================== VARIABLES ===========================
        String numeroTelefono;

        // Estado de la partida
        int puntos;
        int errores;
        int aciertos;

        // Visitante actual - todas estas variables cambian su valor en cada turno
        int posResidente, posConviviente;  // posición del residente del que cogemos datos (0 a NUM_RESIDENTES - 1) y saber si en el piso hay alguien más
        boolean esImpostor;        // si es impostor o no, se reinicia 
        boolean convivienteEnCasa; // indica si el conviviente está en casa
        boolean documentoEntregado;
        boolean llamadaRealizada;

        // Control del menú
        String opcion;
        boolean decidido;         // true cuando se da el veredicto y acaba el turno

        //=========DUELO============
        int saludPortero;
        int saludImpostor;
        int dano;
        int refuerzosRestantes;
        String accionDuelo;
        boolean haBloqueadoAnterior; // evitar que se bloquee sin límite
        final int REFUERZOS_INICIALES = 1;
        final int SALUD_INICIAL = 100;
        final int DANO_MAX = 50; //daño max que se puede hacer

        // ===================== ARRAYS: REGISTRO =========================
        // Arrays bidimensionales

        
        //ABECEDARIO --> nos servirá para , en el caso de que el DNI sea incorrecto, generar una letra mala
        String[] abecedario = {"A", "B", "C", "D", "E", "F", "H"};

        // ================= ARRAYS: DATOS DEL VISITANTE ==================
        // Posiciones: [0] nombre, [1] piso, [2] DNI
        String[] datosDeclarados = new String[3]; //array con el que tomamos datos de los arrays paralelos, con esto formamos el documento del visitante
        String[] nombresCambiados = new String[NUM_RESIDENTES]; //esta nos ayuda a cambiar los nombres en el caso de que sea un impostor 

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
            opcionPrincipal = mostrarMenuInicio(leer);

            switch (opcionPrincipal) {
                case "1": {
                       
                        //INICIALIZO VARIABLES
                        puntos = 0;
                        errores = 0;
                        aciertos = 0;
                        saludPortero = SALUD_INICIAL;
                        boolean partidaTerminada = false;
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
            

                            //RELLENAMOS DATOS VISITANTE, COPIAMOS DEL REGISTRO 
                            //NOTA: [0] es nombre, [1] es piso y [2] es DNI
                            datosDeclarados[0] = registro[posResidente][0];
                            datosDeclarados[1] = registro[posResidente][1];
                            datosDeclarados[2] = registro[posResidente][2];

                                //buscamos al otro residente del mismo piso y generamos si estará en casa o no
                                posConviviente = posicionDelConviviente(posResidente);
                                convivienteEnCasa = posConviviente != -1 && Math.random() < 0.5; //si no vive solo y el num random es menor q 0.5 hay conviviente


                            //EN EL CASO DE QUE SEA IMPOSTOR: uno de los tres datos se altera o no
                            if (esImpostor) {
                                int tipoImpostor = (int) (Math.random()*4); //4 tipos: 0 nombre, 1 piso, 2 DNI, 3 documento perfecto
                                //un impostor puede vivir solo, por lo que la llamada puede no ayudar, hacemos que tenga una pista si o si
                                if (tipoImpostor==3 && posConviviente==-1) { 
                                    tipoImpostor = (int)(Math.random()*3); //3 tipos que alteran el documento (0, 1 o 2)
                                }

                                switch (tipoImpostor) { 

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
                                        //no alteramos nada
                                        //conviviente siempre en casa para tener pistas
                                        convivienteEnCasa = true;
                                    break;

                                }
                            }                            
                            
            
                                //==============TURNOS==================
                                System.out.println("");
                                System.out.println(NEGRITA +"TURNO "+ (contador+1) +RESET);
                                System.out.println(NEGRITA + AZUL +"VISITANTE: "+ RESET+ "Buenos días señor portero, ¿me abre por favor? "+ RESET);
                                System.out.println(MAGENTA);
                                switch ((int) (Math.random() * 2)) { //el visitante puede entregarnos el documento o no
                                    case 0:
                                        documentoEntregado = true;
                                        System.out.print(MAGENTA);
                                        System.out.printf("%s %n", "*el visitante le entrega su documento* ");
                                        System.out.println(NEGRITA+"");
                                        System.out.println("+---------------------------------+");
                                        System.out.println("|            DOCUMENTO            |");
                                        System.out.println("+---------------------------------+"+ RESET);
                                        System.out.printf("| NOMBRE: %-23s |%n", datosDeclarados[0]);
                                        System.out.printf("| PISO:   %-23s |%n", datosDeclarados[1]);
                                        System.out.printf("| DNI:    %-23s |%n", datosDeclarados[2]);
                                        System.out.println(NEGRITA+ "+---------------------------------+" + RESET);

                                        break;
                                    case 1:
                                        System.out.printf(MAGENTA + "\s \n"+ "*El visitante no le entrega nada*" + RESET);
                                        break;
                                    }
                                    
                                System.out.println(RESET);
                                do {
                                    System.out.println(NEGRITA + AZUL+ "------------------------------------+"+ RESET);
                                    System.out.println(NEGRITA + "OPCIONES:                           |"+ RESET);
                                    System.out.printf("%-2s %-32s%n", "1.", "Consultar registro de residentes |");
                                    System.out.printf("%-2s %-32s | %n", "2.", "Pedir documento");
                                    System.out.printf("%-2s %-32s | %n", "3.", "Llamar al apartamento");
                                    System.out.printf("%-2s %-32s | %n", "4.", "Tomar decisión");
                                    System.out.printf("%-2s %-32s | %n", "0.", "Abandonar jornada");
                                    System.out.println(NEGRITA + AZUL+ "------------------------------------+"+ RESET);
                                    System.out.print(NEGRITA +"Opción: ");
                                    opcion = leer.readLine();

                                    System.out.print(RESET);

                                    if (!opcion.equals("0")) {
                                        switch (opcion) {
                                                case "1":
                                                    System.out.println(NEGRITA+ AMARILLO+ "=============REGISTRO DE RESIDENTES================"+ RESET);
                                                    System.out.print(NEGRITA);
                                                    System.out.printf("%-20s| %-5s| %-10s| %-5s |%n", "NOMBRE", "PISO", "DNI", "TELÉFONO");
                                                    System.out.println("---------------------------------------------------");
                                                    System.out.print(RESET);
                                                    for (int i = 0; i < NUM_RESIDENTES; i++) {
                                                    System.out.printf("%-20s| %-5s| %-10s| %-8s |%n", registro[i][0], registro[i][1], registro[i][2], registro[i][3]);

                                                    }
                                                    System.out.print(NEGRITA);
                                                    System.out.println("---------------------------------------------------");
                                                    System.out.print(RESET);
                                                    System.out.println("");
                                                    break;
                                            
                                                case "2":
                                                    if (documentoEntregado == false) {
                                                        System.out.println(NEGRITA+ CIAN+ "PORTERO: "+ RESET +"Por favor, entrégueme su documento");
                                                        System.out.println("");
                                                        System.out.println(NEGRITA+ AZUL+ "VISITANTE: "+RESET +"Perdona, aquí tiene "); 
                                                        System.out.println(MAGENTA+"");
                                                        documentoEntregado = true;
                                                        System.out.printf("%s %n", "*El visitante le entrega su documento* ");
                                                        System.out.println(NEGRITA+MAGENTA+"");
                                                        System.out.println("+---------------------------------+");
                                                        System.out.println("|            DOCUMENTO            |");
                                                        System.out.println("+---------------------------------+"+ RESET);
                                                        System.out.printf("| NOMBRE: %-23s |%n", datosDeclarados[0]);
                                                        System.out.printf("| PISO:   %-23s |%n", datosDeclarados[1]);
                                                        System.out.printf("| DNI:    %-23s |%n", datosDeclarados[2]);
                                                        System.out.println(NEGRITA+ "+---------------------------------+" + RESET);

                                                    }else {
                                                        System.out.println(NEGRITA+ AZUL+ "VISITANTE: "+RESET +"Pero... Ya se lo he dado");
                                                        System.out.println(MAGENTA+"*el visitante le señala el documento*");
                                                    }
                                                    break;
                                                case "3":
                                                    if (llamadaRealizada==false) {
                                                    
                                                        System.out.println("Escriba el número de teléfono del apartamento: ");
                                                        numeroTelefono = leer.readLine();
                                                        System.out.println("Llamando...");

                                                        llamadaRealizada = true;

                                                        if (numeroTelefono.equals(registro[posResidente][3]) && convivienteEnCasa) {
                                                        System.out.println(AZUL + NEGRITA + registro[posConviviente][0] + ": " + RESET + "¿Diga?");
                                                        System.out.println(CIAN + NEGRITA + "PORTERO: " + RESET + "¿Está " + registro[posResidente][0] + " en casa?");
                                                        
                                                            if (esImpostor) {
                                                                System.out.println(AZUL + NEGRITA + registro[posConviviente][0] + ": " + RESET + "Sí, aquí está.");
                                                            } else {
                                                                System.out.println(AZUL + NEGRITA + registro[posConviviente][0] + ": " + RESET + "No, ha salido.");
                                                            }
                                                        } else {
                                                            System.out.println("Nadie contesta");
                                                        }
                                                    } else {
                                                        System.out.println("Ya ha llamado");
                                                    }
                                                break;
                                                case "4":
                                                String decision;
                                    
                                                    do {
                                                        
                                                        System.out.println("OPCIÓN A: Dejar pasar");
                                                        System.out.println("OPCIÓN B: Rechazar entrada");
                                                        System.out.print("Seleccione una opción: ");
                                                        decision = leer.readLine();
                                                        if (!decision.equalsIgnoreCase("A") && !decision.equalsIgnoreCase("B")) {
                                                            System.out.println(ROJO+ NEGRITA+ "Tome una decisión válida"+ RESET);
                                                        }

                                                    } while (!decision.equalsIgnoreCase("A") && !decision.equalsIgnoreCase("B"));

                                                    System.out.println("");
                                                    if (decision.equalsIgnoreCase("A")) { //le da igual mayusc. que minusc.
                                                        decidido = true;
                                                        System.out.println(CIAN+ NEGRITA+ "PORTERO: "+ RESET+ "Genial, puede pasar");
                                                        System.out.println(MAGENTA+ "*has dejado pasar al visitante*"+ RESET);
                                                        System.out.println("");
                                                        if (esImpostor) {
                                                            System.out.println(ROJO+ "Has fallado, "+ RESET+ "era un impostor");
                                                            errores = errores + 1;
                                                            puntos = puntos - PENALIZACION * errores; //penalización creciente
                                                            System.out.println(ROJO+ "ERRORES: "+ errores +"/"+ MAX_ERRORES+ RESET);

                                                        }else {
                                                            System.out.println(VERDE+ "Has acertado, "+ RESET +"era un residente");
                                                            aciertos = aciertos + 1;
                                                            puntos = puntos + PUNTOS_ACIERTO;
                                                            System.out.println(VERDE + "ACIERTOS: "+ RESET + aciertos +"/"+ NUM_RESIDENTES);
                                                        }

                                                    }else if (decision.equalsIgnoreCase("B")) {
                                                    decidido=true;
                                                        if (esImpostor) {
                                                            System.out.println(CIAN + NEGRITA +"PORTERO: "+ RESET +"¡Eres un impostor!");
                                                            System.out.println("");
                                                
                                                            switch ((int)(Math.random()*2)) {
                                                                case 0: //huye
                                                                    System.out.println(MAGENTA+ "*EL IMPOSTOR HA SALIDO CORRIENDO*"+ RESET);
                                                                    aciertos = aciertos + 1;
                                                                    puntos = puntos + PUNTOS_ACIERTO;
                                                                    System.out.println(VERDE + "ACIERTOS: "+ RESET + aciertos +"/"+ NUM_RESIDENTES + RESET);

                                                                    break;
                                                            
                                                                case 1: //ataca
                                                                    saludImpostor = SALUD_INICIAL;
                                                                    haBloqueadoAnterior = false;

                                                                    System.out.println(ROJO+NEGRITA +"*EL IMPOSTOR TE ESTÁ ATACANDO*"+ RESET);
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
                                                                                System.out.println(CIAN+"*has golpeado al impostor*"+RESET);
                                                                                System.out.println(ROJO + NEGRITA +"DAÑO INFLIGIDO: -"+dano + RESET);

                                                                                break;
                                                                        
                                                                            case "2":
                                                                                if (haBloqueadoAnterior==false) {
                                                                                   bloqueando = true;
                                                                                    System.out.println(MAGENTA+"*te proteges del siguiente golpe*"+RESET);
                                                                                    System.out.println("");
                                                                                }else {
                                                                                    bloqueando = false;
                                                                                    System.out.println(MAGENTA+"*no puedes bloquear dos veces seguidas, te atacan*"+RESET);
                                                                                    
                                                                                }
                                                                                break; 
                                                                 
                                                                            case "3":
                                                                                if (refuerzosRestantes > 0) {
                                                                                    refuerzosRestantes = refuerzosRestantes - 1; //los refuerzos van disminuyendo, son limitados
                                                                                    saludImpostor = 0;
                                                                                    System.out.println(MAGENTA+"*han llegado los refuerzos y han reducido al impostor*"+RESET); 
                                                                                }else {
                                                                                    System.out.println(MAGENTA+"*no quedan refuerzos*"+RESET);
                                                                                }
                                                                                break;
                                                                            default:
                                                                                System.out.println(MAGENTA+"*opción no válida, pierdes el turno*"+RESET);
                                                                        }

                                                                        //turno del impostor
                                                                        if (saludImpostor>0) {
                                                                            dano = (int) (Math.random()*DANO_MAX) + 1; //el daño es aleatorio, entre 1 y  50 de daño, y ponemos +1 para que el daño no sea 0
                                                                            if (bloqueando) { //no nos hacen daño
                                                                                System.out.println(MAGENTA+"*has bloqueado el ataque del impostor*"+RESET);
                                                                                haBloqueadoAnterior = true;
                                                                                
                                                                            }else{
                                                                                haBloqueadoAnterior = false;
                                                                                saludPortero = saludPortero - dano;
                                                                                if (saludPortero<0) {
                                                                                    saludPortero = 0;
                                                                                }
                                                                                System.out.println(ROJO+ "*el impostor te ha golpeado*"+ RESET);
                                                                                System.out.println(ROJO + NEGRITA +"DAÑO RECIBIDO: -"+dano + RESET);
                                                                            }
                                                                            
                                                                        }

                                                                        haBloqueadoAnterior = bloqueando;
                                                                        
                                                                    }
                                                                //resultados
                                                                    if (saludPortero<=0) {
                                                                        saludPortero = 0;
                                                                        errores = errores + 1; //como nos han derrotado, el impostor puede entrar 
                                                                        System.out.println("");
                                                                        System.out.println(ROJO+ "El impostor te ha derrotado"+ RESET);
                                                                        partidaTerminada = true;
                                                                        puntos = puntos - PENALIZACION * errores;
                                                                    }else {
                                                                        System.out.println(VERDE+ "Has reducido al impostor"+ RESET);
                                                                        aciertos = aciertos +1;
                                                                        decidido = true;
                                                                        puntos = puntos + PUNTOS_ACIERTO;
                                                                    }
                                                                break;
                                                            }
                                                        
                                                        }else {
                                                            System.out.println(CIAN + NEGRITA +"PORTERO: "+ RESET +"Lo siento, no puede pasar");
                                                            System.out.println("");
                                                            System.out.println(ROJO + "Has fallado, "+ RESET +"era un residente");
                                                            errores = errores + 1;
                                                            puntos = puntos - PENALIZACION * errores; //la penalización es creciente
                                                            System.out.println(ROJO + "Errores: " + errores + "/" + MAX_ERRORES + RESET);
                                                        }

                                                    }

                                                    if (errores==MAX_ERRORES&&saludPortero>0) { //acaba partida
                                                        System.out.println(ROJO+"HAS COMETIDO DEMASIADOS ERRORES"+RESET);
                                                        partidaTerminada = true;
                                                    }
                                                    
                                                    break; 
                                                default:
                                                System.out.println(ROJO+"Elija una opción válida"+RESET);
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
                    System.out.println(NEGRITA+AMARILLO+ "========== FIN DE LA JORNADA =========="+ RESET);
                    
                    System.out.println("Puntos: "+ puntos);
                    System.out.println("Errores: "+ errores +"/"+ MAX_ERRORES);
                    System.out.println("Aciertos: "+ aciertos+"/"+ NUM_RESIDENTES);
                    if (errores==MAX_ERRORES || saludPortero<=0 ) {
                        System.out.println(ROJO+ NEGRITA+ "GAME OVER"+ RESET);
                    }else if (puntos>=400) {
                       System.out.println(VERDE+ "Valoración: EXPERTO"+ RESET); 
                    }else if (puntos>=200) {
                        System.out.println(AZUL+ "Valoración: PROFESIONAL"+ RESET);
                    }else {
                        System.out.println(AMARILLO+ "Valoración: NOVATO"+ RESET);
                    }

                    break;
                }
                
                case "2":
                    System.out.println(CIAN + NEGRITA + "========== CÓMO JUGAR ==========" + RESET);
                    System.out.println(CIAN + "Eres el portero de un edificio. Cada visitante dice vivir allí: investígalo y decide si entra o es un impostor." + RESET);
                    System.out.println("");
                    System.out.println(CIAN + NEGRITA + "En cada turno puedes:" + RESET);
                    System.out.println(CIAN + "1. Consultar el registro de residentes y compararlo con lo que dice el visitante." + RESET);
                    System.out.println(CIAN + "2. Pedir el documento, si no te lo ha entregado ya." + RESET);
                    System.out.println(CIAN + "3. Llamar al apartamento (una vez por turno): si hay alguien en casa, te dirá si el residente está dentro." + RESET);
                    System.out.println(CIAN + "4. Tomar una decisión: A (dejar pasar) o B (rechazar)." + RESET);
                    System.out.println(CIAN + "0. Abandonar la jornada." + RESET);
                    System.out.println("");
                    System.out.println(CIAN + NEGRITA + "Reglas:" + RESET);
                    System.out.println(CIAN + "- Acertar suma " + PUNTOS_ACIERTO + " puntos. Fallar suma un error y resta puntos de forma creciente." + RESET);
                    System.out.println(CIAN + "- Fallas si dejas pasar a un impostor o rechazas a un residente. Con " + MAX_ERRORES + " errores pierdes la jornada." + RESET);
                    System.out.println(CIAN + "- Un impostor puede falsificar algún dato del documento o presentar uno perfecto. Un mismo visitante puede volver a aparecer." + RESET);
                    System.out.println(CIAN + "- Si rechazas a un impostor, puede huir o atacarte y empezará un duelo." + RESET);
                    System.out.println(CIAN + NEGRITA + "Duelo:" + RESET);
                    System.out.println(CIAN + "1. Atacar: haces un daño aleatorio al impostor." + RESET);
                    System.out.println(CIAN + "2. Bloquear: no recibes daño en esa ronda, pero no puedes bloquear dos veces seguidas." + RESET);
                    System.out.println(CIAN + "3. Pedir refuerzos: reducen al impostor al instante, pero solo tienes " + REFUERZOS_INICIALES + " por partida." + RESET);
                    System.out.println(CIAN + "- Si tu salud llega a 0, pierdes el duelo y la partida. Cada duelo empieza con el impostor al máximo de salud, la tuya se conserva." + RESET);
                    break;
                case "3":
                    System.out.println("Saliendo del juego.");
                    break;
                default:
                    System.out.println(ROJO+ "Opción no válida"+ RESET);
                    break;
                
            }
                
            
        } while (!opcionPrincipal.equals("3"));
        
    }
}


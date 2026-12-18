package util;

import java.io.BufferedReader;
import java.io.IOException;

public class Lector {

    public static String pedirOpcion(BufferedReader leer, int min, int max) throws IOException {
        String opcion;
        boolean valido;

        do {
            valido = true;
            System.out.print(Colores.NEGRITA + "Opción: " + Colores.RESET);
            opcion = leer.readLine();

            if (opcion.isEmpty()) {
                System.out.println(Colores.ROJO+"Selecciona una opción"+Colores.RESET);
                valido = false;
            }else if (opcion.charAt(0) < '0' || opcion.charAt(0) > '9') {
                System.out.println(Colores.ROJO+"Opción no válida"+Colores.RESET);
                valido = false;
            }else if (opcion.length()>1) {
                System.out.println(Colores.ROJO+"Opción no válida"+Colores.RESET);
                valido = false;

            }

        
            if (valido) {
                int numero = Integer.parseInt(opcion);

                if (numero < min || numero > max) {
                    System.out.println(Colores.ROJO+"Elige una de las opciones disponibles ("+min+"-"+max+")"+Colores.RESET);
                    valido = false;
                }
            }

        } while (valido == false);

        return opcion;
    }


    public static String pedirTexto(BufferedReader leer, String mensaje)throws IOException{
        String texto;
        do {
            System.out.print(mensaje);
            texto = leer.readLine();  
        } while (texto.isEmpty());

        return texto;
    }
    
}

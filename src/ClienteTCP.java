import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Cliente del juego «Adivina el número».
 *
 * Lee líneas del teclado, las envía al servidor y muestra su respuesta
 * hasta que el usuario escribe «adios» o el servidor se desconecta.
 */
public class ClienteTCP {

    private static final String HOST = "localhost";
    private static final int PUERTO = 6666;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner teclado = new Scanner(System.in)) {

            System.out.println("Conectado. Intenta adivinar el numero ('adios' para salir).");
            while (true) {
                System.out.print("> ");
                if (!teclado.hasNextLine()) {    // fin de la entrada (Ctrl+D)
                    break;
                }
                String linea = teclado.nextLine();
                out.println(linea);              // enviamos la línea

                String respuesta = in.readLine();
                if (respuesta == null) {         // el servidor ha cerrado
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }
                System.out.println(respuesta);

                if (linea.trim().equalsIgnoreCase("adios")) {
                    break;
                }

            }
        } catch (ConnectException e) {
            System.out.println("No hay ningún servidor escuchando en " + HOST + ":" + PUERTO + ".");
        } catch (IOException e) {
            // el servidor se cayó en mitad de la conversación
            System.out.println("Se ha perdido la conexión con el servidor.");
        }
    }
}
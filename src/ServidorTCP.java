import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Servidor del juego «Adivina el número».
 *
 * Atiende secuencialmente a un cliente y responde con una línea por cada entrada.
 */
public class ServidorTCP {

    private static final int PUERTO = 6666;

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor TCP escuchando en el puerto " + PUERTO);
            while (true) {
                Socket cliente = servidor.accept();
                compararNumero(cliente);                // hasta que este cliente no acaba, no vuelve a accept()
            }
        } catch (IOException e) {
            // por ejemplo, BindException si el puerto ya está ocupado
            System.out.println("No se puede arrancar el servidor: " + e.getMessage());
        }
    }

    /**
     * Conversación con un cliente. Todas las excepciones se tratan aquí dentro
     * para que un cliente que falla no tumbe el servidor.
     */
    private static void compararNumero(Socket socket) {
        int solucion = ThreadLocalRandom.current().nextInt(1, 101);
        int intentos = 0;
        String quien = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        System.out.println("Cliente conectado: " + quien);

        try (Socket s = socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String linea;
            // readLine() devuelve null cuando el cliente cierra la conexión ordenadamente
            while ((linea = in.readLine()) != null) {
                if (linea.trim().equalsIgnoreCase("adios")) {
                    out.println("OK Hasta luego");
                    System.out.println("El cliente " + quien + " se despide.");
                    return;
                }

                try {
                    int numero = Integer.parseInt(linea.trim());

                    if (numero < 1 || numero > 100) {
                        out.println("ERR Comando no válido");
                        continue;
                    }

                    intentos++;
                    if (numero > solucion) {
                        out.println("MENOR");
                    } else if (numero < solucion) {
                        out.println("MAYOR");
                    } else {
                        out.println("ACIERTO en " + intentos + " intentos");
                        solucion = ThreadLocalRandom.current().nextInt(1, 101);
                        intentos = 0;
                    }
                } catch (NumberFormatException e) {
                    out.println("ERR Comando no válido");
                }
            }
            System.out.println("El cliente " + quien + " ha cerrado la conexión.");

        } catch (SocketException e) {
            // «Connection reset»: el cliente se cerró de golpe (Ctrl+C). No es un fallo del servidor.
            System.out.println("El cliente " + quien + " se ha desconectado de golpe.");
        } catch (IOException e) {
            System.out.println("Error con el cliente " + quien + ": " + e.getMessage());
        }
    }
}
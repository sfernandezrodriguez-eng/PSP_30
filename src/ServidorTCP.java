import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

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
                Record record = new Record();
                HiloCliente hiloCliente = new HiloCliente(cliente,record);
                hiloCliente.run();
            }
        } catch (IOException e) {
            // por ejemplo, BindException si el puerto ya está ocupado
            System.out.println("No se puede arrancar el servidor: " + e.getMessage());
        }
    }
}
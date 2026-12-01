import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor del juego «Adivina el número».
 *
 * Atiende cada cliente en su propio hilo y comparte el récord entre jugadores.
 */
public class ServidorTCP {

    private static final int PUERTO = 6666;

    public static void main(String[] args) {
        Record record = new Record();
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor TCP escuchando en el puerto " + PUERTO);
            while (true) {
                Socket cliente = servidor.accept();
                HiloCliente hiloCliente = new HiloCliente(cliente, record);
                hiloCliente.start();
            }
        } catch (IOException e) {
            // por ejemplo, BindException si el puerto ya está ocupado
            System.out.println("No se puede arrancar el servidor: " + e.getMessage());
        }
    }
}
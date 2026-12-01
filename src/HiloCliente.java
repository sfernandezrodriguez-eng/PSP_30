import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ThreadLocalRandom;

public class HiloCliente extends Thread {
    private final Socket socket;
    private final Record record;

    public HiloCliente(Socket socket, Record record) {
        this.socket = socket;
        this.record = record;
    }

    @Override
    public void run() {
        int solucion = ThreadLocalRandom.current().nextInt(1, 101);
        int intentos = 0;
        String nombre = null;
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
                String comando = linea.trim();

                if (nombre == null) {
                    String[] partes = comando.split("\\s+", 2);
                    if (partes.length == 2
                            && partes[0].equalsIgnoreCase("HOLA")
                            && !partes[1].trim().isEmpty()) {
                        nombre = partes[1].trim();
                        out.println("OK Hola, " + nombre);
                    } else {
                        out.println("ERR Identifícate con HOLA");
                    }
                    continue;
                }

                if (comando.equalsIgnoreCase("ADIOS")) {
                    out.println("OK Hasta luego");
                    System.out.println("El cliente " + quien + " se despide.");
                    return;
                }

                if (comando.equalsIgnoreCase("RECORD")) {
                    out.println(record.getRecord());
                    continue;
                }

                try {
                    int numero = Integer.parseInt(comando);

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
                        record.actualizarRecord(nombre, intentos);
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

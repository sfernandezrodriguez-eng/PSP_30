public class Record {
    private int mejorIntentos = 0;
    private String mejorCliente = null;

    public synchronized void actualizarRecord(String nombreCliente, int intentos) {
        if (mejorIntentos == 0 || intentos < mejorIntentos) {
            mejorIntentos = intentos;
            mejorCliente = nombreCliente;
            System.out.println("Nuevo récord: " + nombreCliente
                    + " con " + intentos + " intentos");
        }
    }

    public synchronized String getRecord() {
        if (mejorIntentos == 0) {
            return "OK Todavía no hay récord";
        }
        return "OK Récord: " + mejorIntentos + " intentos (" + mejorCliente + ")";
    }
}

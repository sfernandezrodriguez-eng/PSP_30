# Adivina el número — servidor TCP

Práctica PSP con un servidor TCP y varios clientes concurrentes. Cada conexión
se atiende en un hilo independiente y tiene su propio número secreto entre 1 y
100. El récord se comparte entre todos los jugadores.

## Ejecución

Compilar y arrancar el servidor:

```powershell
javac -d out src\*.java
java -cp out ServidorTCP
```

En otra terminal, iniciar un cliente:

```powershell
java -cp out ClienteTCP
```

Se pueden abrir varios clientes a la vez. El protocolo utilizado es:

- `HOLA <nombre>` identifica al jugador.
- Un número del 1 al 100 realiza un intento.
- `RECORD` consulta el mejor resultado.
- `ADIOS` termina la conexión.

## Ejemplo de partida con nc

```text
C:\> nc localhost 6666
HOLA Ana
OK Hola, Ana
50
MENOR
25
MAYOR
30
ACIERTO en 3 intentos
RECORD
OK Récord: 3 intentos (Ana)
ADIOS
OK Hasta luego
```

Si un jugador acierta, comienza una nueva partida con otro número secreto y
resetea sus propios intentos. La actualización del récord está sincronizada,
por lo que gana siempre el jugador que necesite menos intentos.  

import java.io.*;
import java.util.*;

public class TablaHash {

    private static final int TAMANO_TABLA = 1000;
    private LinkedList<Entry>[] tabla;
    private HashMap<Integer, String> mapaInverso = new HashMap<>();

    @SuppressWarnings("unchecked")
    public TablaHash() {
        tabla = new LinkedList[TAMANO_TABLA];
        for (int i = 0; i < TAMANO_TABLA; i++) {
            tabla[i] = new LinkedList<>();
        }
    }

    /**
     * Función hash para generar el número asociado al nombre
     */
    private int funcionHash(String nombre) {
        int hash = 0;
        for (int i = 0; i < nombre.length(); i++) {
            hash = (hash * 31 + nombre.charAt(i)) % TAMANO_TABLA;
        }
        return Math.abs(hash);
    }

    /**
     * Inserta un nombre generando automáticamente su hash.
     */
    public void insertar(String nombre) {
        int numero = funcionHash(nombre);
        int indice = numero % TAMANO_TABLA;

        LinkedList<Entry> lista = tabla[indice];

        for (Entry e : lista) {
            if (e.nombre.equalsIgnoreCase(nombre)) {
                return; // ya existe
            }
        }

        lista.add(new Entry(nombre, numero));
        mapaInverso.put(numero, nombre);
    }

    /**
     * Busca un nombre dentro de la tabla y retorna su número asociado.
     */
    public Integer buscarNombre(String nombre) {
        for (LinkedList<Entry> lista : tabla) {
            for (Entry e : lista) {
                if (e.nombre.equalsIgnoreCase(nombre)) {
                    return e.numero;
                }
            }
        }
        return null;
    }

    /**
     * Busca un número de hash y retorna su nombre asociado.
     */
    public String buscarNumero(int numero) {
        return mapaInverso.get(numero);
    }

    /**
     * Guarda la tabla completa en un archivo de texto.
     */
    public void guardar(String archivo) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            for (LinkedList<Entry> lista : tabla) {
                for (Entry e : lista) {
                    pw.println(e.nombre + " " + e.numero);
                }
            }
        }
    }

    /**
     * Clase interna que representa un par Nombre → Número
     */
    private static class Entry {
        String nombre;
        int numero;

        Entry(String nombre, int numero) {
            this.nombre = nombre;
            this.numero = numero;
        }
    }

    /**
     * Método principal
     */
    public static void main(String[] args) {
        try {
            TablaHash th = new TablaHash();

            // Leer nombres de archivo
            Scanner file = new Scanner(new File("hash.txt"));
            while (file.hasNext()) {
                th.insertar(file.next());
            }
            file.close();

            // Guardar resultados en hash1.txt
            th.guardar("hash1.txt");
            System.out.println("Archivo hash1.txt generado correctamente.");

            Scanner sc = new Scanner(System.in);

            System.out.println("\n1) Buscar por nombre");
            System.out.println("2) Buscar por número de encriptación");
            System.out.print("Opción: ");
            int opcion = sc.nextInt();
            sc.nextLine();

            String salida;

            if (opcion == 1) {
                System.out.print("Nombre: ");
                String nombre = sc.nextLine();
                Integer num = th.buscarNombre(nombre);

                if (num != null) {
                    salida = "El número encriptado de " + nombre + " es: " + num;
                } else {
                    salida = "El nombre NO existe.";
                }

                System.out.println(salida);
            } else if (opcion == 2) {
                System.out.print("Número encriptado: ");
                int num = sc.nextInt();

                String nombre = th.buscarNumero(num);

                if (nombre != null) {
                    salida = "El nombre original es: " + nombre;
                } else {
                    salida = "No se encontró ese número.";
                }

                System.out.println(salida);
            } else {
                salida = "Opción no válida.";
                System.out.println(salida);
            }

            // Guardar resultado en archivo
            try (PrintWriter pw = new PrintWriter(new FileWriter("resultado.txt"))) {
                pw.println(salida);
            }

            System.out.println("\nResultado guardado en resultado.txt");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

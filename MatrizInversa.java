import java.io.*;
import java.util.*;

public class MatrizInversa {

    public static void main(String[] args) {
        BufferedReader consola = new BufferedReader(new InputStreamReader(System.in));

        try {
            // Crear el directorio si no existe
            File carpeta = new File("C:/Archivos/");
            if (!carpeta.exists()) {
                if (carpeta.mkdirs()) {
                    System.out.println("Directorio C:/Archivos/ creado exitosamente.");
                } else {
                    System.out.println("No se pudo crear el directorio C:/Archivos/");
                    return;
                }
            }

            File[] lista = carpeta.listFiles((dir, name) -> name.endsWith(".txt"));

            if (lista == null || lista.length == 0) {
                System.out.println("No se encontraron archivos .txt en C:/Archivos/");
                System.out.println("Por favor, coloca archivos .txt en esa carpeta.");
                return;
            }

            System.out.println("=== ARCHIVOS DISPONIBLES ===");
            for (int i = 0; i < lista.length; i++) {
                System.out.println((i + 1) + ". " + lista[i].getName());
            }

            System.out.print("\nSelecciona un archivo: ");
            int opcion = Integer.parseInt(consola.readLine());

            if (opcion < 1 || opcion > lista.length) {
                System.out.println("Selección inválida.");
                return;
            }

            File archivoEntrada = lista[opcion - 1];
            System.out.println("Archivo elegido: " + archivoEntrada.getName());

            System.out.print("Nombre del archivo de salida (sin extensión): ");
            String salida = consola.readLine().trim();
            if (salida.isEmpty()) {
                salida = "inversa_" + archivoEntrada.getName().replace(".txt", "");
            }
            File archivoSalida = new File(carpeta, salida + ".txt");

            procesarArchivo(archivoEntrada, archivoSalida);

            System.out.println("\nProceso terminado.");
            System.out.println("Archivo generado: " + archivoSalida.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("Error general: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Procesar archivo
    private static void procesarArchivo(File entrada, File salida) {
        try {
            double[][] matriz = leerMatriz(entrada);

            if (matriz == null) {
                System.out.println("La matriz no es válida (no es cuadrada o tiene errores).");
                return;
            }

            System.out.println("\nMatriz original:");
            imprimir(matriz);

            double[][] inversa = invertir(matriz);

            if (inversa == null) {
                System.out.println("La matriz no tiene inversa (determinante = 0).");
                return;
            }

            guardarMatriz(inversa, salida);

            System.out.println("\nMatriz inversa:");
            imprimir(inversa);

        } catch (Exception e) {
            System.out.println("Error al procesar archivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Leer matriz desde archivo
    private static double[][] leerMatriz(File archivo) throws IOException {
        List<double[]> filas = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(archivo));
        String linea;

        while ((linea = br.readLine()) != null) {
            linea = linea.trim();
            if (linea.isEmpty()) continue;

            String[] partes = linea.split("\\s+");
            double[] fila = new double[partes.length];

            for (int i = 0; i < partes.length; i++) {
                try {
                    fila[i] = Double.parseDouble(partes[i]);
                } catch (NumberFormatException e) {
                    System.out.println("Error: valor no numérico encontrado - '" + partes[i] + "'");
                    br.close();
                    return null;
                }
            }

            filas.add(fila);
        }
        br.close();

        if (filas.isEmpty()) {
            System.out.println("El archivo está vacío.");
            return null;
        }

        int n = filas.size();
        for (double[] f : filas) {
            if (f.length != n) {
                System.out.println("Error: La matriz no es cuadrada. Filas: " + n + ", Columnas: " + f.length);
                return null;
            }
        }

        double[][] matriz = new double[n][n];
        for (int i = 0; i < n; i++) {
            matriz[i] = filas.get(i);
        }

        return matriz;
    }

    // Gauss-Jordan
    private static double[][] invertir(double[][] A) {
        int n = A.length;
        double[][] M = new double[n][2 * n];

        // Aumentar matriz [A|I]
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                M[i][j] = A[i][j];
            }
            M[i][i + n] = 1;
        }

        // Eliminación Gauss-Jordan
        for (int i = 0; i < n; i++) {
            // Buscar pivote máximo para estabilidad numérica
            int maxFila = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(M[k][i]) > Math.abs(M[maxFila][i])) {
                    maxFila = k;
                }
            }

            // Intercambiar filas si es necesario
            if (maxFila != i) {
                double[] temp = M[i];
                M[i] = M[maxFila];
                M[maxFila] = temp;
            }

            double pivote = M[i][i];
            if (Math.abs(pivote) < 1e-10) {
                System.out.println("Pivote cero encontrado en posición (" + i + "," + i + ")");
                return null;
            }

            // Normalizar la fila del pivote
            for (int j = 0; j < 2 * n; j++) {
                M[i][j] /= pivote;
            }

            // Eliminar en otras filas
            for (int k = 0; k < n; k++) {
                if (k != i) {
                    double factor = M[k][i];
                    for (int j = 0; j < 2 * n; j++) {
                        M[k][j] -= factor * M[i][j];
                    }
                }
            }
        }

        // Extraer inversa
        double[][] inv = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                inv[i][j] = M[i][j + n];
            }
        }

        return inv;
    }

    // Guardar matriz en archivo
    private static void guardarMatriz(double[][] m, File archivo) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(archivo));
        for (double[] fila : m) {
            for (int j = 0; j < fila.length; j++) {
                bw.write(String.format("%.6f", fila[j]));
                if (j < fila.length - 1) {
                    bw.write(" ");
                }
            }
            bw.newLine();
        }
        bw.close();
    }

    // Imprimir matriz
    private static void imprimir(double[][] m) {
        for (double[] fila : m) {
            for (double v : fila) {
                System.out.printf("%12.6f ", v);
            }
            System.out.println();
        }
        System.out.println();
    }
}
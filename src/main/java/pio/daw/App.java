package pio.daw;

import java.io.*;
import java.time.LocalDateTime;

public class App {

    public static void main(String[] args) throws IOException {
        String csvEntrada = "residuos.csv";
        String txtSalida  = "factura.txt";

        try (BufferedReader br = new BufferedReader(new FileReader(csvEntrada));
             BufferedWriter bw = new BufferedWriter(new FileWriter(txtSalida))) {

            // Tarea 7 — Paso 2: ignorar cabecera
            br.readLine();

            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) continue;

                // Paso 3: separar campos
                String[] campos = linea.split(";");

                // Paso 4: crear objeto Radionuclido
                String id          = campos[0].trim();
                String isotopo     = campos[1].trim();
                double actEsp      = Double.parseDouble(campos[2].trim());
                double masa        = Double.parseDouble(campos[3].trim());
                LocalDateTime fecha = LocalDateTime.now();
                
                Radionuclido residuo = new Radionuclido(id, isotopo, actEsp, masa, fecha);

                // Pasos 5 y 6: generar y escribir bloque de factura
                bw.write(residuo.toFactura());
                bw.newLine();
            }
        }

        System.out.println("Factura generada en " + txtSalida);
    }
}

import modelo.*;
import servicio.*;
import excepciones.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("====================================================================");
        System.out.println("       SISTEMA DE GESTION DE TRAMITES CIUDADANOS (v1.0)             ");
        System.out.println("       Modulo: Licencia de Conducir - Interfaz de Consola           ");
        System.out.println("====================================================================\n");

        GestorTramites gestor = new GestorTramites();

        System.out.println("▶ INICIO DEL PROCESO: Tramite de Licencia de Conducir\n");

        System.out.println("[1] INGRESO DE DATOS DEL CIUDADANO (via teclado):");
        System.out.print("    - ID Ciudadano: "); String id = scanner.nextLine();
        System.out.print("    - Nombre: "); String nombre = scanner.nextLine();
        System.out.print("    - Apellido Paterno: "); String apP = scanner.nextLine();
        System.out.print("    - Apellido Materno: "); String apM = scanner.nextLine();
        System.out.print("    - CURP (18 caracteres): "); String curp = scanner.nextLine();
        System.out.print("    - Domicilio: "); String domicilio = scanner.nextLine();

        try {
            Ciudadano c1 = new Ciudadano(id, nombre, apP, apM, curp, domicilio);
            System.out.println("    [OK] Ciudadano registrado exitosamente.\n");

            System.out.println("[2] SELECCION DE TIPO DE LICENCIA:");
            System.out.println("    Opciones: automovilista, motociclista, chofer, conductor");
            System.out.print("    - Ingrese tipo: "); String tipoLicencia = scanner.nextLine();
            
            SolicitudLicencia sol = gestor.registrarSolicitud(c1, tipoLicencia);
            System.out.println("    - Folio generado: " + sol.getFolio());
            System.out.println("    - Tipo de tramite: " + sol.getTipo().getNombre());
            System.out.println("    [FASE ACTUAL]: " + sol.getEstado().toUpperCase() + "\n");

            System.out.println("[3] CARGA DE REQUISITOS:");
            sol.agregarRequisito(new Requisito("CURP"));
            sol.agregarRequisito(new Requisito("Comprobante de domicilio"));
            sol.agregarRequisito(new Requisito("Identificacion oficial"));
            
            System.out.println("    - Marcando requisitos como entregados...");
            gestor.entregarRequisito(sol, "CURP");
            gestor.entregarRequisito(sol, "Comprobante de domicilio");
            gestor.entregarRequisito(sol, "Identificacion oficial");
            
            sol.avanzarARevision();
            System.out.println("    [FASE ACTUAL]: " + sol.getEstado().toUpperCase() + "\n");

            System.out.println("[4] REGISTRO DE PAGO:");
            System.out.println("    - Costo del tramite: $" + sol.getTipo().getCostoBase());
            System.out.print("    - Ingrese monto a pagar: $"); double montoPago = scanner.nextDouble();
            scanner.nextLine();
            System.out.print("    - Folio de pago bancario: "); String folioPago = scanner.nextLine();
            
            gestor.procesarPago(sol, montoPago, folioPago);
            System.out.println("    [OK] Pago procesado y acreditado correctamente.\n");

            System.out.println("[5] PROGRAMACION DE CITA:");
            System.out.print("    - Fecha (YYYY-MM-DD): "); String fecha = scanner.nextLine();
            System.out.print("    - Hora (HH:MM): "); String hora = scanner.nextLine();
            gestor.programarCita(sol, fecha, hora);
            System.out.println("    [OK] Cita asignada.\n");

            System.out.println("[6] RESOLUCION ADMINISTRATIVA:");
            ServidorPublico sp = new ServidorPublico("SP01", "Juan", "Perez", "Gomez", "Jefe de Ventanilla", "Secretaria de Movilidad");
            sol.cambiarEstado("En proceso de emision");
            System.out.println("    [FASE ACTUAL]: " + sol.getEstado().toUpperCase());
            
            String resolucion = sp.emitirResolucion(sol, true);
            System.out.println("    [RESOLUCION FINAL]: " + resolucion + "\n");
            
            System.out.println("====================================================================");
            System.out.println("[OK] TRAMITE COMPLETADO CON EXITO.");
            System.out.println("====================================================================\n\n");

        } catch (Exception e) {
            System.out.println("[ERROR] " + e.getMessage() + "\n");
        }

        System.out.println("▶ PRUEBAS DE MANEJO DE EXCEPCIONES (Robustez del Sistema)\n");

        System.out.println("Prueba A: Intento de registro con CURP invalida");
        try {
            new Ciudadano("C002", "Pedro", "Ramirez", "Soto", "CURP-MALA", "Calle 5");
        } catch (CURPInvalidaException e) {
            System.out.println("    [EXCEPCION] " + e.getMessage());
        }

        System.out.println("\nPrueba B: Intento de avanzar de fase sin requisitos");
        try {
            Ciudadano c3 = new Ciudadano("C003", "Ana", "Torres", "Vega", "TOVA850520MDFRNL08", "Calle 10");
            SolicitudLicencia sol2 = gestor.registrarSolicitud(c3, "motociclista");
            sol2.agregarRequisito(new Requisito("CURP"));
            sol2.avanzarARevision();
        } catch (RequisitoFaltanteException e) {
            System.out.println("    [EXCEPCION] " + e.getMessage());
        } catch (CURPInvalidaException e) {
            System.out.println("    [EXCEPCION] " + e.getMessage());
        }

        System.out.println("\nPrueba C: Intento de pago con monto insuficiente");
        try {
            Ciudadano c4 = new Ciudadano("C004", "Luis", "Garcia", "Mora", "GAML920315HDFRDS09", "Calle 20");
            SolicitudLicencia sol3 = gestor.registrarSolicitud(c4, "chofer");
            gestor.procesarPago(sol3, 500.00, "PAY-002");
        } catch (PagoInsuficienteException e) {
            System.out.println("    [EXCEPCION] " + e.getMessage());
        } catch (CURPInvalidaException e) {
            System.out.println("    [EXCEPCION] " + e.getMessage());
        }

        System.out.println("\n====================================================================");
        System.out.println("Fin de la ejecucion. Sistema operando con normalidad.");
        System.out.println("====================================================================");
        
        scanner.close();
    }
}

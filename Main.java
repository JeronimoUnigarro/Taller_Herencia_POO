import java.util.*;

public class Main {
    public static void main(String[] args) {
        App app = new App();
        app.seedData();
        app.run();
    }
}


class App {
    private List<Vehiculo> vehiculos = new ArrayList<>();
    private Scanner sc = new Scanner(System.in);

    void seedData() {
        
        Auto a1 = new Auto("ABC-123", "Toyota", "Corolla", 50000, 5);
        Moto m1 = new Moto("MTO-11", "Honda", "CB125", 12000);
        Camioneta c1 = new Camioneta("CMM-900", "Ford", "Ranger", 80000, 1000);
        AutoElectrico ae1 = new AutoElectrico("ELEC-01", "Nissan", "Leaf", 30000, 5, 80);
        CamionetaElectrica ce1 = new CamionetaElectrica("ELEC-02", "Tesla", "SemiLite", 20000, 1500, 60);

       
        EstrategiaPrecio est = new PrecioEstandar();
        a1.setEstrategia(est);
        m1.setEstrategia(est);
        c1.setEstrategia(est);
        ae1.setEstrategia(new PrecioFinde());
        ce1.setEstrategia(new PrecioLargoPlazo());

        vehiculos.add(a1);
        vehiculos.add(m1);
        vehiculos.add(c1);
        vehiculos.add(ae1);
        vehiculos.add(ce1);
    }

    void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Menú Alquiler Vehículos ---");
            System.out.println("1) Listar vehículos");
            System.out.println("2) Asignar estrategia de precio a un vehículo");
            System.out.println("3) Simular alquiler");
            System.out.println("4) Recargar vehículo eléctrico");
            System.out.println("5) Ejecutar pruebas básicas");
            System.out.println("0) Salir");
            System.out.print("Seleccione una opción: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1": listarVehiculos(); break;
                case "2": asignarEstrategiaMenu(); break;
                case "3": simularAlquilerMenu(); break;
                case "4": recargarMenu(); break;
                case "5": runTests(); break;
                case "0": running = false; break;
                default: System.out.println("Opción no válida.");
            }
        }
        System.out.println("Saliendo... Gracias.");
    }

    void listarVehiculos() {
        System.out.println("\n--- Lista de vehículos ---");
        for (int i = 0; i < vehiculos.size(); i++) {
            Vehiculo v = vehiculos.get(i);
            System.out.printf("%d) %s - %s\n", i, v.getClass().getSimpleName(), v);
            System.out.print("   Interfaces: ");
            List<String> ifs = new ArrayList<>();
            if (v instanceof Rentable) ifs.add("Rentable");
            if (v instanceof Asegurable) ifs.add("Asegurable");
            if (v instanceof Electrico) ifs.add("Electrico");
            System.out.println(String.join(", ", ifs));
            System.out.println("   Estrategia: " + (v.getEstrategia() == null ? "(ninguna)" : v.getEstrategia().getClass().getSimpleName()));
        }
    }

    void asignarEstrategiaMenu() {
        listarVehiculos();
        System.out.print("Seleccione índice de vehículo para asignar estrategia: ");
        int idx = readIntIndex();
        if (!validIndex(idx)) return;
        System.out.println("Elija estrategia: 1) PrecioEstandar 2) PrecioFinde 3) PrecioLargoPlazo");
        String opt = sc.nextLine().trim();
        EstrategiaPrecio e = null;
        switch (opt) {
            case "1": e = new PrecioEstandar(); break;
            case "2": e = new PrecioFinde(); break;
            case "3": e = new PrecioLargoPlazo(); break;
            default: System.out.println("Opción inválida."); return;
        }
        vehiculos.get(idx).setEstrategia(e);
        System.out.println("Estrategia asignada.");
    }

    void simularAlquilerMenu() {
        listarVehiculos();
        System.out.print("Seleccione índice de vehículo a alquilar: ");
        int idx = readIntIndex();
        if (!validIndex(idx)) return;
        Vehiculo v = vehiculos.get(idx);
        System.out.print("Cantidad de días: ");
        int dias = readInt();
        if (dias <= 0) { System.out.println("Días debe ser mayor que 0."); return; }
        Alquiler alq = new Alquiler(v, dias);
        try {
            alq.calcularTotal();
            System.out.printf("Total alquiler por %d días: %.2f\n", dias, alq.getTotal());
        } catch (IllegalStateException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    void recargarMenu() {
        List<Integer> electrics = new ArrayList<>();
        System.out.println("Vehículos eléctricos disponibles:");
        for (int i = 0; i < vehiculos.size(); i++) {
            if (vehiculos.get(i) instanceof Electrico) {
                System.out.printf("%d) %s - nivel: %d\n", i, vehiculos.get(i), ((Electrico)vehiculos.get(i)).nivelBateria());
                electrics.add(i);
            }
        }
        if (electrics.isEmpty()) { System.out.println("No hay vehículos eléctricos."); return; }
        System.out.print("Seleccione índice a recargar: ");
        int idx = readIntIndex();
        if (!validIndex(idx) || !(vehiculos.get(idx) instanceof Electrico)) { System.out.println("Índice inválido o no es eléctrico."); return; }
        System.out.print("Minutos a recargar: ");
        int mins = readInt();
        if (mins <= 0) { System.out.println("Minutos deben ser mayor que 0."); return; }
        Electrico e = (Electrico) vehiculos.get(idx);
        e.recargar(mins);
        System.out.println("Recarga realizada. Nivel batería: " + e.nivelBateria());
    }

    
    int readInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); } catch (Exception ex) { return Integer.MIN_VALUE; }
    }
    int readIntIndex() {
        try { return Integer.parseInt(sc.nextLine().trim()); } catch (Exception ex) { return -1; }
    }
    boolean validIndex(int idx) { if (idx < 0 || idx >= vehiculos.size()) { System.out.println("Índice fuera de rango."); return false; } return true; }

    
    void runTests() {
        System.out.println("\n--- Ejecutando pruebas básicas ---");
        
        Rentable r1 = vehiculos.get(0); 
        Rentable r2 = vehiculos.get(1); 
        Rentable r3 = vehiculos.get(3); 
        int dias = 5;
        System.out.printf("Polimorfismo: Auto total=%.2f, Moto total=%.2f, AutoElectrico total=%.2f (dias=%d)\n",
            r1.calcularPrecioAlquiler(dias), r2.calcularPrecioAlquiler(dias), r3.calcularPrecioAlquiler(dias), dias);

        
        Vehiculo sample = vehiculos.get(0);
        sample.setEstrategia(new PrecioEstandar());
        double tEst = sample.calcularPrecioAlquiler(12);
        sample.setEstrategia(new PrecioLargoPlazo());
        double tLargo = sample.calcularPrecioAlquiler(12);
        System.out.printf("Estrategias: Estandar=%.2f, LargoPlazo=%.2f (dias=12)\n", tEst, tLargo);

        
        Vehiculo moto = vehiculos.get(1);
        double seguroMoto = (moto instanceof Asegurable) ? ((Asegurable)moto).calcularSeguro(3) : 0.0;
        System.out.printf("Moto es asegurable? %b, seguro calculado=%.2f\n", moto instanceof Asegurable, seguroMoto);

        
        for (Vehiculo v : vehiculos) {
            if (v instanceof Electrico) {
                Electrico el = (Electrico)v;
                int antes = el.nivelBateria();
                el.recargar(10000); 
                int despues = el.nivelBateria();
                System.out.printf("Recarga: %s antes=%d despues=%d (tope 100)\n", v.getPlaca(), antes, despues);
            }
        }

        System.out.println("Pruebas finalizadas. Revise salidas para verificar comportamientos.");
    }
}



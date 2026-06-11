/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Binarios;

import java.util.Scanner;
import java.io.IOException;

public class Empresa {

    public static void main(String[] args) {
        Scanner lea = new Scanner(System.in);
        EmpleadoManager mg = new EmpleadoManager();
        int opcion = 0;

        do {
            System.out.println("MENU\n");
            System.out.println("1- Agregar Empleado");
            System.out.println("2- Listar Empleados");
            System.out.println("3- Agregar Venta a Empleado");
            System.out.println("4- Pagar Empleado");
            System.out.println("5- Despedir Empleado");
            System.out.println("6- Imprimir Reporte Empleado");
            System.out.println("7- Salir");
            System.out.print("Escoja una opcion: ");

            opcion = leerEntero(lea);

            try {
                switch (opcion) {
                    case 1:
                        System.out.print("Nombre: ");
                        String nombre = lea.nextLine().trim();
                        System.out.print("Salario: ");
                        double salario = leerDouble(lea);
                        mg.addEmployee(nombre, salario);
                        System.out.println("Empleado agregado.");
                        break;

                    case 2:
                        mg.employeeList();
                        break;

                    case 3:
                        System.out.print("Codigo del empleado: ");
                        int codVenta = leerEntero(lea);
                        System.out.print("Monto de venta: ");
                        double monto = leerDouble(lea);
                        mg.addSaleToEmployee(codVenta, monto);
                        break;

                    case 4:
                        System.out.print("Codigo del empleado: ");
                        int codPago = leerEntero(lea);
                        mg.payEmployee(codPago);
                        break;

                    case 5:
                        System.out.print("Codigo del empleado: ");
                        int codFire = leerEntero(lea);
                        mg.fireEmployee(codFire);
                        break;

                    case 6:
                        System.out.print("Codigo del empleado: ");
                        int codReport = leerEntero(lea);
                        mg.printEmployee(codReport);
                        break;

                    case 7:
                        System.out.println("Saliendo...");
                        break;

                    default:
                        System.out.println("Opcion invalida.");
                }
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 7);

        lea.close();
    }

    static int leerEntero(Scanner lea) {
        String entrada = lea.nextLine().trim();
        if (entrada.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static double leerDouble(Scanner lea) {
        String entrada = lea.nextLine().trim();
        if (entrada.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(entrada);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}

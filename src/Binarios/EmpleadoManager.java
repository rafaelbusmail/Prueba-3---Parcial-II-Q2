/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Binarios;

import java.io.RandomAccessFile;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;

public class EmpleadoManager {

    private RandomAccessFile rcods, remps;

    public EmpleadoManager() {
        try {
            File mf = new File("company");
            mf.mkdir();
            rcods = new RandomAccessFile("company/codigo.emp", "rw");
            remps = new RandomAccessFile("company/empleado.emp", "rw");
            initCodes();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void initCodes() throws IOException {
        if (rcods.length() == 0) {
            rcods.writeInt(1);
        }
    }

    private int getCode() throws IOException {
        rcods.seek(0);
        int code = rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code + 1);
        return code;
    }

    public void addEmployee(String name, double salary) throws IOException {
        int code = getCode();
        remps.seek(remps.length());
        remps.writeInt(code);
        remps.writeUTF(name);
        remps.writeDouble(salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0); 
        createEmployeeFolder(code);
    }

    private String employeeFolder(int code) {
        return "company/empleado" + code;
    }

    private RandomAccessFile salesFilefor(int code) throws IOException {
        String dirPadre = employeeFolder(code);
        int yearActual = Calendar.getInstance().get(Calendar.YEAR);
        String path = dirPadre + "/ventas" + yearActual + ".emp";
        return new RandomAccessFile(path, "rw");
    }

    private RandomAccessFile billsFilefor(int code) throws IOException {
        String path = employeeFolder(code) + "/recibos.emp";
        return new RandomAccessFile(path, "rw");
    }

    private void createSaleFileFor(int code) throws IOException {
        RandomAccessFile ryear = salesFilefor(code);
        if (ryear.length() == 0) {
            for (int mes = 0; mes < 12; mes++) {
                ryear.writeDouble(0);
                ryear.writeBoolean(false);
            }
        }
        ryear.close();
    }

    private void createEmployeeFolder(int code) throws IOException {
        File edir = new File(employeeFolder(code));
        edir.mkdir();
        createSaleFileFor(code);
    }

    public void employeeList() throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int code = remps.readInt();
            String name = remps.readUTF();
            double sal = remps.readDouble();
            Date fecha = new Date(remps.readLong());
            long tdate = remps.readLong();
            if (tdate == 0) {
                System.out.println(code + " - " + name + " - Lps. " + sal + " - Contratado el: " + fecha);
            }
        }
    }

    private boolean isEmployeeActive(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int codeI = remps.readInt();
            remps.readUTF(); 
            remps.skipBytes(16); 
            long tdate = remps.readLong();

            if (codeI == code && tdate == 0) {
                return true;
            }
        }
        return false;
    }

    public boolean fireEmployee(int code) throws IOException {
        if (isEmployeeActive(code)) {
            remps.seek(0);
            while (remps.getFilePointer() < remps.length()) {
                int codeI = remps.readInt();
                String name = remps.readUTF();
                remps.skipBytes(16); 
                long posTdate = remps.getFilePointer(); 
                long tdate = remps.readLong();

                if (codeI == code && tdate == 0) {
                    remps.seek(posTdate); 
                    remps.writeLong(new Date().getTime()); 
                    System.out.println("Despidiendo a " + name);
                    return true;
                }
            }
        }
        System.out.println("Empleado no encontrado o ya fue despedido.");
        return false;
    }

    public void addSaleToEmployee(int code, double monto) throws IOException {
        if (!isEmployeeActive(code)) {
            System.out.println("Empleado no encontrado o inactivo.");
            return;
        }

        RandomAccessFile rventas = salesFilefor(code);
        int mesActual = Calendar.getInstance().get(Calendar.MONTH);

        long pos = (long) mesActual * 9; 
        rventas.seek(pos);
        double montoActual = rventas.readDouble();
        rventas.seek(pos);
        rventas.writeDouble(montoActual + monto);
        rventas.close();

        System.out.println("Venta de Lps. " + monto + " agregada al empleado " + code);
    }

    private boolean isEmployeePayed(int code) throws IOException {
        RandomAccessFile rventas = salesFilefor(code);
        int mesActual = Calendar.getInstance().get(Calendar.MONTH);

        long pos = (long) mesActual * 9;
        rventas.seek(pos);
        rventas.skipBytes(8);      
        boolean pagado = rventas.readBoolean();
        rventas.close();
        return pagado;
    }

    public void payEmployee(int code) throws IOException {
        if (!isEmployeeActive(code) || isEmployeePayed(code)) {
            System.out.println("No se pudo pagar.");
            return;
        }

        String name = "";
        double salary = 0;

        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int codeI = remps.readInt();
            String tempName = remps.readUTF();
            double tempSalary = remps.readDouble();
            remps.skipBytes(8); 
            long tdate = remps.readLong(); 

            if (codeI == code && tdate == 0) {
                name = tempName;
                salary = tempSalary;
                break;
            }
        }

        int añoActual = Calendar.getInstance().get(Calendar.YEAR);
        int mesActual = Calendar.getInstance().get(Calendar.MONTH);

        RandomAccessFile rventas = salesFilefor(code);
        long posVentas = (long) mesActual * 9;
        rventas.seek(posVentas);
        double ventas = rventas.readDouble();

        double sueldo = salary + (ventas * 0.10);
        double deduccion = sueldo * 0.035;
        double total = sueldo - deduccion;

        RandomAccessFile rrecibos = billsFilefor(code);
        rrecibos.seek(rrecibos.length());
        rrecibos.writeLong(Calendar.getInstance().getTimeInMillis());
        rrecibos.writeDouble(sueldo);
        rrecibos.writeDouble(deduccion);
        rrecibos.writeInt(añoActual);
        rrecibos.writeInt(mesActual);
        rrecibos.close();

        rventas.seek(posVentas + 8);
        rventas.writeBoolean(true);
        rventas.close();

        System.out.println("Empleado " + name + " se le pago Lps. " + total);
    }

    public void printEmployee(int code) throws IOException {
        if (!isEmployeeActive(code)) {
            System.out.println("Empleado no encontrado o inactivo.");
            return;
        }

        String name = "";
        double salary = 0;
        long hireDate = 0;

        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int codeI = remps.readInt();
            String tempName = remps.readUTF();
            double tempSalary = remps.readDouble();
            long tempHireDate = remps.readLong();
            long tdate = remps.readLong();

            if (codeI == code && tdate == 0) {
                name = tempName;
                salary = tempSalary;
                hireDate = tempHireDate;
                break;
            }
        }

        Date cdate = new Date(hireDate);

        System.out.println("Codigo: " + code
                + " Nombre: " + name
                + " Salario: " + salary
                + " Fecha de contratacion: " + cdate);

        RandomAccessFile rventas = salesFilefor(code);
        rventas.seek(0);
        double totalAnual = 0;
        for (int mes = 0; mes < 12; mes++) {
            double montoMes = rventas.readDouble();
            rventas.readBoolean();
            System.out.println("Mes " + (mes + 1) + " : " + montoMes);
            totalAnual += montoMes;
        }
        rventas.close();
        System.out.println("Total de ventas del año: " + totalAnual);

        RandomAccessFile rrecibos = billsFilefor(code);
        int totalRecibos = 0;
        totalRecibos = (int) (rrecibos.length() / 32);
        rrecibos.close();
        System.out.println("Total de pagos realizados: " + totalRecibos);
    }
}

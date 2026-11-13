
package Lab10.Exercise2.Users;

import Lab10.Exercise2.Appointment;
import Lab10.Exercise2.Bill;
import Lab10.Exercise2.Hospital;

import java.util.Scanner;

public class Receptionist extends User {
    private Hospital hospital;

    public Receptionist(String name, int id, Hospital hospital) {
        super(name, id);
        this.hospital = hospital;
    }

    @Override
    public void run(Scanner scanner) {
        boolean hasAnswer = false;

        while (!hasAnswer) {
            System.out.println("""
                    Choose your action
                    #1 Give an appointment to patient
                    #2 Generate new bill
                    #3 Assign existing bill
                    #4 Exit from current menu""");

            switch (scanner.nextLine().toLowerCase()) {
                case "1":
                    giveAppointment(scanner);
                    break;
                case "2":
                    generateBill(scanner);
                    break;
                case "3":
                    assignBill(scanner);
                    break;
                case "4":
                    hasAnswer = true;
                    break;
                default:
                    System.out.println("Invalid data. Try again");
            }
        }
    }

    private Patient selectPatient(Scanner scanner) {
        hospital.printPatient();
        System.out.println("Enter patient ID:");

        while (true) {
            int input = Integer.parseInt(scanner.nextLine());
            Patient patient = hospital.findPatientById(input);

            if (patient != null) {
                return patient;
            }

            System.out.println("Patient with #" + input + " ID doesn't exist. Try again:");
        }
    }

    private void giveAppointment(Scanner scanner) {
        Patient patient = selectPatient(scanner);

        Appointment appointment = new Appointment(patient, this);

        if (patient.setAppointment(appointment)) {
            System.out.println("The appointment is assigned to the patient");
        }
    }

    private void generateBill(Scanner scanner) {
        Patient patient = selectPatient(scanner);

        if (patient.hasBill()) {
            System.out.println("Patient already has a bill");
            return;
        }

        System.out.println("Enter name of new bill:");
        String name = scanner.nextLine();

        System.out.println("Enter ID of new bill:");
        int id = Integer.parseInt(scanner.nextLine());

        if (hospital.findBillById(id) != null) {
            System.out.println("Bill with this ID already exists");
            return;
        }

        System.out.println("Enter amount of new bill:");
        int amount = Integer.parseInt(scanner.nextLine());

        Bill bill = new Bill(name, id, amount);

        if (patient.setUserBill(bill)) {
            hospital.addBill(bill);
            System.out.println("Bill successfully generated and assigned to patient");
        }
    }

    private void assignBill(Scanner scanner) {
        Patient patient = selectPatient(scanner);

        if (patient.hasBill()) {
            System.out.println("Patient already has a bill");
            return;
        }

        hospital.printBills();

        System.out.println("Enter bill ID:");
        int id = Integer.parseInt(scanner.nextLine());

        Bill bill = hospital.findBillById(id);

        if (bill == null) {
            System.out.println("Bill not found");
            return;
        }

        if (patient.setUserBill(bill)) {
            System.out.println("Bill successfully assigned to patient");
        }
    }
}

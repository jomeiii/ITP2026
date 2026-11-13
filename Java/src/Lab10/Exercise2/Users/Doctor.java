
package Lab10.Exercise2.Users;

import Lab10.Exercise2.Hospital;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Doctor extends User {
    private Hospital hospital;
    private List<Patient> patients;

    public Doctor(String name, int id, Hospital hospital) {
        super(name, id);
        this.hospital = hospital;
        this.patients = new ArrayList<>();
    }

    private void checkPatient(Scanner scanner) {
        hospital.printPatient();
        System.out.println("Enter patient ID:");

        int id = Integer.parseInt(scanner.nextLine());
        Patient patient = hospital.findPatientById(id);

        if (patient == null) {
            System.out.println("Patient not found");
            return;
        }

        if (patient.getDoctor() != null) {
            System.out.println("Patient is already assigned to another doctor");
            return;
        }

        patient.setDoctor(this);
        patients.add(patient);

        System.out.println("Patient successfully assigned to doctor");
    }

    private void printPatients() {
        System.out.println("List of your patients");

        if (patients.isEmpty()) {
            System.out.println("You don't have any patients");
            return;
        }

        for (Patient patient : patients) {
            System.out.println("#" + patient.getId() + " " + patient.getName());
        }
    }

    @Override
    public void run(Scanner scanner) {
        boolean hasAnswer = false;

        while (!hasAnswer) {
            System.out.println("""
                    Choose your action
                    #1 Check patient
                    #2 View your patients
                    #3 Exit from current menu""");

            switch (scanner.nextLine().toLowerCase()) {
                case "1":
                    checkPatient(scanner);
                    break;
                case "2":
                    printPatients();
                    break;
                case "3":
                    hasAnswer = true;
                    break;
                default:
                    System.out.println("Invalid data. Try again");
            }
        }
    }
}

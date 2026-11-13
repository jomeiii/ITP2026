package Lab10.Exercise2.Users;

import Lab10.Exercise2.Appointment;
import Lab10.Exercise2.Bill;

import Lab10.Exercise2.Users.Doctor;

import java.util.Scanner;

public class Patient extends User {
    private Bill userBill;
    private Appointment appointment;
    private Doctor doctor;

    public Patient(String name, int id) {
        super(name, id);
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public boolean hasBill() {
        return userBill != null;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public boolean setDoctor(Doctor doctor) {
        if (this.doctor != null || doctor == null) {
            return false;
        }

        this.doctor = doctor;
        return true;
    }

    public boolean setUserBill(Bill bill) {
        if (userBill != null) {
            System.out.println("Patient already has a bill");
            return false;
        }

        userBill = bill;
        return true;
    }

    public boolean setAppointment(Appointment appointment) {
        if (this.appointment != null) {
            System.out.println("Patient already has a appointment");
            return false;
        }

        this.appointment = appointment;
        return true;
    }

    @Override
    public void run(Scanner scanner) {
        System.out.println(name + "(#" + id + "), do you want to pay the bill? y/n");
        boolean hasAnswer = false;
        while (!hasAnswer) {
            switch (scanner.nextLine().toLowerCase()) {
                case "y":
                    if (userBill == null) {
                        System.out.println("You don't have a bill yet");
                        hasAnswer = true;
                        break;
                    }

                    if (userBill.pay()) {
                        System.out.println("Bill " + userBill.getName() + "(" + userBill.getId() + ") successfully paid");
                    } else {
                        System.out.println("Bill is already paid");
                    }
                    hasAnswer = true;
                    break;
                case "n":
                    System.out.println("Okay, you can pay later");
                    hasAnswer = true;
                    break;
                default:
                    System.out.println("Invalid input data. Try again");
            }
        }
    }
}

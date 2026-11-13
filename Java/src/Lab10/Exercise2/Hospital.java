package Lab10.Exercise2;

import Lab10.Exercise2.Users.Doctor;
import Lab10.Exercise2.Users.Patient;
import Lab10.Exercise2.Users.Receptionist;
import Lab10.Exercise2.Users.User;

import java.util.ArrayList;
import java.util.List;

public class Hospital {
    private List<Patient> patients;
    private List<Doctor> doctors;
    private List<Receptionist> receptionists;

    private List<Bill> bills;

    public Hospital() {
        patients = new ArrayList<>();
        doctors = new ArrayList<>();
        receptionists = new ArrayList<>();
        bills = new ArrayList<>();
    }

    public void addBill(Bill bill){
        bills.add(bill);
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public void addReceptionist(Receptionist receptionist) {
        receptionists.add(receptionist);
    }

    public void printPatient() {
        System.out.println("List of patients");
        for (Patient p : patients) {
            System.out.println("#" + p.getId() + " " + p.getName());
        }
    }

    public Patient findPatientById(int id) {
        for (Patient patient : patients) {
            if (patient.getId() == id) {
                return patient;
            }
        }
        return null;
    }

    public Doctor findDoctorById(int id) {
        for (Doctor doctor : doctors) {
            if (doctor.getId() == id) {
                return doctor;
            }
        }
        return null;
    }

    public Receptionist findReceptionistById(int id) {
        for (Receptionist receptionist : receptionists) {
            if (receptionist.getId() == id) {
                return receptionist;
            }
        }
        return null;
    }

    public User findUserById(int id) {
        Patient patient = findPatientById(id);
        if (patient != null) return patient;

        Doctor doctor = findDoctorById(id);
        if (doctor != null) return doctor;

        Receptionist receptionist = findReceptionistById(id);
        if (receptionist != null) return receptionist;

        return null;
    }

    public Bill findBillById(int id) {
        for (Bill bill : bills) {
            if (bill.getId() == id) {
                return bill;
            }
        }
        return null;
    }

    public void printBills() {
        System.out.println("List of bills");

        if (bills.isEmpty()) {
            System.out.println("No bills available");
            return;
        }

        for (Bill bill : bills) {
            System.out.println("#" + bill.getId() + " " + bill.getName() + " - " + bill.getAmount());
        }
    }
}

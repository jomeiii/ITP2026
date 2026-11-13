package Lab10.Exercise2;

import Lab10.Exercise2.Users.Patient;
import Lab10.Exercise2.Users.Receptionist;

public class Appointment {
    private Patient patient;
    private Receptionist receptionist;

    public Appointment(Patient patient, Receptionist receptionist) {
        this.patient = patient;
        this.receptionist = receptionist;
    }
}

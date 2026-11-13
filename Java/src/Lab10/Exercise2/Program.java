package Lab10.Exercise2;

import Lab10.Exercise2.Users.Doctor;
import Lab10.Exercise2.Users.Patient;
import Lab10.Exercise2.Users.Receptionist;
import Lab10.Exercise2.Users.User;

import java.util.Scanner;

public class Program {
    private static Hospital hospital;

    static void main() {
        hospital = new Hospital();
        Scanner scanner = new Scanner(System.in);
        while (true) {
            User user = null;
            System.out.println("""
                    ----Main menu----
                    Enter your id""");
            int id = Integer.parseInt(scanner.nextLine());
            user = hospital.findUserById(id);
            if (user != null) {
                System.out.println("Now you in profile of user " + user.getName() + "(#" + user.getId() + ")");
            } else {
                System.out.println("User doesn't exist. Crating new user");
                System.out.println("Enter your name");
                String name = scanner.nextLine();
                System.out.println("""
                        Enter number of your usertype
                        #1 Patient
                        #2 Receptionist
                        #3 Doctor\
                        """);

                boolean hasAnswer = false;
                while (!hasAnswer) {
                    switch (scanner.nextLine()) {
                        case "1":
                            user = new Patient(name, id);
                            hospital.addPatient((Patient) user);
                            hasAnswer = true;
                            break;
                        case "2":
                            user = new Receptionist(name, id, hospital);
                            hospital.addReceptionist((Receptionist) user);
                            hasAnswer = true;
                            break;
                        case "3":
                            user = new Doctor(name, id, hospital);
                            hospital.addDoctor((Doctor) user);
                            hasAnswer = true;
                            break;
                        default:
                            System.out.println("Invalid data. Try again");
                    }
                }
            }
            user.run(scanner);
        }
    }
}

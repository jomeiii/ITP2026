package Lab10.Exercise6;

import java.time.LocalDate;

public class User {
    private final int id;
    private final String name;
    private LocalDate membershipExpiration;

    public User(int id, String name) {
        this.id = id;
        this.name = name;
        this.membershipExpiration = null;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean hasActiveMembership() {
        return membershipExpiration != null &&
                !membershipExpiration.isBefore(LocalDate.now());
    }

    public void createMembership() {
        membershipExpiration = LocalDate.now().plusDays(30);
    }

    public void extendMembership() {
        LocalDate startDate = hasActiveMembership()
                ? membershipExpiration
                : LocalDate.now();

        membershipExpiration = startDate.plusDays(30);
    }

    public LocalDate getMembershipExpiration() {
        return membershipExpiration;
    }

    @Override
    public String toString() {
        return "#" + id + " | " + name +
                " | Membership expires: " + membershipExpiration;
    }
}
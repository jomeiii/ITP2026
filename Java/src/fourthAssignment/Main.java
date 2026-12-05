// s.dresviannikov@innopolis.unirestiry

package fourthAssignment;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.*;
import java.util.regex.Pattern;

public final class Main {
    private static final int INFO_NUMBER_INDEX = 1;
    private static final int TOP_COUNT_INDEX = 1;
    private static final int WITHDRAW_NUMBER_INDEX = 1;
    private static final int ENROLL_NUMBER_INDEX = 1;
    private static final int BENEFIT_NUMBER_INDEX = 1;
    private static final int BENEFIT_CATEGORY_INDEX = 2;
    private static final int BENEFIT_DATE_INDEX = 3;
    private static final int DIRECT_NUMBER_INDEX = 1;
    private static final int DIRECT_KIND_INDEX = 2;
    private static final int SUBMIT_SNILS_INDEX = 1;
    private static final int SUBMIT_KIND_INDEX = 2;
    private static final int MIN_PREFERENCES = 1;
    private static final int MAX_PREFERENCES = 3;
    private static final int APPLICATION_NUMBER_WIDTH = 6;
    private static final int GROUP_KIND_CODE_INDEX = 1;
    private static final int GROUP_NAME_INDEX = 2;
    private static final int GROUP_MIN_AGE_INDEX = 3;
    private static final int GROUP_MAX_AGE_INDEX = 4;
    private static final int GROUP_CAPACITY_INDEX = 5;
    private static final int GROUP_PRICE_INDEX = 6;
    private static final int GROUP_WITH_PRICE_LENGTH = 7;
    private static final int MIN_ALLOWED_AGE = 2;
    private static final int MIN_GROUP_CAPACITY = 1;
    private static final Pattern KINDERGARTEN_CODE_PATTERN = Pattern.compile("[a-zA-Z0-9]{1,10}");
    private LocalDate currentDate;
    private List<Application> applications;
    private Registry<String, Kindergarten> kindergartens;
    private Registry<String, Child> children;
    private List<Application> queue;
    private Registry<String, Application> applicationRegistry;
    private Set<String> activeChildren;
    private boolean queueDirty;
    private int successfulSubmissionCount;

    public Main() {
        applications = new ArrayList<>();
        queue = new ArrayList<>();

        kindergartens = new Registry<>();
        children = new Registry<>();
        applicationRegistry = new Registry<>();

        activeChildren = new HashSet<>();
        queueDirty = true;

        successfulSubmissionCount = 0;
    }

    public static void main(String[] args) {
        Main program = new Main();

        try (Scanner scanner = new Scanner(new FileInputStream("input.txt"));
             PrintWriter writer = new PrintWriter("output.txt")) {

            int q = Integer.parseInt(scanner.nextLine());

            for (int i = 0; i < q; i++) {
                String command = scanner.nextLine();
                String result = program.execute(command);
                writer.println(result);
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String execute(String line) {
        String[] parts = line.split(" ");
        try {
            switch (parts[0]) {
                case "TODAY":
                    return todayExecute(parts);
                case "KINDERGARTEN":
                    return kindergartenExecute(parts);
                case "GROUP":
                    return groupExecute(parts);
                case "CHILD":
                    return childExecute(parts);
                case "SUBMIT":
                    return submitExecute(parts);
                case "DIRECT":
                    return directExecute(parts);
                case "ALLOCATE":
                    return allocateExecute();
                case "BENEFIT":
                    return benefitExecute(parts);
                case "ENROLL":
                    return enrollExecute(parts);
                case "WITHDRAW":
                    return withdrawExecute(parts);
                case "TOP":
                    return topExecute(parts);
                case "INFO":
                    return infoExecute(parts);
                default:
                    return "SOME ERROR";
            }
        } catch (Exception e) {
            return "ERROR " + e.getMessage();
        }
    }

    public String todayExecute(String[] parts) throws ValidationException {
        LocalDate newDate = LocalDate.parse(parts[1]);

        if (currentDate != null && newDate.isBefore(currentDate)) {
            throw new ValidationException();
        }

        currentDate = newDate;
        queueDirty = true;

        List<String> expiredApplications = new ArrayList<>();

        for (Application application : applications) {
            if (application.getStatus() == ApplicationStatus.OFFERED
                    && application.getOffer().getExpiresAt().isBefore(newDate)) {

                application.expireOffer();
                queue.add(application);
                expiredApplications.add(application.getNumber());
            }
        }

        StringBuilder result = new StringBuilder("EXPIRED ");
        result.append(expiredApplications.size());

        for (String number : expiredApplications) {
            result.append(" ").append(number);
        }

        return result.toString();
    }

    public String kindergartenExecute(String[] parts) throws ValidationException {
        String code = parts[1];
        if (!KINDERGARTEN_CODE_PATTERN.matcher(code).matches() || kindergartens.findValue(code) != null) {
            throw new ValidationException();
        }
        kindergartens.add(code, new Kindergarten(code));
        return "KINDERGARTEN_ADDED";
    }

    public String groupExecute(String[] parts) throws ValidationException, NotFoundException {
        Kindergarten kindergarten = kindergartens.findValue(parts[GROUP_KIND_CODE_INDEX]);
        if (kindergarten == null) {
            throw new NotFoundException();
        }

        String name = parts[GROUP_NAME_INDEX];
        int minAge = Integer.parseInt(parts[GROUP_MIN_AGE_INDEX]);
        int maxAge = Integer.parseInt(parts[GROUP_MAX_AGE_INDEX]);
        int capacity = Integer.parseInt(parts[GROUP_CAPACITY_INDEX]);

        if (minAge < MIN_ALLOWED_AGE || minAge >= maxAge || capacity < MIN_GROUP_CAPACITY) {
            throw new ValidationException();
        }

        Group group;
        if (parts.length == GROUP_WITH_PRICE_LENGTH) {
            int price = Integer.parseInt(parts[GROUP_PRICE_INDEX]);

            if (price < 0) {
                throw new ValidationException();
            }

            group = new PaidGroup(name, minAge, maxAge, capacity, price);
        } else {
            group = new UnpaidGroup(name, minAge, maxAge, capacity);
        }

        kindergarten.addGroup(group);
        return "GROUP_ADDED";
    }

    public String childExecute(String[] parts) throws ValidationException {
        String snils = parts[1];
        LocalDate birthDate = LocalDate.parse(parts[2]);
        if (birthDate.isAfter(currentDate)) {
            throw new ValidationException();
        }

        Child child = new Child(snils, birthDate);
        String canonicalSnils = child.getSnils();
        children.add(canonicalSnils, child);
        return "CHILD_ADDED " + canonicalSnils;
    }

    public String submitExecute(String[] parts) throws ValidationException, NotFoundException {
        String snils = Child.getCanonicalSnils(parts[SUBMIT_SNILS_INDEX]);
        Child child = children.getValue(snils);
        int ageInMonths = child.getAgeInMonths(currentDate);
        String[] kindergartenCodes = parts[SUBMIT_KIND_INDEX].split(",");
        List<Kindergarten> preferred = new ArrayList<>();
        for (String code : kindergartenCodes) {
            preferred.add(kindergartens.getValue(code));
        }

        if (ageInMonths < 2 || ageInMonths > 96) {
            throw new ValidationException();
        }

        if (kindergartenCodes.length < MIN_PREFERENCES || kindergartenCodes.length > MAX_PREFERENCES) {
            throw new ValidationException();
        }

        Set<String> uniqueCodes = new HashSet<>();
        for (String code : kindergartenCodes) {
            if (!uniqueCodes.add(code)) {
                throw new ValidationException();
            }
        }
        if (activeChildren.contains(snils)) {
            throw new ValidationException();
        }

        int nextNumber = successfulSubmissionCount + 1;
        String number = currentDate.getYear() + "-" + String.format("%0" + APPLICATION_NUMBER_WIDTH + "d", nextNumber);

        Application application = new Application(number, currentDate, child, preferred);
        applicationRegistry.add(number, application);
        applications.add(application);
        queue.add(application);
        queueDirty = true;
        activeChildren.add(snils);
        successfulSubmissionCount++;
        return "SUBMITTED " + number;
    }

    public String directExecute(String[] parts)
            throws NotFoundException, StatusTransitionException, ValidationException, NoFreePlaceException {

        String number = parts[DIRECT_NUMBER_INDEX];
        String kindergartenCode = parts[DIRECT_KIND_INDEX];

        Application application = applicationRegistry.getValue(number);
        Kindergarten kindergarten = kindergartens.getValue(kindergartenCode);

        if (application.getStatus() != ApplicationStatus.IN_QUEUE) {
            throw new StatusTransitionException();
        }

        if (!application.getPreferred().contains(kindergarten)) {
            throw new ValidationException();
        }

        LocalDate septemberFirst = LocalDate.of(currentDate.getYear(), 9, 1);
        int ageInMonths = application.getChild().getAgeInMonths(septemberFirst);

        if (!kindergarten.hasGroupForAge(ageInMonths)) {
            throw new ValidationException();
        }

        Group group = kindergarten.findGroupWithFreePlace(ageInMonths);
        if (group == null) {
            throw new NoFreePlaceException();
        }

        LocalDate expiresAt = currentDate.plusDays(30);
        application.allocatePlace(kindergarten, group, expiresAt);
        queue.remove(application);
        return "OFFERED " + application.getOffer().getPlaceDescription();
    }

    public String allocateExecute() throws ValidationException {
        List<Application> allocatedApplications = new ArrayList<>();
        sortQueueIfNeeded();

        List<Application> remainingApplications = new ArrayList<>();
        for (Application application : queue) {
            boolean allocated = false;
            LocalDate septemberFirst = LocalDate.of(currentDate.getYear(), 9, 1);
            int ageInMonths = application.getChild().getAgeInMonths(septemberFirst);
            for (Kindergarten kindergarten : application.getPreferred()) {
                Group group = kindergarten.findGroupWithFreePlace(ageInMonths);

                if (group != null) {
                    LocalDate expiresAt = currentDate.plusDays(30);

                    application.allocatePlace(kindergarten, group, expiresAt);
                    allocatedApplications.add(application);

                    allocated = true;
                    break;
                }
            }

            if (!allocated) {
                remainingApplications.add(application);
            }
        }

        queue = remainingApplications;

        StringBuilder result = new StringBuilder("ALLOCATED ");
        result.append(allocatedApplications.size());
        for (Application application : allocatedApplications) {
            result.append(" ")
                    .append(application.getNumber())
                    .append("->")
                    .append(application.getOffer().getPlaceDescription());
        }

        return result.toString();
    }

    public String benefitExecute(String[] parts) throws NotFoundException, ValidationException {
        String number = parts[BENEFIT_NUMBER_INDEX];

        Application application = applicationRegistry.getValue(number);
        if (application.getStatus() != ApplicationStatus.IN_QUEUE
                && application.getStatus() != ApplicationStatus.OFFERED) {
            throw new ValidationException();
        }

        BenefitCategory category;
        try {
            category = BenefitCategory.valueOf(parts[BENEFIT_CATEGORY_INDEX]);
        } catch (IllegalArgumentException e) {
            throw new ValidationException();
        }

        if (category == BenefitCategory.NONE) {
            throw new ValidationException();
        }
        LocalDate validUntil = LocalDate.parse(parts[BENEFIT_DATE_INDEX]);

        if (validUntil.isBefore(currentDate)) {
            throw new ValidationException();
        }
        Benefit benefit = new Benefit(category, validUntil);
        application.addBenefit(benefit);
        if (application.getStatus() == ApplicationStatus.IN_QUEUE) {
            queueDirty = true;
        }

        return "BENEFIT_ADDED";
    }

    public String enrollExecute(String[] parts) throws NotFoundException, StatusTransitionException {
        String number = parts[ENROLL_NUMBER_INDEX];
        Application application = applicationRegistry.getValue(number);
        application.enroll();
        activeChildren.remove(application.getChild().getSnils());
        return "ENROLLED";
    }

    public String withdrawExecute(String[] parts)
            throws NotFoundException, StatusTransitionException, ValidationException {
        String number = parts[WITHDRAW_NUMBER_INDEX];
        Application application = applicationRegistry.getValue(number);
        application.withdraw();
        activeChildren.remove(application.getChild().getSnils());
        queue.remove(application);
        return "WITHDRAWN";
    }

    public String topExecute(String[] parts) {
        int k = Integer.parseInt(parts[TOP_COUNT_INDEX]);
        sortQueueIfNeeded();

        StringBuilder result = new StringBuilder("QUEUE ");
        result.append(queue.size());
        int limit = Math.min(k, queue.size());
        for (int i = 0; i < limit; i++) {
            result.append(" ").append(queue.get(i).getNumber());
        }

        return result.toString();
    }

    public String infoExecute(String[] parts) throws NotFoundException {
        String number = parts[INFO_NUMBER_INDEX];

        Application application = applicationRegistry.getValue(number);
        ApplicationStatus status = application.getStatus();
        BenefitCategory benefit = application.getBestBenefit(currentDate);
        String placement = "-";
        String expires = "-";

        if (status == ApplicationStatus.OFFERED
                || status == ApplicationStatus.ENROLLED) {
            placement = application.getOffer().getPlaceDescription();
        }

        if (status == ApplicationStatus.OFFERED) {
            expires = application.getOffer().getExpiresAt().toString();
        }

        return "INFO " + status + " " + benefit + " " + placement + " " + expires;
    }

    private void sortQueueIfNeeded() {
        if (queueDirty) {
            queue.sort(
                    Comparator.comparing((Application app) -> app.getBestBenefit(currentDate))
                            .thenComparing(Application::getSubmittedAt)
                            .thenComparingInt(app -> Integer.parseInt(
                                    app.getNumber().substring(app.getNumber().indexOf('-') + 1)
                            ))
            );

            queueDirty = false;
        }
    }
}

/**
 * Represents the base exception for all assignment-specific errors.
 */
class Exception extends java.lang.Exception {
    private final String message;

    public Exception(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}

/**
 * Represents an error when a referenced object cannot be found.
 */
class NotFoundException extends Exception {
    public NotFoundException() {
        super("Referenced child, kindergarten, or application not found");
    }
}

/**
 * Represents an error when the application has the wrong status.
 */
class StatusTransitionException extends Exception {
    public StatusTransitionException() {
        super("Command is not allowed in the current application status");
    }
}

/**
 * Represents an error when a command breaks another rule.
 */
class ValidationException extends Exception {
    public ValidationException() {
        super("Command violates a validation rule");
    }
}

/**
 * Represents an error when all suitable groups are full.
 */
class NoFreePlaceException extends Exception {
    public NoFreePlaceException() {
        super("All suitable groups are full");
    }
}

/**
 * Represents a group of the kindergarten system.
 */
abstract class Group {
    private final String name;
    private final int minAge;
    private final int maxAge;
    private final int capacity;
    private int occupiedPlaces;

    /**
     * Creates a new group with the specified name, age range, and capacity.
     *
     * @param name     the name of the group
     * @param minAge   the minimum accepted age in months
     * @param maxAge   the maximum accepted age in months
     * @param capacity the maximum number of children in the group
     */
    protected Group(String name, int minAge, int maxAge, int capacity) {
        this.name = name;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.capacity = capacity;
    }

    /**
     * Returns a name of the group.
     *
     * @return the group name
     */
    public String getName() {
        return name;
    }

    /**
     * Checks whether the specified age falls within the group's age range.
     *
     * @param months the child's age in months
     * @return true if the age is within the accepted range, false otherwise
     */
    public boolean acceptsAge(int months) {
        return minAge <= months && months <= maxAge;
    }

    /**
     * Checks whether the group has at least one free place.
     *
     * @return true if the group has a free place, false otherwise
     */
    public boolean hasFreePlace() {
        return occupiedPlaces < capacity;
    }

    /**
     * Reserves one place in the group.
     *
     * @throws ValidationException if the group doesn't have free place
     */
    public void reservePlace() throws ValidationException {
        if (!hasFreePlace()) {
            throw new ValidationException();
        }
        occupiedPlaces++;
    }

    /**
     * Releases one occupied place in the group.
     *
     * @throws ValidationException if all places is free
     */
    public void releasePlace() throws ValidationException {
        if (occupiedPlaces <= 0) {
            throw new ValidationException();
        }
        occupiedPlaces--;
    }
}

/**
 * Represents a paid kindergarten group with a specified price.
 */
class PaidGroup extends Group {
    private final int price;

    /**
     * Creates a paid group with the specified age range, capacity, and price.
     *
     * @param name     the name of the group
     * @param minAge   the minimum accepted age in months
     * @param maxAge   the maximum accepted age in months
     * @param capacity the maximum number of children in the group
     * @param price    the cost of attending the group
     */
    public PaidGroup(String name, int minAge, int maxAge, int capacity, int price) {
        super(name, minAge, maxAge, capacity);
        this.price = price;
    }

    /**
     * Returns the price of attending the group.
     *
     * @return the group price
     */
    public int getPrice() {
        return price;
    }
}

/**
 * Represents a kindergarten group that does not require payment.
 */
class UnpaidGroup extends Group {

    /**
     * Creates an unpaid group with the specified age range and capacity.
     *
     * @param name     the name of the group
     * @param minAge   the minimum accepted age in months
     * @param maxAge   the maximum accepted age in months
     * @param capacity the maximum number of children in the group
     */
    public UnpaidGroup(String name, int minAge, int maxAge, int capacity) {
        super(name, minAge, maxAge, capacity);
    }
}

/**
 * A generic registry that stores objects.
 *
 * @param <K> a key of registry
 * @param <V> a value of registry
 */
class Registry<K, V> {
    private final Map<K, V> items;

    /**
     * Create a new registry object and initialize its storage.
     */
    public Registry() {
        items = new HashMap<>();
    }

    /**
     * Add a new object to the registry
     *
     * @param key   an object key
     * @param value value of the object to add
     * @throws ValidationException if an object with the given key already exists
     */
    public void add(K key, V value) throws ValidationException {
        if (items.containsKey(key)) {
            throw new ValidationException();
        }
        items.put(key, value);
    }

    /**
     * Finds an object by its key.
     *
     * @param key the key used to find the object
     * @return the object associated with the key, or null if no such key exists
     */
    public V findValue(K key) {
        return items.get(key);
    }

    /**
     * Retrieves an object by its key.
     *
     * @param key the key used to retrieve the object
     * @return the object associated with the key
     * @throws NotFoundException if no object with the given key exists
     */
    public V getValue(K key) throws NotFoundException {
        if (items.containsKey(key)) {
            return items.get(key);
        }
        throw new NotFoundException();
    }
}

/**
 * Represents a child registered in the kindergarten system.
 * Stores the child's canonical SNILS and date of birth.
 */
class Child {
    private static final int MONTHS_IN_YEAR = 12;
    private static final int BASE_OF_SNILS = 9;
    private static final int FIRST_MODULO = 101;
    private static final int SECOND_MODULO = 100;
    private static final int COMPARABLE_NUMBER = 1001998;
    private static final Pattern SNILS_FORMAT = Pattern.compile("([0-9]{11}|[0-9]{3}-[0-9]{3}-[0-9]{3}-[0-9]{2})");
    private final String snils;
    private final LocalDate birthDate;

    /**
     * Creates a child with the specified SNILS and date of birth.
     *
     * @param snils     the child's SNILS
     * @param birthDate the child's date of birth
     */
    public Child(String snils, LocalDate birthDate) throws ValidationException {
        this.snils = getCanonicalSnils(snils);
        this.birthDate = birthDate;
    }

    /**
     * Returns a canonical snils of the child
     *
     * @return a canonical snils
     */
    public String getSnils() {
        return snils;
    }

    /**
     * Validates the SNILS format and checksum, then converts it to its canonical form.
     *
     * @param raw the original SNILS string
     * @return the canonical SNILS containing exactly 11 digits without separators
     * @throws ValidationException if the SNILS format or checksum is invalid
     */
    public static String getCanonicalSnils(String raw) throws ValidationException {
        if (!SNILS_FORMAT.matcher(raw).matches()) {
            throw new ValidationException();
        }

        String canonical = raw.replace("-", "");
        if (Integer.parseInt(canonical.substring(0, BASE_OF_SNILS)) > COMPARABLE_NUMBER) {
            int sum = 0;
            for (int i = 0; i < BASE_OF_SNILS; i++) {
                sum += Character.getNumericValue(canonical.charAt(i)) * (BASE_OF_SNILS - i);
            }
            if ((sum % FIRST_MODULO) % SECOND_MODULO != Integer.parseInt(canonical.substring(BASE_OF_SNILS))) {
                throw new ValidationException();
            }
        }

        return canonical;
    }

    /**
     * Calculates the child's age in complete months on the specified date.
     *
     * @param on the date on which the child's age is calculated
     * @return the child's age in complete months
     */
    public int getAgeInMonths(LocalDate on) {
        int months = MONTHS_IN_YEAR * (on.getYear() - birthDate.getYear())
                + on.getMonthValue() - birthDate.getMonthValue();
        if (on.getDayOfMonth() < birthDate.getDayOfMonth()) {
            months--;
        }
        return months;
    }
}

/**
 * Represents an object of a kindergarten with a unique code and a list of groups.
 */
class Kindergarten {
    private final String code;
    private final List<Group> groups;

    /**
     * Creates a new kindergarten with a unique code.
     *
     * @param code the code of kindergarten
     */
    public Kindergarten(String code) {
        this.code = code;
        groups = new ArrayList<>();
    }

    /**
     * Returns a code of the kindergarten
     *
     * @return the kindergarten code
     */
    public String getCode() {
        return code;
    }

    /**
     * Adds the group to kindergarten's groups.
     *
     * @param group the group to add
     * @throws ValidationException if the group is null
     */
    public void addGroup(Group group) throws ValidationException {
        if (group == null) {
            throw new ValidationException();
        }

        for (Group existing : groups) {
            if (existing.getName().equals(group.getName())) {
                throw new ValidationException();
            }
        }

        groups.add(group);
    }

    /**
     * Checks whether the kindergarten has a group that accepts the specified age.
     *
     * @param months the child's age in months
     * @return true if at least one accepts the specified age, otherwise false
     */
    public boolean hasGroupForAge(int months) {
        for (Group group : groups) {
            if (group.acceptsAge(months)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Finds the first group that accepts the specified age and has a free place.
     *
     * @param months the child's age in months
     * @return the first suitable group, or null if no such group exists
     */
    public Group findGroupWithFreePlace(int months) {
        for (Group group : groups) {
            if (group.acceptsAge(months) && group.hasFreePlace()) {
                return group;
            }
        }

        return null;
    }
}

/**
 * Represents an offer of a place in a kindergarten group.
 */
class PlaceOffer {
    private final Kindergarten kindergarten;
    private final Group group;
    private final LocalDate expiresAt;

    /**
     * Creates a new place offer.
     *
     * @param kindergarten the kindergarten offering the place
     * @param group        the group in which the place is offered
     * @param expiresAt    the last valid date of the offer
     */
    public PlaceOffer(Kindergarten kindergarten, Group group, LocalDate expiresAt) {
        this.kindergarten = kindergarten;
        this.group = group;
        this.expiresAt = expiresAt;
    }

    /**
     * Returns the group of the offer
     *
     * @return a reference of the group
     */
    public Group getGroup() {
        return group;
    }

    /**
     * Returns the expires at
     *
     * @return the expires at
     */
    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    /**
     * Returns a description of the offered place.
     *
     * @return the kindergarten code and group name separated by a slash
     */
    public String getPlaceDescription() {
        return kindergarten.getCode() + "/" + group.getName();
    }
}

/**
 * Represents the categories of benefits that determine an application's priority.
 */
enum BenefitCategory {
    OUT_OF_TURN,
    FIRST_PRIORITY,
    PREFERENTIAL,
    NONE
}

/**
 * Represents the possible statuses of an application.
 */
enum ApplicationStatus {
    IN_QUEUE,
    OFFERED,
    ENROLLED,
    WITHDRAWN
}

/**
 * Represents a benefit assigned to an application.
 */
class Benefit {
    private final BenefitCategory category;
    private final LocalDate validUntil;

    /**
     * Creates a new benefit with a specified category and expiration date.
     *
     * @param category   the category of the benefit
     * @param validUntil the last date on which the benefit is active
     */
    public Benefit(BenefitCategory category, LocalDate validUntil) {
        this.category = category;
        this.validUntil = validUntil;
    }

    /**
     * Returns the benefit category of the benefit
     *
     * @return the benefit category
     */
    public BenefitCategory getCategory() {
        return category;
    }

    /**
     * Checks whether the benefit is active on the specified date.
     *
     * @param date the date on which the benefit's activity is checked
     * @return true if the specified date is not later than the expiration date, otherwise false
     */
    public boolean isActive(LocalDate date) {
        return !date.isAfter(validUntil);
    }
}

class Application {
    private final String number;
    private final LocalDate submittedAt;
    private final Child child;
    private final List<Kindergarten> preferred;
    private final List<Benefit> benefits;
    private ApplicationStatus status;
    private PlaceOffer offer;
    private BenefitCategory queuePriority;

    public Application(String number, LocalDate submittedAt, Child child, List<Kindergarten> preferred) {
        this.number = number;
        this.submittedAt = submittedAt;
        this.child = child;
        this.preferred = preferred;
        this.benefits = new ArrayList<>();
        this.status = ApplicationStatus.IN_QUEUE;
    }

    public String getNumber() {
        return number;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public Child getChild() {
        return child;
    }

    public List<Kindergarten> getPreferred() {
        return preferred;
    }

    public LocalDate getSubmittedAt() {
        return submittedAt;
    }

    /**
     * Returns the offer of the application
     *
     * @return the application offer
     */
    public PlaceOffer getOffer() {
        return offer;
    }

    public void addBenefit(Benefit benefit) {
        benefits.add(benefit);
    }

    public BenefitCategory getBestBenefit(LocalDate on) {
        BenefitCategory best = BenefitCategory.NONE;
        for (Benefit benefit : benefits) {
            if (benefit.isActive(on) && benefit.getCategory().ordinal() < best.ordinal()) {
                best = benefit.getCategory();
            }
        }
        return best;
    }

    public void allocatePlace(Kindergarten kindergarten, Group group, LocalDate expiresAt) throws ValidationException {
        group.reservePlace();
        offer = new PlaceOffer(kindergarten, group, expiresAt);
        status = ApplicationStatus.OFFERED;
    }

    public void expireOffer() throws ValidationException {
        offer.getGroup().releasePlace();
        offer = null;
        status = ApplicationStatus.IN_QUEUE;
    }

    public void enroll() throws StatusTransitionException {
        if (status != ApplicationStatus.OFFERED) {
            throw new StatusTransitionException();
        }

        status = ApplicationStatus.ENROLLED;
    }

    public void withdraw() throws ValidationException, StatusTransitionException {
        if (status == ApplicationStatus.ENROLLED || status == ApplicationStatus.WITHDRAWN) {
            throw new StatusTransitionException();
        }

        if (status == ApplicationStatus.OFFERED) {
            offer.getGroup().releasePlace();
        }

        status = ApplicationStatus.WITHDRAWN;
    }
}

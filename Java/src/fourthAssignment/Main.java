// s.dresviannikov@innopolis.unirestiry

package fourthAssignment;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Processes commands for the kindergarten electronic queue system.
 */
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
    private static final int MAX_ALLOWED_AGE = 96;
    private static final int SEPTEMBER_MONTH = 9;
    private static final int OFFER_VALIDITY_DAYS = 30;
    private static final int TOP_CACHE_SIZE = 10;
    private static final int MIN_GROUP_CAPACITY = 1;
    private static final Pattern KINDERGARTEN_CODE_PATTERN = Pattern.compile("[a-zA-Z0-9]{1,10}");
    private LocalDate currentDate;
    private Registry<String, Kindergarten> kindergartens;
    private Registry<String, Child> children;
    private LinkedHashSet<Application> queue;
    private Registry<String, Application> applicationRegistry;
    private Set<String> activeChildren;
    private PriorityQueue<OfferExpiry> offerExpiries;
    private boolean topCacheDirty;
    private List<Application> topCache;
    private boolean queueDirty;
    private int successfulSubmissionCount;

    /**
     * Creates an empty system and initializes its registries and queues.
     */
    public Main() {
        queue = new LinkedHashSet<>();

        kindergartens = new Registry<>();
        children = new Registry<>();
        applicationRegistry = new Registry<>();

        activeChildren = new HashSet<>();
        queueDirty = true;

        offerExpiries = new PriorityQueue<>(Comparator.comparing(OfferExpiry::getExpiresAt));

        topCacheDirty = true;
        topCache = new ArrayList<>();

        successfulSubmissionCount = 0;
    }

    /**
     * Reads commands from input.txt, executes them, and writes results to output.txt.
     *
     * @param args command-line arguments (not used)
     */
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

    /**
     * Executes one input command.
     *
     * @param line the command line
     * @return the command result or an error message
     */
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

    /**
     * Changes the current date and expires offers whose validity has ended.
     *
     * @param parts tokens of the TODAY command
     * @return the list of expired application numbers
     * @throws ValidationException if the new date is earlier than the current date
     */
    public String todayExecute(String[] parts) throws ValidationException {
        LocalDate newDate = LocalDate.parse(parts[1]);

        if (currentDate != null && newDate.isBefore(currentDate)) {
            throw new ValidationException();
        }

        currentDate = newDate;
        queueDirty = true;
        topCacheDirty = true;

        List<Application> expiredApplications = new ArrayList<>();
        while (!offerExpiries.isEmpty() && offerExpiries.peek().getExpiresAt().isBefore(newDate)) {

            OfferExpiry expiry = offerExpiries.poll();
            Application application = expiry.getApplication();

            if (application.getStatus() == ApplicationStatus.OFFERED && application.getOffer() == expiry.getOffer()) {

                application.expireOffer();
                queue.add(application);
                expiredApplications.add(application);
            }
        }

        expiredApplications.
                sort(Comparator.comparingInt(app -> Integer.
                        parseInt(app.getNumber().substring(app.getNumber().indexOf('-') + 1))));

        StringBuilder result = new StringBuilder("EXPIRED ");
        result.append(expiredApplications.size());

        for (Application application : expiredApplications) {
            result.append(" ").append(application.getNumber());
        }

        return result.toString();
    }

    /**
     * Registers a kindergarten.
     *
     * @param parts tokens of the KINDERGARTEN command
     * @return the command result
     * @throws ValidationException if the code is invalid or already registered
     */
    public String kindergartenExecute(String[] parts) throws ValidationException {
        String code = parts[1];
        if (!KINDERGARTEN_CODE_PATTERN.matcher(code).matches() || kindergartens.findValue(code) != null) {
            throw new ValidationException();
        }
        kindergartens.add(code, new Kindergarten(code));
        return "KINDERGARTEN_ADDED";
    }

    /**
     * Adds a paid or unpaid group to an existing kindergarten.
     *
     * @param parts tokens of the GROUP command
     * @return the command result
     * @throws ValidationException if group parameters are invalid or its name is duplicated
     * @throws NotFoundException   if the kindergarten does not exist
     */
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

    /**
     * Registers a child after validating the birth date and SNILS.
     *
     * @param parts tokens of the CHILD command
     * @return the command result containing the canonical SNILS
     * @throws ValidationException if the birth date or SNILS is invalid
     */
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

    /**
     * Submits an application with the child's preferred kindergartens.
     *
     * @param parts tokens of the SUBMIT command
     * @return the generated application number
     * @throws ValidationException if the child, preferences, or active-application rules are invalid
     * @throws NotFoundException   if the child or any preferred kindergarten does not exist
     */
    public String submitExecute(String[] parts) throws ValidationException, NotFoundException {
        String snils = Child.getCanonicalSnils(parts[SUBMIT_SNILS_INDEX]);
        Child child = children.getValue(snils);
        int ageInMonths = child.getAgeInMonths(currentDate);
        String[] kindergartenCodes = parts[SUBMIT_KIND_INDEX].split(",");
        List<Kindergarten> preferred = new ArrayList<>();
        for (String code : kindergartenCodes) {
            preferred.add(kindergartens.getValue(code));
        }

        if (ageInMonths < 2 || ageInMonths > MAX_ALLOWED_AGE) {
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
        queue.add(application);
        topCacheDirty = true;
        queueDirty = true;
        activeChildren.add(snils);
        successfulSubmissionCount++;
        return "SUBMITTED " + number;
    }

    /**
     * Directly offers a place to an application at one of its preferred kindergartens.
     *
     * @param parts tokens of the DIRECT command
     * @return the offered place description
     * @throws NotFoundException         if the application or kindergarten does not exist
     * @throws StatusTransitionException if the application is not waiting in the queue
     * @throws ValidationException       if the kindergarten is not preferred or has no age-compatible group
     * @throws NoFreePlaceException      if all age-compatible groups are full
     */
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

        LocalDate septemberFirst = LocalDate.of(currentDate.getYear(), SEPTEMBER_MONTH, 1);
        int ageInMonths = application.getChild().getAgeInMonths(septemberFirst);

        if (!kindergarten.hasGroupForAge(ageInMonths)) {
            throw new ValidationException();
        }

        Group group = kindergarten.findGroupWithFreePlace(ageInMonths);
        if (group == null) {
            throw new NoFreePlaceException();
        }

        LocalDate expiresAt = currentDate.plusDays(OFFER_VALIDITY_DAYS);
        application.allocatePlace(kindergarten, group, expiresAt);
        offerExpiries.add(new OfferExpiry(application, application.getOffer()));
        queue.remove(application);
        topCacheDirty = true;
        return "OFFERED " + application.getOffer().getPlaceDescription();
    }

    /**
     * Allocates available places to queued applications in priority order.
     *
     * @return the applications that received offers and their place descriptions
     * @throws ValidationException if reserving a place violates a group constraint
     */
    public String allocateExecute() throws ValidationException {
        List<Application> allocatedApplications = new ArrayList<>();
        sortQueueIfNeeded();

        List<Application> remainingApplications = new ArrayList<>();
        for (Application application : queue) {
            boolean allocated = false;
            LocalDate septemberFirst = LocalDate.of(currentDate.getYear(), SEPTEMBER_MONTH, 1);
            int ageInMonths = application.getChild().getAgeInMonths(septemberFirst);
            for (Kindergarten kindergarten : application.getPreferred()) {
                Group group = kindergarten.findGroupWithFreePlace(ageInMonths);

                if (group != null) {
                    LocalDate expiresAt = currentDate.plusDays(OFFER_VALIDITY_DAYS);

                    application.allocatePlace(kindergarten, group, expiresAt);
                    offerExpiries.add(new OfferExpiry(application, application.getOffer()));
                    allocatedApplications.add(application);

                    allocated = true;
                    break;
                }
            }

            if (!allocated) {
                remainingApplications.add(application);
            }
        }

        queue.clear();
        queue.addAll(remainingApplications);
        topCacheDirty = true;

        StringBuilder result = new StringBuilder("ALLOCATED ");
        result.append(allocatedApplications.size());
        for (Application application : allocatedApplications) {
            result.append(" ").append(application.getNumber()).append("->").
                    append(application.getOffer().getPlaceDescription());
        }

        return result.toString();
    }

    /**
     * Adds a benefit to an active application.
     *
     * @param parts tokens of the BENEFIT command
     * @return the command result
     * @throws NotFoundException   if the application does not exist
     * @throws ValidationException if the application status, category, or validity date is invalid
     */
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
            topCacheDirty = true;
        }

        return "BENEFIT_ADDED";
    }

    /**
     * Confirms enrollment for an application with an active offer.
     *
     * @param parts tokens of the ENROLL command
     * @return the command result
     * @throws NotFoundException         if the application does not exist
     * @throws StatusTransitionException if the application is not in the OFFERED state
     */
    public String enrollExecute(String[] parts) throws NotFoundException, StatusTransitionException {
        String number = parts[ENROLL_NUMBER_INDEX];
        Application application = applicationRegistry.getValue(number);
        application.enroll();
        activeChildren.remove(application.getChild().getSnils());
        return "ENROLLED";
    }

    /**
     * Withdraws an active application and releases its reserved place if necessary.
     *
     * @param parts tokens of the WITHDRAW command
     * @return the command result
     * @throws NotFoundException         if the application does not exist
     * @throws StatusTransitionException if the application is already final
     * @throws ValidationException       if releasing a reserved place fails
     */
    public String withdrawExecute(String[] parts)
            throws NotFoundException, StatusTransitionException, ValidationException {
        String number = parts[WITHDRAW_NUMBER_INDEX];
        Application application = applicationRegistry.getValue(number);
        application.withdraw();
        activeChildren.remove(application.getChild().getSnils());
        queue.remove(application);
        topCacheDirty = true;
        return "WITHDRAWN";
    }

    /**
     * Returns the queue size and up to the requested number of highest priority applications.
     *
     * @param parts tokens of the TOP command
     * @return the queue size and requested application numbers
     */
    public String topExecute(String[] parts) {
        int k = Integer.parseInt(parts[TOP_COUNT_INDEX]);

        if (topCacheDirty) {
            updateTopCache();
        }

        StringBuilder result = new StringBuilder("QUEUE ");
        result.append(queue.size());
        int limit = Math.min(k, topCache.size());
        for (int i = 0; i < limit; i++) {
            result.append(" ").append(topCache.get(i).getNumber());
        }

        return result.toString();
    }

    /**
     * Returns the status, current benefit priority, placement, and offer expiry of an application.
     *
     * @param parts tokens of the INFO command
     * @return the application information
     * @throws NotFoundException if the application does not exist
     */
    public String infoExecute(String[] parts) throws NotFoundException {
        String number = parts[INFO_NUMBER_INDEX];

        Application application = applicationRegistry.getValue(number);
        ApplicationStatus status = application.getStatus();
        BenefitCategory benefit = application.getBestBenefit(currentDate);
        String placement = "-";
        String expires = "-";

        if (status == ApplicationStatus.OFFERED || status == ApplicationStatus.ENROLLED) {
            placement = application.getOffer().getPlaceDescription();
        }

        if (status == ApplicationStatus.OFFERED) {
            expires = application.getOffer().getExpiresAt().toString();
        }

        return "INFO " + status + " " + benefit + " " + placement + " " + expires;
    }

    /**
     * Sorts the queue when its ordering may have changed.
     */
    private void sortQueueIfNeeded() {
        if (queueDirty) {
            List<Application> sortedQueue = new ArrayList<>(queue);
            sortedQueue.sort(getQueueComparator());
            queue.clear();
            queue.addAll(sortedQueue);
            queueDirty = false;
        }
    }

    /**
     * Returns the comparator that determines the priority of the application queue
     * and the order in which connections are established
     *
     * @return the comparator which determines sorting settings
     */
    private Comparator<Application> getQueueComparator() {
        return Comparator.comparing((Application app) -> app.getBestBenefit(currentDate)).
                thenComparing(Application::getSubmittedAt).
                thenComparingInt(app -> Integer.parseInt(app.getNumber().substring(app.getNumber().indexOf('-') + 1)));
    }

    /**
     * Rebuilds the cache containing the ten highest-priority queued applications.
     */
    private void updateTopCache() {
        Comparator<Application> comparator = getQueueComparator();

        PriorityQueue<Application> best = new PriorityQueue<>(TOP_CACHE_SIZE, comparator.reversed());

        for (Application application : queue) {
            if (best.size() < TOP_CACHE_SIZE) {
                best.add(application);
            } else if (comparator.compare(application, best.peek()) < 0) {
                best.poll();
                best.add(application);
            }
        }

        topCache = new ArrayList<>(best);
        topCache.sort(comparator);

        topCacheDirty = false;
    }
}

/**
 * Represents the base exception for all assignment-specific errors.
 */
class Exception extends java.lang.Exception {
    private final String message;

    /**
     * Creates an assignment-specific exception.
     *
     * @param message error description
     */
    public Exception(String message) {
        this.message = message;
    }

    /**
     * @return the error description
     */
    @Override
    public String getMessage() {
        return message;
    }
}

/**
 * Represents an error when a referenced object cannot be found.
 */
class NotFoundException extends Exception {
    /**
     * Creates an exception for a missing referenced object.
     */
    public NotFoundException() {
        super("Referenced child, kindergarten, or application not found");
    }
}

/**
 * Represents an error when the application has the wrong status.
 */
class StatusTransitionException extends Exception {
    /**
     * Creates an exception for an invalid application status transition.
     */
    public StatusTransitionException() {
        super("Command is not allowed in the current application status");
    }
}

/**
 * Represents an error when a command breaks another rule.
 */
class ValidationException extends Exception {
    /**
     * Creates an exception for a command that violates a validation rule.
     */
    public ValidationException() {
        super("Command violates a validation rule");
    }
}

/**
 * Represents an error when all suitable groups are full.
 */
class NoFreePlaceException extends Exception {
    /**
     * Creates an exception when all suitable groups are full.
     */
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
        V value = items.get(key);
        if (value == null) {
            throw new NotFoundException();
        }
        return value;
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
 * Possible lifecycle states of an application.
 */
enum ApplicationStatus {
    IN_QUEUE,
    OFFERED,
    ENROLLED,
    WITHDRAWN
}

/**
 * Represents a benefit category and the last date on which that benefit is valid.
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
     * Returns the benefit category
     *
     * @return the benefit category
     */
    public BenefitCategory getCategory() {
        return category;
    }

    /**
     * Returns the last active benefit date
     *
     * @return the last active benefit date
     */
    public LocalDate getValidUntil() {
        return validUntil;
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

/**
 * Represents an application submitted for a child and manages its status, benefits, and offer.
 */
class Application {
    private final String number;
    private final LocalDate submittedAt;
    private final Child child;
    private final List<Kindergarten> preferred;
    private final List<Benefit> benefits;
    private ApplicationStatus status;
    private PlaceOffer offer;
    private BenefitCategory queuePriority;
    private LocalDate priorityCalculatedFor;
    private final EnumMap<BenefitCategory, LocalDate> latestBenefitDates = new EnumMap<>(BenefitCategory.class);

    /**
     * Creates an application with the IN_QUEUE state.
     *
     * @param number      generated application number
     * @param submittedAt date on which the application was submitted
     * @param child       child for whom the application was submitted
     * @param preferred   preferred kindergartens in submission order
     */
    public Application(String number, LocalDate submittedAt, Child child, List<Kindergarten> preferred) {
        this.number = number;
        this.submittedAt = submittedAt;
        this.child = child;
        this.preferred = preferred;
        this.benefits = new ArrayList<>();
        this.status = ApplicationStatus.IN_QUEUE;

        this.queuePriority = BenefitCategory.NONE;
        this.priorityCalculatedFor = null;
    }

    /**
     * Returns the number of the application
     *
     * @return the application number
     */
    public String getNumber() {
        return number;
    }

    /**
     * Returns The current application status
     *
     * @return the current application status
     */
    public ApplicationStatus getStatus() {
        return status;
    }

    /**
     * Returns a child of the application
     *
     * @return the child
     */
    public Child getChild() {
        return child;
    }

    /**
     * Returns preferred kindergarten in original order
     *
     * @return preferred kindergartens list
     */
    public List<Kindergarten> getPreferred() {
        return preferred;
    }

    /**
     * Returns the submission date
     *
     * @return the submission date
     */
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

    /**
     * Adds a benefit and invalidates the cached priority.
     *
     * @param benefit benefit to add
     */
    public void addBenefit(Benefit benefit) {
        benefits.add(benefit);
        latestBenefitDates.
                merge(benefit.getCategory(), benefit.getValidUntil(),
                        (oldDate, newDate) -> oldDate.isAfter(newDate) ? oldDate : newDate);
        priorityCalculatedFor = null;
    }

    /**
     * Finds the highest priority benefits valid on the specified date using a date-based cache.
     *
     * @param on date on which benefit activity is evaluated
     * @return the highest active benefit category, or NONE
     */
    public BenefitCategory getBestBenefit(LocalDate on) {
        if (on.equals(priorityCalculatedFor)) {
            return queuePriority;
        }

        queuePriority = BenefitCategory.NONE;
        for (BenefitCategory category : BenefitCategory.values()) {
            if (category == BenefitCategory.NONE) {
                break;
            }

            LocalDate validUntil = latestBenefitDates.get(category);
            if (validUntil != null && !validUntil.isBefore(on)) {
                queuePriority = category;
                break;
            }
        }

        priorityCalculatedFor = on;
        return queuePriority;
    }

    /**
     * Reserves a group place and creates an offer.
     *
     * @param kindergarten a kindergarten that provides a place
     * @param group        the group in which a seat is reserved
     * @param expiresAt    last valid date of the offer
     * @throws ValidationException if the group has no free place
     */
    public void allocatePlace(Kindergarten kindergarten, Group group, LocalDate expiresAt) throws ValidationException {
        group.reservePlace();
        offer = new PlaceOffer(kindergarten, group, expiresAt);
        status = ApplicationStatus.OFFERED;
    }

    /**
     * Expires the current offer, releases its place.
     *
     * @throws ValidationException if releasing the reserved place fails
     */
    public void expireOffer() throws ValidationException {
        offer.getGroup().releasePlace();
        offer = null;
        status = ApplicationStatus.IN_QUEUE;
    }

    /**
     * Changes the application status to ENROLLED.
     *
     * @throws StatusTransitionException if the application is not OFFERED
     */
    public void enroll() throws StatusTransitionException {
        if (status != ApplicationStatus.OFFERED) {
            throw new StatusTransitionException();
        }

        status = ApplicationStatus.ENROLLED;
    }

    /**
     * Withdraws the application and releases its place if it currently has an offer.
     *
     * @throws ValidationException       if releasing the reserved place fails
     * @throws StatusTransitionException if the application is already ENROLLED or WITHDRAWN
     */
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

/**
 * Stores an offer together with its application for scheduled expiration processing.
 */
class OfferExpiry {
    private final Application application;
    private final PlaceOffer offer;

    /**
     * Creates an expiration record for an offer.
     *
     * @param application application
     * @param offer       offer whose expiry is tracked
     */
    public OfferExpiry(Application application, PlaceOffer offer) {
        this.application = application;
        this.offer = offer;
    }

    /**
     * Returns the application of the offer
     *
     * @return the application
     */
    public Application getApplication() {
        return application;
    }

    /**
     * Returns the tracked offer
     *
     * @return the tracked offer
     */
    public PlaceOffer getOffer() {
        return offer;
    }

    /**
     * Returns the last valid date of the traced offer
     *
     * @return the last valid date
     */
    public LocalDate getExpiresAt() {
        return offer.getExpiresAt();
    }
}

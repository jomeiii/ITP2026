// s.dresviannikov@innopolis.university

package assignment;

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.EnumMap;
import java.util.Locale;

/**
 * Provides the entry point of the festival management program.
 */
public class Main {

    /**
     * Starts the festival management program.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CommandProcessor processor = new CommandProcessor();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();

            if (!line.isBlank() && !processor.process(line)) {
                break;
            }
        }

        scanner.close();
    }
}

/**
 * Provides a method for generating object reports.
 */
interface Reportable {

    /**
     * Returns a report describing the object.
     *
     * @return a report describing the object
     */
    public String getReport();
}

/**
 * Represents different ticket categories and their prices.
 */
enum TicketType {
    STANDARD(30),
    VIP(60),
    BACKSTAGE(100);

    private final int price;

    /**
     * Creates a ticket type with the specified price.
     *
     * @param price ticket price
     */
    private TicketType(int price) {
        this.price = price;
    }

    /**
     * Returns the ticket price.
     *
     * @return the ticket price
     */
    public int getPrice() {
        return price;
    }
}

/**
 * Represents an abstract festival performer.
 */
abstract class Performer implements Reportable {
    private final int id;
    private String name;
    private int duration;
    private int fee;

    /**
     * Creates a new performer.
     *
     * @param id       performer identifier
     * @param name     performer name
     * @param duration performance duration
     * @param fee      performer fee
     */
    public Performer(int id, String name, int duration, int fee) {
        this.id = id;
        this.name = name;
        this.duration = duration;
        this.fee = fee;
    }

    /**
     * Returns the performer's identifier.
     *
     * @return the performer's identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the performer's name.
     *
     * @return the performer's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the performance duration.
     *
     * @return the performance duration in hours
     */
    public int getDuration() {
        return duration;
    }

    /**
     * Returns the performer's fee.
     *
     * @return the performer's fee
     */
    public int getFee() {
        return fee;
    }

    /**
     * Returns the type of the performer.
     *
     * @return the performer type
     */
    public abstract String getType();

    /**
     * Returns a description of the performer's performance.
     *
     * @return performance description
     */
    public abstract String perform();

    /**
     * Returns the common part of the performer's report.
     *
     * @return common performer report information
     */
    protected String commonReportPart() {
        return "duration=" + duration + " | fee=" + fee;
    }
}

/**
 * Represents a singer festival performer.
 */
class Singer extends Performer {
    private final String voiceType;

    /**
     * Creates a new singer
     *
     * @param id        performer identifier
     * @param name      performer name
     * @param voiceType performer voice type
     * @param duration  performance duration
     * @param fee       performer fee
     */
    public Singer(int id, String name, String voiceType, int duration, int fee) {
        super(id, name, duration, fee);
        this.voiceType = voiceType;
    }

    /**
     * Returns the type of this performer.
     *
     * @return "SINGER"
     */
    @Override
    public String getType() {
        return "SINGER";
    }

    /**
     * Returns a description of the performer's performance.
     *
     * @return performance description
     */
    @Override
    public String perform() {
        return "SINGER: " + getName() + " is performing with " + voiceType + " voice.";
    }

    /**
     * Returns a formatted information about the performer
     *
     * @return a formatted performer report
     */
    @Override
    public String getReport() {
        return "#" + getId() + " SINGER " + getName() + " | voice=" + voiceType + " | " + commonReportPart();
    }
}

/**
 * Represents a band festival performer.
 */
class Band extends Performer {
    private final int members;

    /**
     * Creates a new band.
     *
     * @param id       performer identifier
     * @param name     performer name
     * @param members  count of the band member
     * @param duration performance duration
     * @param fee      performer fee
     */
    public Band(int id, String name, int members, int duration, int fee) {
        super(id, name, duration, fee);
        this.members = members;
    }

    /**
     * Returns the type of this performer.
     *
     * @return "BAND"
     */
    @Override
    public String getType() {
        return "BAND";
    }

    /**
     * Returns a description of the performer's performance.
     *
     * @return performance description
     */
    @Override
    public String perform() {
        return "BAND: " + getName() + " are performing with " + members + " member(s).";
    }

    /**
     * Returns a formatted information about the performer.
     *
     * @return a formatted performer report
     */
    @Override
    public String getReport() {
        return "#" + getId() + " BAND " + getName() + " | members=" + members + " | " + commonReportPart();
    }
}

/**
 * Represents a dj festival performer.
 */
class DJ extends Performer {
    private final String genre;

    /**
     * Creates a new DJ.
     *
     * @param id       performer identifier
     * @param name     performer name
     * @param genre    performer genre
     * @param duration performance duration
     * @param fee      performer fee
     */
    public DJ(int id, String name, String genre, int duration, int fee) {
        super(id, name, duration, fee);
        this.genre = genre;
    }

    /**
     * Returns the type of this performer.
     *
     * @return "DJ"
     */
    @Override
    public String getType() {
        return "DJ";
    }

    /**
     * Returns a description of the performer's performance.
     *
     * @return performance description
     */
    @Override
    public String perform() {
        return "DJ: " + getName() + " is performing " + genre + " music.";
    }

    /**
     * Returns a formatted dj report.
     *
     * @return a formatted performer report
     */
    @Override
    public String getReport() {
        return "#" + getId() + " DJ " + getName() + " | genre=" + genre + " | " + commonReportPart();
    }
}

/**
 * Represents a festival stage.
 */
class Stage {
    private final int id;
    private String name;
    private int maxShows;
    private List<Performance> performances;

    /**
     * Creates a new stage
     *
     * @param id       stage id
     * @param name     stage name
     * @param maxShows maximum number of performances
     */
    public Stage(int id, String name, int maxShows) {
        this.id = id;
        this.name = name;
        this.maxShows = maxShows;
        this.performances = new ArrayList<>();
    }

    /**
     * Returns the id of the stage.
     *
     * @return the id of the stage
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of the stage
     *
     * @return the name of the stage
     */
    public String getName() {
        return name;
    }

    /**
     * Returns whether the count of performances of stage is full.
     *
     * @return true if stage is full, otherwise false
     */
    public boolean isFull() {
        return performances.size() >= maxShows;
    }

    /**
     * Returns whether a new performance intersects with stage performance
     *
     * @param start a start of new performance
     * @param end   an end of new performance
     * @return true if an overlap exists, otherwise false
     */
    public boolean overlaps(int start, int end) {
        for (Performance performance : performances) {
            if (start < performance.getEndHour() && end > performance.getStartHour()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Adds a performance to the list of performances.
     *
     * @param p the performance to add
     */
    public void addPerformance(Performance p) {
        performances.add(p);
    }
}

/**
 * Represents a festival performance.
 */
class Performance implements Reportable {
    private Performer performer;
    private Stage stage;
    private int startHour;

    /**
     * Creates a new performance.
     *
     * @param performer performance's performer
     * @param stage     performance's stage
     * @param startHour start hour of performance
     */
    public Performance(Performer performer, Stage stage, int startHour) {
        this.performer = performer;
        this.stage = stage;
        this.startHour = startHour;
    }

    /**
     * Returns the start hour.
     *
     * @return the start hour
     */
    public int getStartHour() {
        return startHour;
    }

    /**
     * Returns the end hour.
     *
     * @return the end hour
     */
    public int getEndHour() {
        return startHour + performer.getDuration();
    }

    /**
     * Returns the performer associated with this performance.
     *
     * @return the performer of this performance
     */
    public Performer getPerformer() {
        return performer;
    }

    /**
     * Returns the performance stage
     *
     * @return the performance stage
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Returns a formatted information about the performance.
     *
     * @return a formatted performance report
     */
    @Override
    public String getReport() {
        return getStartHour() + ":00-" + getEndHour() + ":00 | " + stage.getName() + " | "
                + performer.getName() + " (" + performer.getType() + ")";
    }
}

/**
 * Represents a festival ticket.
 */
class Ticket implements Reportable {
    private final int id;
    private String purchaserName;
    private TicketType type;

    /**
     * Creates a new ticket.
     *
     * @param id        ticket id
     * @param purchaser ticket purchaser name
     * @param type      ticket type
     */
    public Ticket(int id, String purchaser, TicketType type) {
        this.id = id;
        purchaserName = purchaser;
        this.type = type;
    }

    /**
     * Returns formatted information about the ticket.
     *
     * @return formatted ticket report
     */
    @Override
    public String getReport() {
        return "#" + id + " " + purchaserName + " | " + type + " | " + type.getPrice();
    }

    /**
     * Returns a confirmation message for the ticket sale.
     *
     * @return a ticket sale confirmation message
     */
    public String getSaleConfirmation() {
        return "Ticket #" + id + " sold: " + type + " - " + type.getPrice();
    }
}

/**
 * Represents and manages the main festival class.
 */
class Festival {
    private static final int INITIAL_BUDGET = 2000;
    private static final int MAIN_STAGE_ID = 1;
    private static final int ALPHA_STAGE_ID = 2;
    private static final int BETA_STAGE_ID = 3;
    private static final int MAIN_STAGE_MAX_SHOWS = 4;
    private static final int ALPHA_STAGE_MAX_SHOWS = 3;
    private static final int BETA_STAGE_MAX_SHOWS = 2;
    private static final int START_OF_FESTIVAL = 10;
    private static final int THE_LAST_START_OF_FESTIVAL = 22;
    private static final int END_OF_FESTIVAL = 23;
    private static final int MAX_TICKET_COUNT = 200;
    private List<Performer> performers;
    private List<Stage> stages;
    private List<Performance> performances;
    private List<Ticket> tickets;
    private EnumMap<TicketType, Integer> ticketCounts;
    private int budget;
    private int ticketRevenue;
    private int performerExpenses;
    private int performerIdCounter;
    private int ticketIdCounter;

    /**
     * Creates a new festival and initializes its fields.
     */
    public Festival() {
        // Initialize arrays and map
        performers = new ArrayList<>();
        stages = new ArrayList<>();
        performances = new ArrayList<>();
        tickets = new ArrayList<>();
        ticketCounts = new EnumMap<>(TicketType.class);
        for (TicketType type : TicketType.values()) {
            ticketCounts.put(type, 0);
        }
        // Initialize variable for initial value
        budget = INITIAL_BUDGET;
        ticketRevenue = 0;
        performerExpenses = 0;
        performerIdCounter = 0;
        ticketIdCounter = 0;
        // Create initial stages
        stages.add(new Stage(MAIN_STAGE_ID, "Main Stage", MAIN_STAGE_MAX_SHOWS));
        stages.add(new Stage(ALPHA_STAGE_ID, "Alpha Stage", ALPHA_STAGE_MAX_SHOWS));
        stages.add(new Stage(BETA_STAGE_ID, "Beta Stage", BETA_STAGE_MAX_SHOWS));
    }

    /**
     * Add a new singer to performers array.
     *
     * @param name     singer name
     * @param genre    singer voice type
     * @param duration singer duration
     * @param fee      singer fee
     * @return a message confirming the singer registration
     */
    public String addSinger(String name, String genre, int duration, int fee) {
        performers.add(new Singer(++performerIdCounter, name, genre, duration, fee));

        return "Performer #" + performerIdCounter + " registered: " + name;
    }

    /**
     * Add a new band to performers array.
     *
     * @param name     band name
     * @param members  count of the band member
     * @param duration band duration
     * @param fee      band fee
     * @return a message confirming the band registration
     */
    public String addBand(String name, int members, int duration, int fee) {
        performers.add(new Band(++performerIdCounter, name, members, duration, fee));

        return "Performer #" + performerIdCounter + " registered: " + name;
    }

    /**
     * Add a new dj to performers array.
     *
     * @param name     dj name
     * @param genre    dj genre
     * @param duration dj duration
     * @param fee      dj fee
     * @return a message confirming the dj registration
     */
    public String addDJ(String name, String genre, int duration, int fee) {
        performers.add(new DJ(++performerIdCounter, name, genre, duration, fee));

        return "Performer #" + performerIdCounter + " registered: " + name;
    }

    /**
     * Returns a result of schedule to the performer and modify the budget, schedules, or performer status.
     *
     * @param performerId the performer id
     * @param stageId     the stage id
     * @param startHour   the starting hour of the performance
     * @return an error message if scheduling fails, otherwise information of successful scheduled
     */
    public String schedule(int performerId, int stageId, int startHour) {
        Performer performer = null;
        Stage stage = null;
        for (Performer p : performers) {
            if (p.getId() == performerId) {
                performer = p;
                break;
            }
        }
        for (Stage s : stages) {
            if (s.getId() == stageId) {
                stage = s;
                break;
            }
        }

        // first conditional
        if (performer == null || stage == null) {
            return "Error: Impossible scheduling";
        } else {
            for (Performance p : performances) {
                // second conditional
                if (p.getPerformer().getId() == performerId) {
                    return "Error: Performer already scheduled";
                }
            }

            // third condition
            int endHour = startHour + performer.getDuration();
            if (startHour < START_OF_FESTIVAL || startHour > THE_LAST_START_OF_FESTIVAL || endHour > END_OF_FESTIVAL) {
                return "Error: Timing problem";
            }
            // fourth condition
            if (stage.isFull()) {
                return "Error: Stage has reached its maximum number of performances";
            }
            // fifth conditional
            if (stage.overlaps(startHour, endHour)) {
                return "Error: Overlapping";
            }
            // sixth conditional
            if (budget < performer.getFee()) {
                return "Error: Insufficient budget";
            }

            // all of conditionals passed
            Performance performance = new Performance(performer, stage, startHour);
            performances.add(performance);
            stage.addPerformance(performance);

            budget -= performer.getFee();
            performerExpenses += performer.getFee();
            return performer.getName() + " scheduled on " + stage.getName() + " at " + startHour + ":00";
        }
    }

    /**
     * Sell a ticket to a purchaser.
     *
     * @param purchaserName the name who is bought
     * @param type          the type of ticket
     * @return a sale confirmation or an error message
     */
    public String sell(String purchaserName, TicketType type) {
        if (ticketIdCounter >= MAX_TICKET_COUNT) {
            return "Error: Maximum ticket capacity reached";
        }
        ticketIdCounter++;
        Ticket ticket = new Ticket(ticketIdCounter, purchaserName, type);
        tickets.add(ticket);
        ticketCounts.put(type, ticketCounts.get(type) + 1);
        budget += type.getPrice();
        ticketRevenue += type.getPrice();
        return ticket.getSaleConfirmation();
    }

    /**
     * Returns a report containing information about all registered performers.
     *
     * @return a report of all registered performers, or a message if no performers are registered
     */
    public String performersReport() {
        if (performers.isEmpty()) {
            return "PERFORMERS:\nNo performers registered.";
        }
        StringBuilder report = new StringBuilder("PERFORMERS:\n");
        for (Performer performer : performers) {
            report.append(performer.getReport()).append("\n");
        }
        return report.toString().stripTrailing();
    }

    /**
     * Returns a report of the current festival schedule with performers' performance description if needed.
     *
     * @param includeMessages whether report needs to include descriptions of performers' performances
     * @return a report of the program's performances
     */
    public String programReport(boolean includeMessages) {
        if (performances.isEmpty()) {
            return "FESTIVAL PROGRAM:\nNo performances scheduled.";
        }
        StringBuilder report = new StringBuilder("FESTIVAL PROGRAM:\n");
        for (int i = 0; i < performances.size(); i++) {
            for (int j = i + 1; j < performances.size(); j++) {
                if (performances.get(i).getStartHour() > performances.get(j).getStartHour()
                        || (performances.get(i).getStartHour() == performances.get(j).getStartHour()
                        && performances.get(i).getStage().getId() > performances.get(j).getStage().getId())
                        || (performances.get(i).getStartHour() == performances.get(j).getStartHour()
                        && performances.get(i).getStage().getId() == performances.get(j).getStage().getId()
                        && performances.get(i).getPerformer().getId() > performances.get(j).getPerformer().getId())) {
                    Performance temp = performances.get(i);
                    performances.set(i, performances.get(j));
                    performances.set(j, temp);
                }
            }
            report.append(performances.get(i).getReport()).append("\n");
            if (includeMessages) {
                report.append(performances.get(i).getPerformer().perform()).append("\n");
            }
        }
        return report.toString().stripTrailing();
    }

    /**
     * Returns a report of the tickets sold.
     *
     * @return a report of the tickets sold, or a message if no tickets have been sold
     */
    public String ticketsReport() {
        if (tickets.isEmpty()) {
            return "No tickets sold.";
        }
        StringBuilder report = new StringBuilder();
        for (Ticket t : tickets) {
            report.append(t.getReport()).append("\n");
        }
        return report.toString().stripTrailing();
    }

    /**
     * Returns a report of the festival budget.
     *
     * @return a report of the festival budget
     */
    public String budgetReport() {
        return "Budget: " + (INITIAL_BUDGET + getProfit())
                + "\nRevenue: " + ticketRevenue
                + "\nExpenses: " + performerExpenses
                + "\nProfit: " + getProfit();
    }

    /**
     * Returns the final festival report, including the program, festival statistics, and budget information.
     *
     * @return a report containing the final festival program, statistics, and budget
     */
    public String finalReport() {
        StringBuilder report = new StringBuilder();
        report.append(programReport(true)).append("\n");
        report.append("FESTIVAL STATISTICS:\n");
        report.append("Registered performers: ").append(performers.size()).append("\n");
        report.append("Scheduled performances: ").append(performances.size()).append("\n");
        report.append("Tickets sold: ").append(tickets.size()).append("\n");
        report.append("STANDARD tickets: ").append(ticketCounts.get(TicketType.STANDARD)).append("\n");
        report.append("VIP tickets: ").append(ticketCounts.get(TicketType.VIP)).append("\n");
        report.append("BACKSTAGE tickets: ").append(ticketCounts.get(TicketType.BACKSTAGE)).append("\n");
        report.append(budgetReport());

        return report.toString();
    }

    /**
     * Returns the festival profit.
     *
     * @return the profit calculated as revenue minus expenses
     */
    public int getProfit() {
        return ticketRevenue - performerExpenses;
    }
}

/**
 * Process festival commands
 */
class CommandProcessor {
    private static final int NAME_INDEX = 2;
    private static final int TYPE_INDEX = 3;
    private static final int DURATION_INDEX = 4;
    private static final int FEE_INDEX = 5;
    private static final int PERFORMER_ID_INDEX = 1;
    private static final int STAGE_ID_INDEX = 2;
    private static final int START_HOUR_INDEX = 3;
    private static final int PURCHASER_NAME_INDEX = 1;
    private static final int TICKET_TYPE_INDEX = 2;
    private Festival festival;

    /**
     * Creates a new command processor and initializes the festival.
     */
    public CommandProcessor() {
        festival = new Festival();
    }

    /**
     * Processes an input command and determines whether the program should continue.
     *
     * @param line the input command
     * @return true if the program should continue, false if the END command was entered
     */
    public boolean process(String line) {
        String[] context = line.trim().split("\\s+");
        String command = context[0].toUpperCase();

        switch (command) {
            case "ADD":
                String addResult = processAdd(context);
                if (!addResult.isEmpty()) {
                    System.out.println(addResult);
                }
                break;

            case "PERFORMERS":
                System.out.println(festival.performersReport());
                break;

            case "SCHEDULE":
                int performerId = Integer.parseInt(context[PERFORMER_ID_INDEX]);
                int stageId = Integer.parseInt(context[STAGE_ID_INDEX]);
                int startHour = Integer.parseInt(context[START_HOUR_INDEX]);

                System.out.println(festival.schedule(performerId, stageId, startHour));
                break;

            case "PROGRAM":
                System.out.println(festival.programReport(false));
                break;

            case "SELL":
                String purchaserName = context[PURCHASER_NAME_INDEX];
                TicketType type = TicketType.valueOf(context[TICKET_TYPE_INDEX].toUpperCase());
                System.out.println(festival.sell(purchaserName, type));
                break;

            case "TICKETS":
                System.out.println("TICKETS:");
                System.out.println(festival.ticketsReport());
                break;

            case "BUDGET":
                System.out.println(festival.budgetReport());
                break;

            case "END":
                System.out.println(festival.finalReport());
                return false;

            default:
                return printInvalid();
        }

        return true;
    }

    /**
     * Processes an ADD command and registers the specified performer.
     *
     * @param tokens the command split into tokens
     * @return a message describing the result of registration
     */
    private String processAdd(String[] tokens) {
        String performerType = tokens[1].toUpperCase(Locale.ROOT);

        switch (performerType) {
            case "SINGER":
                String singerName = tokens[NAME_INDEX];
                String voiceType = tokens[TYPE_INDEX];
                int singerDuration = Integer.parseInt(tokens[DURATION_INDEX]);
                int singerFee = Integer.parseInt(tokens[FEE_INDEX]);

                return festival.addSinger(singerName, voiceType, singerDuration, singerFee);

            case "BAND":
                String bandName = tokens[NAME_INDEX];
                int members = Integer.parseInt(tokens[TYPE_INDEX]);
                int bandDuration = Integer.parseInt(tokens[DURATION_INDEX]);
                int bandFee = Integer.parseInt(tokens[FEE_INDEX]);

                return festival.addBand(bandName, members, bandDuration, bandFee);

            case "DJ":
                String djName = tokens[NAME_INDEX];
                String genre = tokens[TYPE_INDEX];
                int djDuration = Integer.parseInt(tokens[DURATION_INDEX]);
                int djFee = Integer.parseInt(tokens[FEE_INDEX]);

                return festival.addDJ(djName, genre, djDuration, djFee);

            default:
                return "";
        }
    }

    /**
     * Prints a message when an invalid command is encountered.
     *
     * @return true to continue processing commands
     */
    private boolean printInvalid() {
        System.out.println("Error: Invalid command.");
        return true;
    }
}

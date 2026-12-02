
public class Main
{
    public static void main(String args[])
    {
        Membership members[] = new Membership[4];
        members[0] = new BasicMembership("Asha", 3);
        members[1] = new BasicMembership("Ravi");
        members[2] = new PremiumMembership("Meera", 6);
        members[3] = new PremiumMembership("Karan", 12);

        for(int i=0;i<4;i++)
        {
            System.out.println("Created:" + members[i].receipt());
        }
        try
        {
            BasicMembership b = new BasicMembership("Tina", 0);
        }
        catch(InvalidDurationException e)
        {
            System.out.println("Rejected: " + e.getMessage());
        }
        processFreeze(members[2], 20);
        processFreeze(members[2], 15);
        processFreeze(members[3], 30);
        processFreeze(members[0], 10);
        double total = 0;
        for(int i = 0; i < 4; i++)
        {
            total = total + members[i].totalFee();
        }
        System.out.println("Memberships created: " +Membership.getCreated());

        System.out.println("Total fees: Rs. " +String.format("%.2f", total));
    }
    static void processFreeze(Membership member, int days)
    {
        if(member instanceof Freezable)
        {
            Freezable f =(Freezable) member;
            try
            {
                f.freeze(days);
                System.out.println(member.getName() +": frozen " + f.getFrozenDays() + " day(s)");
            }
            catch(FreezeLimitException e)
            {
                System.out.println(member.getName() +": " + e.getMessage());
            }
        }
        else
        {
            System.out.println(member.getName() +": freezing not available for " + member.type());
        }
    }
}
class InvalidDurationException extends RuntimeException
{
    InvalidDurationException(int months)
    {
        super("Invalid duration: " + months +" (allowed 1 to 24)");
    }
}
class FreezeLimitException extends Exception
{
    FreezeLimitException(String message)
    {
        super(message);
    }
}

interface Freezable
{
    int MAX_FREEZE_DAYS = 30;

    void freeze(int days) throws FreezeLimitException;

    int getFrozenDays();
}
abstract class Membership
{
    private final String id;
    private final String name;
    private final int months;
    private static int count = 0;
    Membership(String name, int months)
    {
        if(months<1||months>24)
        {
            throw new InvalidDurationException(months);
        }
        count++;
        this.id = String.format("FC%03d", count);
        this.name = name;
        this.months = months;
    }
    Membership(String name)
    {
        this(name, 1);
    }
    public String getId()
    {
        return id;
    }
    public String getName()
    {
        return name;
    }
    public int getMonths()
    {
        return months;
    }
    public abstract String type();
    protected abstract double monthlyFee();
    public double totalFee()
    {
        return monthlyFee() * months;
    }

    public String receipt()
    {
        return id + " " + name + " " + type() +" " + months + " month(s) Rs. " +String.format("%.2f", totalFee());
    }
    public static int getCreated()
    {
        return count;
    }
}

class BasicMembership extends Membership
{
    BasicMembership(String name, int months)
    {
        super(name, months);
    }

    BasicMembership(String name)
    {
        super(name);
    }

    public String type()
    {
        return "BASIC";
    }

    protected double monthlyFee()
    {
        return 1000;
    }
}

class PremiumMembership extends Membership implements Freezable
{
    private int frozenDays = 0;

    PremiumMembership(String name, int months)
    {
        super(name, months);
    }

    PremiumMembership(String name)
    {
        super(name);
    }

    public String type()
    {
        return "PREMIUM";
    }

    protected double monthlyFee()
    {
        return 2500;
    }

    @Override
    public double totalFee()
    {
        double total = super.totalFee();

        if(getMonths() >= 6)
        {
            total = total-(total * 0.10);
        }

        return total;
    }

    public void freeze(int days) throws FreezeLimitException
    {
        if(frozenDays + days > MAX_FREEZE_DAYS)
        {
            throw new FreezeLimitException("Freeze limit exceeded: only " +(MAX_FREEZE_DAYS - frozenDays) +" day(s) left");
        }

        frozenDays = frozenDays + days;
    }

    public int getFrozenDays()
    {
        return frozenDays;
    }
}

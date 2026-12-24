import java.util.Random;

public abstract class ParentSelection
{
	public Random rand = null;
    public abstract Individual[] selectParents(Population pop, int n);
}
public interface Termination
{
    public boolean shouldTerminate();
	public Termination createNew(Population population, int maxStagnantGenerations, double minRelativeChange, int evaluationBudget);
    public String terminationCondition();
}
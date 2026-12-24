public class QuadraticPenaltyFitness implements Fitness
{
	public double calculateFitness(int violations)
	{
		return 1.0 / (violations * violations);
	}
}
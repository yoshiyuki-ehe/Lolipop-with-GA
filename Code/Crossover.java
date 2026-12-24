import java.util.Random;

public abstract class Crossover
{
	public double crossoverRate = 0;
	public Random rand = null;
	
	public Individual[] tryCrossover(Individual parentA, Individual parentB)
	{
		// crossover gagal
		if (rand.nextDouble() > crossoverRate) return new Individual[] {parentA, parentB};
		// crossover berhasil
		return crossover(parentA, parentB);
	}
	
	protected abstract Individual[] crossover(Individual parentA, Individual parentB);
}
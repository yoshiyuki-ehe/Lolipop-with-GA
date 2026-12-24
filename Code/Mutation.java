import java.util.Random;

public abstract class Mutation
{
	public double mutationRate = 0;
	public Random rand = null;
	
	public Individual tryMutate(Individual ind)
	{
		// mutation gagal
		if (rand.nextDouble() > mutationRate) return ind;
		// mutation berhasil
		return mutate(ind);
	}
	
	protected abstract Individual mutate(Individual ind);
}
import java.util.Random;

public class RandomResetMutation extends Mutation
{
	@Override
	protected Individual mutate(Individual ind)
	{
		// array chromosome tidak diclone karena individual yang tidak dimutasi tidak akan dipakai lagi
		int[] mutation = ind.chromosome;
		// ambil random index
		int dex = rand.nextInt(mutation.length);
		int alleleRange = ind.getAlleleRange();
		// ganti gen pada index tersebut dengan nilai random yang berbeda
		mutation[dex] = (mutation[dex] + 1 + rand.nextInt(alleleRange - 1)) % alleleRange;
		
		return ind.createFromChromosome(mutation);
	}
}
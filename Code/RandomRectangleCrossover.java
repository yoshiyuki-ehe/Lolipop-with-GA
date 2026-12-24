import java.util.Random;

public class RandomRectangleCrossover extends Crossover
{
	@Override
	protected Individual[] crossover(Individual parentA, Individual parentB)
	{
		// asumsi parentA dan parentB berasal dari Environment yang sama dan Chromosome Encoding sama
		// buat sebuah persegi panjang random
		int up = rand.nextInt(parentA.env.mapHeight);
		int down = rand.nextInt(parentA.env.mapHeight - up) + up;
		int left = rand.nextInt(parentA.env.mapWidth);
		int right = rand.nextInt(parentA.env.mapWidth - left) + left;
		
		int[] childA = parentA.chromosome.clone();
		int[] childB = parentB.chromosome.clone();
		
		for (int i = 0; i < childA.length; i++)
		{
			// tukar gen childA dan childB dalam persegi panjang tersebut
			if (parentA.coordinates[i].row >= up && parentA.coordinates[i].col >= left &&
				parentA.coordinates[i].row <= down && parentA.coordinates[i].col <= right)
			{
				childA[i] = parentB.chromosome[i];
			}
			else childB[i] = parentA.chromosome[i];
		}
		
		return new Individual[] {parentA.createFromChromosome(childA), parentA.createFromChromosome(childB)};
	}
}
import java.util.Random;

public class QuadrantCrossover extends Crossover
{
	@Override
	protected Individual[] crossover(Individual parentA, Individual parentB)
	{
		// asumsi parentA dan parentB berasal dari Environment yang sama dan Chromosome Encoding sama
		int midHeight = parentA.env.mapHeight / 2;
		int midWidth = parentA.env.mapWidth / 2;
		
		int[] childA = parentA.chromosome.clone();
		int[] childB = parentB.chromosome.clone();
		
		// kiri atas: kuadran 1
		// kanan atas: kuadran 2
		// kiri bawah: kuadran 3
		// kanan bawah: kuadran 4
		
		// jika tinggi ganjil kuadran bagian atas 1 unit lebih pendek
		// jika lebar ganjil kuadran bagian kiri 1 unit lebih pendek
		
		// kuadran 1 ikut kuadran 4
		// kuadran 2 ikut kuadran 3
		
		for (int i = 0; i < childA.length; i++)
		{
			// jika gen berada di kiri atas atau kanan bawah berikan gen parentB ke childA
			if (parentA.coordinates[i].row < midHeight == parentA.coordinates[i].col < midWidth)
			{
				childA[i] = parentB.chromosome[i];
			}
			// jika tidak berikan gen parentA ke childB
			else childB[i] = parentA.chromosome[i];
		}
		
		return new Individual[] {parentA.createFromChromosome(childA), parentA.createFromChromosome(childB)};
	}
}
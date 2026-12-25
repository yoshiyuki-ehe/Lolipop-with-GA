import java.util.Random;
import java.util.ArrayList;

public class LollipopsRunner
{
	public Population pop;
	public Termination ter;
	
	public LollipopsRunner(Environment env, Random rand, Individual encoding, Fitness fit, ParentSelection ps, Crossover cs, Mutation mut,
		Termination ter, int populationSize, double crossoverRate, double mutationRate, double elitismRate,
		int maxStagnantGenerations, double minRelativeChange, int evaluationBudget)
	{
		ps.rand = rand;
		cs.crossoverRate = crossoverRate;
		cs.rand = rand;
		mut.mutationRate = mutationRate;
		mut.rand = rand;
		
		pop = new Population(encoding.createTemplate(fit, env, rand), ps, cs, mut, populationSize, elitismRate);
		
		this.ter = ter.createNew(pop, maxStagnantGenerations, minRelativeChange, evaluationBudget);
	}
	
	public void run()
	{
		while (!ter.shouldTerminate()) pop.populateWithNextGeneration();
		// setelah run selesai informasi informasi seperti fitness individu terbaik dapat diakses dari Population
	}
}
public class FullParameterTermination implements Termination
{
    private Population population;
    private int maxStagnantGenerations;
    private double minRelativeChange;
    private double bestFitness;
	private int evaluationBudget;
    private int stagnantCount;

	// constructor kosong untuk generator
	public FullParameterTermination() {}

    public FullParameterTermination(Population population, int maxStagnantGenerations, double minRelativeChange, int evaluationBudget)
	{
        this.population = population;
        this.maxStagnantGenerations = maxStagnantGenerations;
        this.minRelativeChange = minRelativeChange;
		this.evaluationBudget = evaluationBudget;
        // bestFitness pada awalnya diset 0.000001 agar saat perhitungan perubahan relatif tidak ada error division by zero 
        bestFitness = 0.000001;
        stagnantCount = 0;
    }

    @Override
    public boolean shouldTerminate()
	{
        double currentBestFitness = population.bestIndividual.fitnessValue;

        // mencatat banyaknya stagnasi berturut-turut berdasarkan perubahan relatif
        if ((currentBestFitness - bestFitness) / bestFitness > minRelativeChange) stagnantCount = 0;
        else stagnantCount++;

        bestFitness = Math.max(bestFitness, currentBestFitness);

		// berhenti jika solusi sudah ditemukan, evaluation budget habis, atau stagnasi melebihi batas kesabaran
        return bestFitness == 1 || population.evaluationSpent >= evaluationBudget || stagnantCount >= maxStagnantGenerations;
    }
	
	@Override
	public Termination createNew(Population population, int maxStagnantGenerations, double minRelativeChange, int evaluationBudget)
	{
		return new FullParameterTermination(population, maxStagnantGenerations, minRelativeChange, evaluationBudget);
	}
}
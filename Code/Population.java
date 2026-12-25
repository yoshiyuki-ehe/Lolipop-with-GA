import java.util.Arrays;
import java.util.Random;

public class Population
{
    public Individual[] populationArray;
    public Individual generator;
	// bestIndividual disimpan agar individu terbaik tetap tersimpan saat elitismRate = 0
	public Individual bestIndividual;
	// nextGen menyimpan Individu saat membuat generasi baru
	private Individual[] nextGen;

	public ParentSelection ps;
	public Crossover cs;
	public Mutation mut;

    // culledGenSize merupakan banyaknya individu non-elit (diganti setiap pergantian generasi)
    private int culledGenSize;
    private int elitismCount;
    public int generation;
	public int evaluationSpent;
	
    public double[] fitnessPrefixSum;

    public Population(Individual generator, ParentSelection ps, Crossover cs, Mutation mut, int populationSize, double elitismRate)
	{
        this.generator = generator;
		this.ps = ps;
		this.cs = cs;
		this.mut = mut;
		initializeFirstGen(populationSize);

        // elitismCount dibulatkan ke bawah
        elitismCount = (int) (elitismRate * getPopulationSize());
        culledGenSize = populationSize - elitismCount;
		nextGen = new Individual[culledGenSize];
    }
    
    public int getPopulationSize()
	{
        return populationArray.length;
    }
	
	private void initializeFirstGen(int populationSize)
	{
		populationArray = new Individual[populationSize];
		fitnessPrefixSum = new double[populationSize];
		for (int i = 0; i < populationSize; i++) populationArray[i] = generator.createRandom();
		bestIndividual = populationArray[0];
		
		// generasi akan ditambah dalam refreshGeneration()
		generation = 0;
		// generasi pertama tidak dibatasi elitisme
		evaluationSpent = populationSize;
		refreshGeneration();
	}

    private void refreshGeneration()
	{
        Arrays.sort(populationArray);
		if (bestIndividual.compareTo(populationArray[0]) > 0) bestIndividual = populationArray[0];
        computeFitnessPrefixSum();
        generation++;
    }

    // fitnessPrefixSum dibuat agar ParentSelectionByFitness dapat dilakukan dengan kompleksitas O(logn)
    private void computeFitnessPrefixSum()
	{
        fitnessPrefixSum[0] = populationArray[0].fitnessValue;
        for (int i = 1; i < populationArray.length; i++) fitnessPrefixSum[i] = fitnessPrefixSum[i - 1] + populationArray[i].fitnessValue;
    }
    
    public void populateWithNextGeneration()
	{
        int i = 0, j;
        // looping dibuat dengan asumsi tidak pernah infinite loop yang disebabkan penciptaan Individual invalid
		while (i < culledGenSize)
		{
			Individual[] selectedParents = ps.selectParents(this, 2);
			Individual[] children = cs.tryCrossover(selectedParents[0], selectedParents[1]);
			
			// crossover berhasil jika anak bukan objek parent yang sama
			// kedua anak sudah dievaluasi meskipun salah satunya mungkin tidak dipakai
			if (children[0] != selectedParents[0]) evaluationSpent += children.length;
			
			for (j = 0; j < children.length && i + j < culledGenSize; j++)
			{
				nextGen[i + j] = mut.tryMutate(children[j]);
				// mutasi berhasil jika menghasilkan objek baru
				// mutasi yang berhasil memanggil evaluate()
				if (nextGen[i + j] != children[j]) evaluationSpent++;
			}
			i += children.length;
		}

        // ganti Individu non-elit dengan generasi selanjutnya
        for (i = 0; i < culledGenSize; i++) populationArray[elitismCount + i] = nextGen[i];
        refreshGeneration();
    }
}
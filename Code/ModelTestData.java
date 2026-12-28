public class ModelTestData implements Comparable<ModelTestData>
{
    public final String csvTemplate;

    public final int populationSize;
    public final double crossoverRate;
    public final double mutationRate;
    public final double elitismRate;

    public Individual[][] results;
    public int[] violationCount;
	public int[] successCount;
	public int totalViolations;
	public int totalSuccesses;
	public int numberOfSolvedMaps;

    public int[][] generationRan;
    public String[][] terminationCondition;

    public ModelTestData(int chromosomeCode, int fitnessCode, int parentSelectionCode, int crossoverCode, int mutationCode,
        int populationSize, double crossoverRate, double mutationRate, double elitismRate, Individual[][] results,
        int[][] generationRan, String[][] terminationCondition)
    {
        this.populationSize = populationSize;
        this.crossoverRate = crossoverRate;
        this.mutationRate = mutationRate;
        this.elitismRate = elitismRate;

        this.generationRan = generationRan;
        this.terminationCondition = terminationCondition;
        
        this.results = results;
        csvTemplate = TesterTools.chromosomeEncodings[chromosomeCode].getClass().getSimpleName() + "," +
		TesterTools.fitnessFunctions[fitnessCode].getClass().getSimpleName() + "," +
        TesterTools.parentSelections[parentSelectionCode].getClass().getSimpleName() + "," +
        TesterTools.crossovers[crossoverCode].getClass().getSimpleName() + "," +
        TesterTools.mutations[mutationCode].getClass().getSimpleName() + "," +
        populationSize + "," + crossoverRate + "," + mutationRate + "," + elitismRate;

        violationCount = new int[results.length];
        successCount = new int[results.length];
		totalViolations = 0;
		totalSuccesses = 0;
		numberOfSolvedMaps = 0;
		
		int i, j;
		for (i = 0; i < results.length; i++)
		{
			for (j = 0; j < results[0].length; j++)
			{
				violationCount[i] += results[i][j].violations;
				successCount[i] += results[i][j].violations == 0 ? 1 : 0;
			}
			totalViolations += violationCount[i];
			numberOfSolvedMaps += successCount[i] > 0 ? 1 : 0;
			totalSuccesses += successCount[i];
		}
    }

    @Override 
    public int compareTo(ModelTestData other)
    {
        int cmp = other.totalSuccesses - totalSuccesses;
		if (cmp != 0) return cmp;
		
		cmp = other.numberOfSolvedMaps - numberOfSolvedMaps;
		if (cmp != 0) return cmp;
		
		return totalViolations - other.totalViolations;
    }

    public String outputVerbose()
    {
        StringBuilder res = new StringBuilder();
        int i, j;
        for (i = 0; i < results.length; i++)
        {
            for (j = 0; j < results[i].length; j++)
            {
                res.append("\n" + csvTemplate + "," + TesterTools.mapNames[i] + "," + TesterTools.seeds[j] + ","
					+ results[i][j].violations + "," + generationRan[i][j] + "," + terminationCondition[i][j]);
            }
        }

        return res.toString();
    }

    public String outputVerboseDataOnly()
    {
        StringBuilder res = new StringBuilder();
        int i, j;
        for (i = 0; i < results.length; i++)
        {
            for (j = 0; j < results[i].length; j++)
            {
                res.append("\n" + TesterTools.mapNames[i] + "," + TesterTools.seeds[j] + ","
					+ results[i][j].violations + "," + generationRan[i][j] + "," + terminationCondition[i][j]);
            }
        }

        return res.toString();
    }

    public String outputSummary()
    {
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < results.length; i++)
		{
            res.append("\n" + csvTemplate + "," + TesterTools.mapNames[i] + ","
				+ successCount[i] + "," + ((successCount[i] > 0) ? "Yes" : "No") + "," + violationCount[i]);
		}

        return res.toString();
    }

    public String outputSummaryDataOnly()
    {
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < results.length; i++)
		{
            res.append("\n" + TesterTools.mapNames[i] + ","
				+ successCount[i] + "," + ((successCount[i] > 0) ? "Yes" : "No") + "," + violationCount[i]);
		}

        return res.toString();
    }
}
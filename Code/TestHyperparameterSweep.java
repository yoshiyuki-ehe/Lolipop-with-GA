import java.util.*;
import java.io.*;

public class TestHyperparameterSweep
{   
    public static void main(String [] args) throws Exception
	{
        int i, j, k;
        
        TesterTools.setOtherParameters();
        int[] seeds = TesterTools.seeds;

        TesterTools.readMaps();
        String[] mapNames = TesterTools.mapNames;
        Environment[] maps = TesterTools.maps;

		Termination ter = new FullParameterTermination();

        BufferedReader br = new BufferedReader(new FileReader(TesterTools.inputPath + "/Hyperparameters/CombinationHyperparameters.txt"));
        
        StringTokenizer stPopulation = new StringTokenizer(br.readLine());
        int nPopulation = stPopulation.countTokens();
        int[] hyperparamPopulation = new int[nPopulation];
        for (i = 0; i < nPopulation; i++) hyperparamPopulation[i] = Integer.parseInt(stPopulation.nextToken());
		
        StringTokenizer stCrossover = new StringTokenizer(br.readLine());
        int nCrossover = stCrossover.countTokens();
        double[] hyperparamCrossover = new double[nCrossover];
        for (i = 0; i < nCrossover; i++) hyperparamCrossover[i] = Double.parseDouble(stCrossover.nextToken());
        
        StringTokenizer stMutation = new StringTokenizer(br.readLine());
        int nMutation = stMutation.countTokens();
        double[] hyperparamMutation = new double[nMutation];
        for (i = 0; i < nMutation; i++) hyperparamMutation[i] = Double.parseDouble(stMutation.nextToken());
        
        StringTokenizer stElitism = new StringTokenizer(br.readLine());
        int nElitism = stElitism.countTokens();
        double[] hyperparamElitism = new double[nElitism];
        for (i = 0; i < nElitism; i++) hyperparamElitism[i] = Double.parseDouble(stElitism.nextToken());
        
        br.close();

        // menggunakan 1 jenis Model
        BufferedReader brModel = new BufferedReader(new FileReader(TesterTools.inputPath + "/Hyperparameters/SpecificModel.txt"));

        // ambil angkanya
        int encodingCode  = Integer.parseInt(brModel.readLine().trim());
        int fitnessCode  = Integer.parseInt(brModel.readLine().trim());
        int selectionCode = Integer.parseInt(brModel.readLine().trim());
        int crossoverCode = Integer.parseInt(brModel.readLine().trim());
        int mutationCode  = Integer.parseInt(brModel.readLine().trim());
        brModel.close();

        FileWriter rankings = new FileWriter(TesterTools.resultsPath + "/BestParametersPerRun.txt");

        br = new BufferedReader(new FileReader(TesterTools.inputPath + "/Hyperparameters/SpecificHyperparameters.txt"));
		int refPopSize = Integer.parseInt(br.readLine().trim());
		double refCsRate = Double.parseDouble(br.readLine().trim());
		double refMutRate = Double.parseDouble(br.readLine().trim());
		double refElitism = Double.parseDouble(br.readLine().trim());
        br.close();

		int evalBudget;
		
        // population size sweep
        ModelTestData[] populationTest = new ModelTestData[nPopulation];
        for (i = 0; i < nPopulation; i++)
		{
			Individual[][] res = new Individual[mapNames.length][seeds.length];
            int[][] generationRan = new int[mapNames.length][seeds.length];
            String[][] terminationCondition = new String[mapNames.length][seeds.length];
            for (j = 0; j < mapNames.length; j++)
			{
                for (k = 0; k < seeds.length; k++)
				{
					evalBudget = TesterTools.determineEvaluationBudget(maps[j], TesterTools.chromosomeEncodings[encodingCode]);
					LollipopsRunner runner = new LollipopsRunner(maps[j], new Random(seeds[k]),
						TesterTools.chromosomeEncodings[encodingCode], TesterTools.fitnessFunctions[fitnessCode],
						TesterTools.parentSelections[selectionCode], TesterTools.crossovers[crossoverCode],
						TesterTools.mutations[mutationCode], ter, hyperparamPopulation[i], refCsRate, refMutRate, refElitism,
						TesterTools.determineMaxStagnantGenerations(hyperparamPopulation[i], evalBudget), TesterTools.minRelativeChange, evalBudget);
					runner.run();

                    res[j][k] = runner.pop.bestIndividual;
                    generationRan[j][k] = runner.pop.generation;
                    terminationCondition[j][k] = runner.ter.terminationCondition();
                }
            }

            populationTest[i] = new ModelTestData(encodingCode, fitnessCode, selectionCode, crossoverCode, mutationCode,
                hyperparamPopulation[i], refCsRate, refMutRate, refElitism, res, generationRan, terminationCondition);
        }
        TesterTools.writeVerboseToFile("TestPopulation.csv", populationTest);
        Arrays.sort(populationTest);
        TesterTools.writeOverallPerformanceToFile("TestPopulationSweepOverallPerformance.csv", populationTest);
        rankings.append("Population Size:");
        for (i = 0; i < nPopulation; i++) rankings.append(" " + populationTest[i].populationSize);
        rankings.append("\n");

        refPopSize = populationTest[0].populationSize;
        // crossover rate sweep
        ModelTestData[] crossoverTest = new ModelTestData[nCrossover];
        for (i = 0; i < nCrossover; i++)
		{
			Individual[][] res = new Individual[mapNames.length][seeds.length];
            int[][] generationRan = new int[mapNames.length][seeds.length];
            String[][] terminationCondition = new String[mapNames.length][seeds.length];
            for (j = 0; j < mapNames.length; j++)
			{
                for (k = 0; k < seeds.length; k++)
				{
					evalBudget = TesterTools.determineEvaluationBudget(maps[j], TesterTools.chromosomeEncodings[encodingCode]);
					LollipopsRunner runner = new LollipopsRunner(maps[j], new Random(seeds[k]),
						TesterTools.chromosomeEncodings[encodingCode], TesterTools.fitnessFunctions[fitnessCode],
						TesterTools.parentSelections[selectionCode], TesterTools.crossovers[crossoverCode],
						TesterTools.mutations[mutationCode], ter, refPopSize, hyperparamCrossover[i], refMutRate, refElitism,
						TesterTools.determineMaxStagnantGenerations(refPopSize, evalBudget), TesterTools.minRelativeChange, evalBudget);
					runner.run();

                    res[j][k] = runner.pop.bestIndividual;
                    generationRan[j][k] = runner.pop.generation;
                    terminationCondition[j][k] = runner.ter.terminationCondition();
                }
            }

            crossoverTest[i] = new ModelTestData(encodingCode, fitnessCode, selectionCode, crossoverCode, mutationCode,
                refPopSize, hyperparamCrossover[i], refMutRate, refElitism, res, generationRan, terminationCondition);
        }
        TesterTools.writeVerboseToFile("TestCrossoverSweep.csv", crossoverTest);
        Arrays.sort(crossoverTest);
        TesterTools.writeOverallPerformanceToFile("TestCrossoverSweepOverallPerformance.csv", crossoverTest);
        rankings.append("Crossover Rate:");
        for (i = 0; i < nCrossover; i++) rankings.append(" " + crossoverTest[i].crossoverRate);
        rankings.append("\n");
        
        
        refCsRate = crossoverTest[0].crossoverRate;
        // mutation rate sweep
        ModelTestData[] mutationTest = new ModelTestData[nMutation];
        for (i = 0; i < nMutation; i++)
		{
			Individual[][] res = new Individual[mapNames.length][seeds.length];
            int[][] generationRan = new int[mapNames.length][seeds.length];
            String[][] terminationCondition = new String[mapNames.length][seeds.length];
            for (j = 0; j < mapNames.length; j++)
			{
                for (k = 0; k < seeds.length; k++)
				{
					evalBudget = TesterTools.determineEvaluationBudget(maps[j], TesterTools.chromosomeEncodings[encodingCode]);
					LollipopsRunner runner = new LollipopsRunner(maps[j], new Random(seeds[k]),
						TesterTools.chromosomeEncodings[encodingCode], TesterTools.fitnessFunctions[fitnessCode],
						TesterTools.parentSelections[selectionCode], TesterTools.crossovers[crossoverCode],
						TesterTools.mutations[mutationCode], ter, refPopSize, refCsRate, hyperparamMutation[i], refElitism,
						TesterTools.determineMaxStagnantGenerations(refPopSize, evalBudget), TesterTools.minRelativeChange, evalBudget);
					runner.run();

                    res[j][k] = runner.pop.bestIndividual;
                    generationRan[j][k] = runner.pop.generation;
                    terminationCondition[j][k] = runner.ter.terminationCondition();
                }
            }

            mutationTest[i] = new ModelTestData(encodingCode, fitnessCode, selectionCode, crossoverCode, mutationCode,
                refPopSize, refCsRate, hyperparamMutation[i], refElitism, res, generationRan, terminationCondition);
        }
        TesterTools.writeVerboseToFile("TestMutationSweep.csv", mutationTest);
        Arrays.sort(mutationTest);
        TesterTools.writeOverallPerformanceToFile("TestMutationSweepOverallPerformance.csv", mutationTest);
        rankings.append("Mutation Rate:");
        for (i = 0; i < nMutation; i++) rankings.append(" " + mutationTest[i].mutationRate);
        rankings.append("\n");


        refMutRate = mutationTest[0].mutationRate;
        //elitism rate sweep
        ModelTestData[] elitismTest = new ModelTestData[nElitism];
        for (i = 0; i < nElitism; i++)
		{
			Individual[][] res = new Individual[mapNames.length][seeds.length];
            int[][] generationRan = new int[mapNames.length][seeds.length];
            String[][] terminationCondition = new String[mapNames.length][seeds.length];
            for (j = 0; j < mapNames.length; j++)
			{
                for (k = 0; k < seeds.length; k++)
				{
					evalBudget = TesterTools.determineEvaluationBudget(maps[j], TesterTools.chromosomeEncodings[encodingCode]);
					LollipopsRunner runner = new LollipopsRunner(maps[j], new Random(seeds[k]),
						TesterTools.chromosomeEncodings[encodingCode], TesterTools.fitnessFunctions[fitnessCode],
						TesterTools.parentSelections[selectionCode], TesterTools.crossovers[crossoverCode],
						TesterTools.mutations[mutationCode], ter, refPopSize, refCsRate, refMutRate, hyperparamElitism[i],
						TesterTools.determineMaxStagnantGenerations(refPopSize, evalBudget), TesterTools.minRelativeChange, evalBudget);
					runner.run();

                    res[j][k] = runner.pop.bestIndividual;
                    generationRan[j][k] = runner.pop.generation;
                    terminationCondition[j][k] = runner.ter.terminationCondition();
                }
            }

            elitismTest[i] = new ModelTestData(encodingCode, fitnessCode, selectionCode, crossoverCode, mutationCode,
                refPopSize, refCsRate, refMutRate, hyperparamElitism[i], res, generationRan, terminationCondition);
        }
        TesterTools.writeVerboseToFile("TestElitismSweep.csv", elitismTest);
        Arrays.sort(elitismTest);
        TesterTools.writeOverallPerformanceToFile("TestElitismSweepOverallPerformance.csv", elitismTest);
        rankings.append("Elitism Rate:");
        for (i = 0; i < nElitism; i++) rankings.append(" " + elitismTest[i].elitismRate);
        rankings.close();
    }
}
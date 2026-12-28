import java.util.*;
import java.io.*;

public class TestAllHyperparameters
{
    public static void main(String [] args) throws Exception
	{
        int i, j, k, l, m, n;
        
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
		int fitnessCode = Integer.parseInt(brModel.readLine().trim());
        int selectionCode = Integer.parseInt(brModel.readLine().trim());
        int crossoverCode = Integer.parseInt(brModel.readLine().trim());
        int mutationCode  = Integer.parseInt(brModel.readLine().trim());
        brModel.close();

		int evalBudget;

        // model menyimpan semua kombinasi Hyperparameter
        ModelTestData[] model = new ModelTestData[nPopulation * nCrossover * nMutation * nElitism];
        
        for (i = 0; i < nPopulation; i++)
        {
            for (j = 0; j < nCrossover; j++)
            {
                for (k = 0; k < nMutation; k++)
                {
                    for (l = 0; l < nElitism; l++)
                    {
						Individual[][] res = new Individual[mapNames.length][seeds.length];
                        int[][] generationRan = new int[mapNames.length][seeds.length];
                        String[][] terminationCondition = new String[mapNames.length][seeds.length];
                        for (m = 0; m < mapNames.length; m++)
						{
                            for (n = 0; n < seeds.length; n++)
							{
                                evalBudget = TesterTools.determineEvaluationBudget(maps[m], TesterTools.chromosomeEncodings[encodingCode]);
								LollipopsRunner runner = new LollipopsRunner(maps[m], new Random(seeds[n]),
									TesterTools.chromosomeEncodings[encodingCode], TesterTools.fitnessFunctions[fitnessCode],
									TesterTools.parentSelections[selectionCode], TesterTools.crossovers[crossoverCode],
									TesterTools.mutations[mutationCode], ter, hyperparamPopulation[i], hyperparamCrossover[j],
									hyperparamMutation[k], hyperparamElitism[l],
									TesterTools.determineMaxStagnantGenerations(hyperparamPopulation[i], evalBudget), TesterTools.minRelativeChange, evalBudget);
								runner.run();
                            
                                res[m][n] = runner.pop.bestIndividual;
                                generationRan[m][n] = runner.pop.generation;
                                terminationCondition[m][n] = runner.ter.terminationCondition();
                            }
                        }

                        model[i * nCrossover * nMutation * nElitism +
                            j * nMutation * nElitism + k * nElitism + l] =
                            new ModelTestData(encodingCode, fitnessCode, selectionCode, crossoverCode, mutationCode,
                        hyperparamPopulation[i], hyperparamCrossover[j], hyperparamMutation[k], hyperparamElitism[l], res, generationRan, terminationCondition);
                    }
                }
            }
        }
        
        TesterTools.writeVerboseToFile("AllHyperparametersVerboseResults.csv", model);
        TesterTools.writeSummaryToFile("AllHyperparametersMapSummary.csv", model);
        Arrays.sort(model);
        TesterTools.writeOverallPerformanceToFile("AllHyperparametersResultsRanked.csv", model);
    }
}
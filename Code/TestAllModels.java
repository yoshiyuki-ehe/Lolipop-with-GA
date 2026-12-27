import java.util.*;
import java.io.*;

public class TestAllModels
{
    public static void main(String[] args) throws Exception
    {
        TesterTools.setOtherParameters();
        int[] seeds = TesterTools.seeds;

        TesterTools.readMaps();
        String[] mapNames = TesterTools.mapNames;
        Environment[] maps = TesterTools.maps;
        
        BufferedReader br = new BufferedReader(new FileReader(TesterTools.inputPath + "/Hyperparameters/SpecificHyperparameters.txt"));

		int popSize = Integer.parseInt(br.readLine().trim());
		double csRate = Double.parseDouble(br.readLine().trim());
		double mutRate = Double.parseDouble(br.readLine().trim());
		double elitism = Double.parseDouble(br.readLine().trim());

        br.close();
		
		Mutation mut = new RandomResetMutation();
		Termination ter = new FullParameterTermination();
        
        ModelTestData[] model = new ModelTestData[16];
        int i, j, k, l, m, n;
		int evalBudget;
        for (i = 0; i < 2; i++)
        {
            for (j = 0; j < 2; j++)
            {
                for (k = 0; k < 2; k++)
                {
                    for (l = 0; l < 2; l++)
                    {
                        Individual[][] res = new Individual[mapNames.length][seeds.length];
                        int[][] generationRan = new int[mapNames.length][seeds.length];
                        String[][] terminationCondition = new String[mapNames.length][seeds.length];
                        for (m = 0; m < mapNames.length; m++)
                        {
                            for (n = 0; n < seeds.length; n++)
                            {
								evalBudget = TesterTools.determineEvaluationBudget(maps[m], TesterTools.chromosomeEncodings[i]);
								LollipopsRunner runner = new LollipopsRunner(maps[m], new Random(seeds[n]),
									TesterTools.chromosomeEncodings[i], TesterTools.fitnessFunctions[j], TesterTools.parentSelections[k],
									TesterTools.crossovers[l], mut, ter, popSize, csRate, mutRate, elitism,
									TesterTools.determineMaxStagnantGenerations(popSize, evalBudget), TesterTools.minRelativeChange, evalBudget);
								runner.run();
                            
                                res[m][n] = runner.pop.bestIndividual;
                                generationRan[m][n] = runner.pop.generation;
                                terminationCondition[m][n] = runner.ter.terminationCondition();
                            }
                        }

                        model[i * 8 + j * 4 + k * 2 + l] = new ModelTestData(i, j, k, l, 0, popSize, csRate, mutRate, elitism, res, generationRan, terminationCondition);
                    }
                }
            }
        }

        TesterTools.writeVerboseToFile("AllModelsVerboseResults.csv", model);
        TesterTools.writeSummaryToFile("AllModelsMapSummary.csv", model);
        Arrays.sort(model);
        TesterTools.writeOverallPerformanceToFile("AllModelsResultsRanked.csv", model);
    }
}
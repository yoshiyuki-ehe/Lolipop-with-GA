import java.util.*;
import java.io.*;

public class TesterTools
{
    public static Random globalRand;

    public static final String projectRoot = System.getProperty("user.dir") + "/..";
    public static final String inputPath = projectRoot + "/Input";
    public static final String resultsPath = projectRoot + "/Results";

    public static final Individual[] chromosomeEncodings = new Individual[] {
        new SymbolIndividual(),
        new DecisionIndividual()
    };
	public static final Fitness[] fitnessFunctions = new Fitness[] {
		new LinearPenaltyFitness(),
		new QuadraticPenaltyFitness()
	};
    public static final ParentSelection[] parentSelections = new ParentSelection[] {
        new ParentSelectionByFitness(),
        new ParentSelectionByRank()
    };
    public static final Crossover[] crossovers = new Crossover[] {
        new RandomRectangleCrossover(),
        new QuadrantCrossover()
    };
    public static final Mutation[] mutations = new Mutation[] {
        new RandomResetMutation()
    };

    public static String[] mapNames;
    public static Environment[] maps;

    public static int[] seeds;

	public static int c = 0;
	
	public static int minGenerations = 0;

    public static double minRelativeChange = 0;

    public static void setOtherParameters() throws IOException
    {
        BufferedReader br = new BufferedReader(new FileReader(inputPath + "/Hyperparameters/OtherParameters.txt"));
        globalRand = new Random(Integer.parseInt(br.readLine().trim()));
        
        initializeSeeds(globalRand, Integer.parseInt(br.readLine().trim()));

		c = Integer.parseInt(br.readLine().trim());
		
		minGenerations = Integer.parseInt(br.readLine().trim());

        minRelativeChange = Double.parseDouble(br.readLine().trim());

        br.close();
    }

    public static void initializeSeeds(Random rand, int n)
    {
        seeds = new int[n];
        // referensi: kode pada pdf Tugas Pak Lionov membatasi seed pada rentang [0,65536]
        for (int i = 0; i < n; i++) seeds[i] = rand.nextInt(65537);
    }

    public static void readMaps() throws Exception
    {
        File folder = new File(inputPath + "/Maps");
        File[] list = folder.listFiles();
        mapNames = new String[list.length];
        maps = new Environment[list.length];

        int n, p, i, f;
        for (f = 0; f < list.length; f++)
        {
            BufferedReader br = new BufferedReader(new FileReader(list[f]));
            StringTokenizer st = new StringTokenizer(br.readLine());

            n = Integer.parseInt(st.nextToken().trim());
            // m tidak benar benar dibutuhkan karena banyak kolom langsung dibaca dari jumlah karakter di baris
            st.nextToken();
            p = Integer.parseInt(st.nextToken().trim());

            char[][] map = new char[n][];
            for (i = 0; i < n; i++) map[i] = br.readLine().trim().toCharArray();
            br.close();

            maps[f] = new Environment(map);
            // membaca nama file
            mapNames[f] = list[f].getName();
        }
    }

    public static double[] meanAndStdev(double[] arr)
    {
        int i;
        double mean = 0.0;
        double stdev = 0.0;

        // variabel mean menyimpan sum sementara
        for (i = 0; i < arr.length; i++) mean += arr[i];
        // mean = sum / n
        mean /= arr.length;

        // stdev = sqrt(sigma{(xi - mean)^2} / (n - 1))
        for (i = 0; i < arr.length; i++) stdev += Math.pow((arr[i] - mean), 2);
        stdev = Math.sqrt(stdev / (arr.length - 1));

        return new double[] {mean, stdev};
    }

    public static int determineEvaluationBudget(Environment map, Individual encoding)
    {
		// hasil chat saya dengan Gemini
		// evaluationBudget = c * n * k
		// c = hyperparameter (Gemini menyarankan 50)
		// n = banyaknya sel yang belum pasti nilainya
		// k = banyaknya allele valid pada chromosome encoding
		
		// Fitness dan Random yang dimasukkan tidak akan mempengaruhi ukuran map jadi tidak penting pakai yang mana
		// template tersebut tidak akan digunakan untuk eksperimen
		// hanya dipakai untuk menghitung jjumlah sel yang belum pasti nilainya
        return c * encoding.createTemplate(fitnessFunctions[0], map, globalRand).coordinates.length * encoding.getAlleleRange();
    }

    public static int determineMaxStagnantGenerations(int populationSize, int evaluationBudget)
    {
        // hasil chat saya dengan Gemini
		// maxStagnantGenerations = max(minGenerations, floor((0.2 * evaluationBudget) / populationSize))
		return Math.max(minGenerations, evaluationBudget / (5 * populationSize));
    }

    public static void writeVerboseToFile(String fileName, ModelTestData[] data) throws IOException
    {
		// delete file di lokasi tersebut jika ada
        new File(resultsPath + "/" + fileName).delete();
        FileWriter fw = new FileWriter(resultsPath + "/" + fileName);
        // Baris Header file CSV
        fw.append("Chromosome Encoding,Fitness Function,Parent Selection,Crossover,Mutation,Population Size,Crossover Rate,Mutation Rate,Elitism Rate,Map,Seed,Result");

        for (ModelTestData model : data) fw.append(model.outputVerbose());

        fw.close();
    }

    public static void writeBestToFile(String fileName, ModelTestData[] data) throws IOException
    {
        new File(resultsPath + "/" + fileName).delete();
        FileWriter fw = new FileWriter(resultsPath + "/" + fileName);
        fw.append("Chromosome Encoding,Fitness Function,Parent Selection,Crossover,Mutation,Population Size,Crossover Rate,Mutation Rate,Elitism Rate,Map,Best Result");

        for (ModelTestData model : data) fw.append(model.outputBest());

        fw.close();
    }

    public static void writeOverallMeanToFile(String fileName, ModelTestData[] data) throws IOException
    {
        new File(resultsPath + "/" + fileName).delete();
        FileWriter fw = new FileWriter(resultsPath + "/" + fileName);
        fw.append("Chromosome Encoding,Fitness Function,Parent Selection,Crossover,Mutation,Population Size,Crossover Rate,Mutation Rate,Elitism Rate,Overall Mean");

        for (ModelTestData model : data) fw.append("\n" + model.csvTemplate + "," + model.overallMean);

        fw.close();
    }
}
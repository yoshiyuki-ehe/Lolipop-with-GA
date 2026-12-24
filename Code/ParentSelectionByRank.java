import java.util.Random;

public class ParentSelectionByRank extends ParentSelection
{
    @Override
    public Individual[] selectParents(Population pop, int n)
    {
        // masukkan pop yang telah disort sebagai kandidat parent
        int totalRank = termial(pop.getPopulationSize());
		int rouletteResult;
		int selectedParentIndex;

        // array hasil parent-parent terpilih (yang direturn)
        Individual[] selectedParents = new Individual[n];
        
        // ambil parent sebanyak n
        for (int i = 0; i < n; i++)
        {
            // ambil nilai sembarang rouletteResult dari 0 sampai total nilai fitness
            rouletteResult = rand.nextInt(totalRank);
            
            // untuk mengambil sebuah kandidat acak untuk dimasukkan ke selectedParents
            // pakai inverse function termial untuk mendapatkan index dari nilai (index diambil dari belakang)
            selectedParentIndex = pop.getPopulationSize() - inverseTermial(rouletteResult) - 1;
            selectedParents[i] = pop.populationArray[selectedParentIndex];
        }

        return selectedParents;
    }

    private int termial(int n)
	{
        return n * (n + 1) / 2;
    }

    // perhitungan invers termial dengan kompleksitas O(1)
    private int inverseTermial(int y)
	{
        // rumus mencari nilai x pada fungsi kuadrat
        // 0 = ax^2 + bx + c
        // x = (-1 +- sqrt(b^2 - 4ac)) / 2a
        // Termial(n) = n * (n + 1) / 2
        // 2 * Termial(n) = n^2 + n
        // 0 = n^2 + n + 2 * Termial(n)
        // nilai invers yang dibutuhkan merupakan nilai positif
        // n = (-1 + sqrt(1 + 4 * 2 * Termial(n))) / 2
        // n = (-1 + sqrt(1 + 8 * Termial(n))) / 2

        return (-1 + (int) (Math.sqrt(1 + 8 * y))) / 2;
    }
}
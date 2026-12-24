import java.util.Random;
import java.util.ArrayList;

public class SymbolIndividual extends Individual
{
	// constructor kosong untuk generator
	public SymbolIndividual() {}

	// constructor untuk membuat template
	public SymbolIndividual(Fitness fit, Environment env, Random rand)
	{
		this.fit = fit;
		this.env = env;
		this.rand = rand;
		
		ArrayList<Point> coords = new ArrayList<>();
		int i, j;
		
		for (i = 0; i < env.mapHeight; i++)
		{
			for (j = 0; j < env.mapWidth; j++)
			{
				// Chromosome SymbolIndividual menentukan setiap petak yang belum pasti isinya
				if (env.precomputedMap[i][j] < ' ')
				{
					coords.add(new Point(i, j));
				}
			}
		}
		
		coordinates = coords.toArray(new Point[0]);
	}

	// constructor untuk randomly generated individual
	public SymbolIndividual(Fitness fit, Environment env, Random rand, Point[] coordinates)
	{
		this.fit = fit;
		this.env = env;
		this.rand = rand;
		this.coordinates = coordinates;
		
		int i, j, k;
		int neighbour;
		
		boolean[][] marked = new boolean[env.mapHeight][env.mapWidth];
		actualMap = pickADir(marked);
		chromosome = new int[coordinates.length];
		
		for (i = 0; i < chromosome.length; i++)
		{			
			// prioritaskan pilihan pickADir
			if (env.precomputedMap[coordinates[i].row][coordinates[i].col] == '\u0001')
			{
				switch (actualMap[coordinates[i].row][coordinates[i].col])
				{
					case ' ' -> chromosome[i] = 0;
					case 'O' -> chromosome[i] = 1;
					case '|' -> chromosome[i] = 2;
					case '-' -> chromosome[i] = 3;
				}
				continue;
			}
			
			if (marked[coordinates[i].row][coordinates[i].col]) continue;
			
			// pilih simbol random (atau kosong)
			chromosome[i] = rand.nextInt(4);
			if (chromosome[i] == 0) continue;
			
			// cek jika simbol tersebut legal terhadap semua tetangganya
			neighbour = -1;
			for (j = 0; j < 4; j++)
			{
				Point near = new Point(coordinates[i].row + dir[j][0], coordinates[i].col + dir[j][1]);
				if (near.row >= 0 && near.col >= 0 && near.row < marked.length && near.col < marked[0].length
					&& actualMap[near.row][near.col] > ' ')
				{
					// tetangga harus cocok dan hanya boleh ada 1
					if (actualMap[near.row][near.col] != putSymbol[chromosome[i] - 1][j] || neighbour > -1) j = 4;
					// tetangga tersebut tidak boleh sudah memiliki pasangan
					else for (k = 0; k < 4; k++)
					{
						Point far = new Point(near.row + dir[k][0], near.col + dir[k][1]);
						if (far.row >= 0 && far.col >= 0 && far.row < marked.length && far.col < marked[0].length
							&& actualMap[far.row][far.col] > ' ') j = 4;
					}
					neighbour = j;
				}
			}
			
			// jika tidak legal, undo penempatan simbol
			if (j == 5)
			{
				chromosome[i] = 0;
				continue;
			}
			
			// jika ada tetangga valid tandai sekitar Lollipop tersebut pasti kosong
			if (neighbour > -1)
			{
				for (j = 0; j < 4; j++)
				{
					Point near = new Point(coordinates[i].row + dir[j][0], coordinates[i].col + dir[j][1]);
					if (near.row >= 0 && near.col >= 0 && near.row < marked.length && near.col < marked[0].length)
					{
						marked[near.row][near.col] = true;
					}
				}
				for (j = 0; j < 3; j++)
				{
					Point far = new Point(coordinates[i].row + check[neighbour][j][0], coordinates[i].col + check[neighbour][j][1]);
					if (far.row >= 0 && far.col >= 0 && far.row < marked.length && far.col < marked[0].length)
					{
						marked[far.row][far.col] = true;
					}
				}
			}
			
			switch (chromosome[i])
			{
				case 1 -> actualMap[coordinates[i].row][coordinates[i].col] = 'O';
				case 2 -> actualMap[coordinates[i].row][coordinates[i].col] = '|';
				case 3 -> actualMap[coordinates[i].row][coordinates[i].col] = '-';
			}
		}
		
		evaluate();
	}
	
	// constructor individual berdasarkan chromosome
	public SymbolIndividual(Fitness fit, Environment env, Random rand, Point[] coordinates, int[] chromosome)
	{
		this.fit = fit;
		this.env = env;
		this.rand = rand;
		this.coordinates = coordinates;
		this.chromosome = chromosome;
		
		actualMap = new char[env.mapHeight][env.mapWidth];
		int i, j;
		
		// salin precomputedMap
		for (i = 0; i < env.mapHeight; i++)
		{
			for (j = 0; j < env.mapWidth; j++)
			{
				actualMap[i][j] = env.precomputedMap[i][j];
			}
		}
		
		for (i = 0; i < chromosome.length; i++)
		{
			switch (chromosome[i])
			{
				case 0 -> actualMap[coordinates[i].row][coordinates[i].col] = ' ';
				case 1 -> actualMap[coordinates[i].row][coordinates[i].col] = 'O';
				case 2 -> actualMap[coordinates[i].row][coordinates[i].col] = '|';
				case 3 -> actualMap[coordinates[i].row][coordinates[i].col] = '-';
			}
		}
		
		evaluate();
	}
	
	@Override
	public Individual createTemplate(Fitness fit, Environment env, Random rand)
	{
		return new SymbolIndividual(fit, env, rand);
	}
	
	@Override
	public Individual createRandom()
	{
		return new SymbolIndividual(fit, env, rand, coordinates);
	}
	
	@Override
	public Individual createFromChromosome(int[] chromosome)
	{
		return new SymbolIndividual(fit, env, rand, coordinates, chromosome);
	}
	
	@Override
	public int getAlleleRange()
	{
		return 4;
	}
}
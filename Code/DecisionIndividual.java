import java.util.Random;
import java.util.ArrayList;

public class DecisionIndividual extends Individual
{
	// constructor kosong untuk generator
	public DecisionIndividual() {}
	
	// constructor untuk membuat template
	public DecisionIndividual(Fitness fit, Environment env, Random rand)
	{
		this.fit = fit;
		this.env = env;
		this.rand = rand;
		
		ArrayList<Point> coords = new ArrayList<>();
		int i, j, k;
		
		for (i = 0; i < env.mapHeight; i++)
		{
			for (j = 0; j < env.mapWidth; j++)
			{
				// Chromosome DecicionsIndividual hanya menandai petak dimana lingkaran dapat diletakkan
				switch (env.precomputedMap[i][j])
				{
					case '\u0000' -> coords.add(new Point(i, j));
					case '\u0001' ->
					{
						for (k = 0; k < 4; k++)
						{
							Point near = new Point(i + dir[k][0], j + dir[k][1]);
							if (near.row >= 0 && near.col >= 0 && near.row < env.mapHeight && near.col < env.mapWidth
								&& env.precomputedMap[near.row][near.col] == 'O') k = 4;
						}
						
						// simbol yang terhubung ke petak tersebut adalah batang
						// kasus bertetangga dengan 2 objek diabaikan karena '\u0001' tidak mungkin bertetangga dengan lebih dari 1 objek
						if (k == 4) coords.add(new Point(i, j));
					}
					// jika lingkaran belum dilengkapi
					case 'O' ->
					{
						if (env.pickDir[i][j].length > 0) coords.add(new Point(i, j));
					}
				}
			}
		}
		
		coordinates = coords.toArray(new Point[0]);
	}
	
	// constructor untuk randomly generated individual
	public DecisionIndividual(Fitness fit, Environment env, Random rand, Point[] coordinates)
	{
		this.fit = fit;
		this.env = env;
		this.rand = rand;
		this.coordinates = coordinates;
		
		int i, j;
		
		boolean[][] marked = new boolean[env.mapHeight][env.mapWidth];
		actualMap = pickADir(marked);
		chromosome = new int[coordinates.length];
		
		for (i = 0; i < chromosome.length; i++)
		{
			// prioritaskan pilihan pickADir
			// berlaku untuk petak '\u0001' dan lingkaran yang belum dilengkapi
			if (env.precomputedMap[coordinates[i].row][coordinates[i].col] != '\u0000')
			{
				if (actualMap[coordinates[i].row][coordinates[i].col] == 'O')
				{
					// cari arah dari simbol di tetangganya
					// dapat dipastikan hanya ada 1 simbol di tetangganya yang merupakan batang
					for (j = 0; j < 4; j++)
					{
						Point near = new Point(coordinates[i].row + dir[j][0], coordinates[i].col + dir[j][1]);
						if (near.row >= 0 && near.col >= 0 && near.row < marked.length && near.col < marked[0].length
							&& actualMap[near.row][near.col] > ' ')
						{
							chromosome[i] = j + 1;
							j = 4;
						}
					}
				}
			}
			else if (!marked[coordinates[i].row][coordinates[i].col])
			{
				// pilih decision random
				chromosome[i] = rand.nextInt(5);
				// cek jika decision tersebut valid
				if (chromosome[i] > 0)
				{
					Point near = new Point(coordinates[i].row + dir[chromosome[i] - 1][0], coordinates[i].col + dir[chromosome[i] - 1][1]);
					// penempatan hanya memungkinkan jika petak tersebut tentatif pada precomputedMap dan belum ditandai
					if (near.row >= 0 && near.col >= 0 && near.row < marked.length && near.col < marked[0].length
						&& !marked[near.row][near.col] && env.precomputedMap[near.row][near.col] == '\u0000')
					{
						// tandai semua tetangga jauh dan tetangga dekat pasti kosong
						for (j = 0; j < 3; j++)
						{
							Point far = new Point(coordinates[i].row + check[chromosome[i] - 1][j][0], coordinates[i].col + check[chromosome[i] - 1][j][1]);
							if (far.row >= 0 && far.col >= 0 && far.row < marked.length && far.col < marked[0].length)
							{
								marked[far.row][far.col] = true;
							}
						}
						for (j = 0; j < 4; j++)
						{
							Point far = new Point(coordinates[i].row + dir[j][0], coordinates[i].col + dir[j][1]);
							if (far.row >= 0 && far.col >= 0 && far.row < marked.length && far.col < marked[0].length)
							{
								marked[far.row][far.col] = true;
							}
						}
						
						// letakkan simbol yang sesuai
						actualMap[coordinates[i].row][coordinates[i].col] = 'O';
						actualMap[near.row][near.col] = putSymbol[0][chromosome[i] - 1];
					}
					// undo penempatan
					else chromosome[i] = 0;
				}
			}
		}
		
		evaluate();
	}
	
	// constructor individual berdasarkan chromosome
	public DecisionIndividual(Fitness fit, Environment env, Random rand, Point[] coordinates, int[] chromosome)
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
			if (chromosome[i] > 0)
			{
				Point near = new Point(coordinates[i].row + dir[chromosome[i] - 1][0], coordinates[i].col + dir[chromosome[i] - 1][1]);
				// batang di luar map diabaikan
				if (near.row >= 0 && near.col >= 0 && near.row < env.mapHeight && near.col < env.mapWidth)
				{
					actualMap[coordinates[i].row][coordinates[i].col] = 'O';
					// letakkan batang pada arah yang ditunjuk oleh Lollipop di petak tersebut
					actualMap[near.row][near.col] = putSymbol[0][chromosome[i] - 1];
				}
			}
			// tandai petak yang belum disentuh kromosom lain kosong
			else if (actualMap[coordinates[i].row][coordinates[i].col] == '\u0000')
			{
				actualMap[coordinates[i].row][coordinates[i].col] = ' ';
			}
		}
		
		evaluate();
	}
	
	@Override
	public Individual createTemplate(Fitness fit, Environment env, Random rand)
	{
		return new DecisionIndividual(fit, env, rand);
	}
	
	@Override
	public Individual createRandom()
	{
		return new DecisionIndividual(fit, env, rand, coordinates);
	}
	
	@Override
	public Individual createFromChromosome(int[] chromosome)
	{
		return new DecisionIndividual(fit, env, rand, coordinates, chromosome);
	}
	
	@Override
	public int getAlleleRange()
	{
		return 5;
	}
}
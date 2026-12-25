import java.util.Random;

public abstract class Individual implements Comparable<Individual>
{
	public static final int dir[][] = new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
	protected static final int[][][] check = new int[][][]
		{{{-2, 0}, {-1, -1}, {-1, 1}},
		{{2, 0}, {1, 1}, {1, -1}},
		{{0, -2}, {-1, -1}, {1, -1}},
		{{0, 2}, {1, 1}, {-1, 1}}};
	protected static final char putSymbol[][] = {{'|', '|', '-', '-'}, {'O', 'O', ' ', ' '}, {' ', ' ', 'O', 'O'}};
	
	// objective value tidak disimpan karena hanya menyimpan nilai biner, valid atau tidak
	// fitnessValue didesain agar dapat digunakan untuk menentukan validitas posisi 
	protected Fitness fit;
    public double fitnessValue = 0;
	public int violations = 0;
    public int[] chromosome;
	
	protected Environment env;
	protected char[][] actualMap;
	// koordinat masing masing kromosom
	protected Point[] coordinates;
	
	protected Random rand;

    @Override
    public int compareTo(Individual other)
	{
        // fitness tertinggi di depan
        return Double.compare(other.fitnessValue, this.fitnessValue);
    }

    protected void evaluate()
	{
		int neighbours;
		// k = 0 untuk menghindari variable k might not have been initialized
	    int i, j, k = 0, l, m;
		// out digunakan sebagai stopper
		Point out = new Point(-1, -1);
		
	    for (i = 0; i < env.mapHeight; i++)
	    {
		    for (j = 0; j < env.mapWidth; j++)
		    {
				// jika ada simbol pasti di precomputedMap yang berbeda dengan pada actualMap pasti konfigurasi invalid
			    if (actualMap[i][j] != env.precomputedMap[i][j] && env.precomputedMap[i][j] > '\u0001')
				{
					violations = 1000;
					fitnessValue = 0.00001;
					return;
				}
				// '\u0000', '\u0001', dan spasi memiliki nilai ASCII yang lebih rendah dibandingkan karakter karakter lain
				// cek jika isi petak merupakan objek
			    else if (actualMap[i][j] > ' ')
			    {
					switch (actualMap[i][j])
					{
						case 'O' -> k = 0;
						case '|' -> k = 1;
						case '-' -> k = 2;
					}
					
					neighbours = 0;
				    for (l = 0; l < 4; l++)
					{
						Point scan = new Point(i + dir[l][0], j + dir[l][1]);
						if (scan.row >= 0 && scan.col >= 0 && scan.row < env.mapHeight && scan.col < env.mapWidth)
						{
							// cek simbol invalid di samping petak ini
							if (actualMap[scan.row][scan.col] > ' ')
							{
								if (actualMap[scan.row][scan.col] != putSymbol[k][l])
								{
									violations = 1000;
									fitnessValue = 0.00001;
									return;
								}
								// cek jika sebuah batang terhubung ke lebih dari satu lingkaran
								// atau sebuah lingkaran terhubung ke lebih dari satu batang
								if (++neighbours > 1)
								{
									violations = 1000;
									fitnessValue = 0.00001;
									return;
								}
							}
							else
							{
								m = 2;
								scan = new Point(i + dir[l][0] * m, j + dir[l][1] * m);
								
								// "raycast" ke arah tersebut sampai menemukan objek lain atau menabrak dinding
								while (scan.row >= 0 && scan.col >= 0 && scan.row < env.mapHeight && scan.col < env.mapWidth)
								{
									// jika ditemukan objek lain
									if (actualMap[scan.row][scan.col] > ' ')
									{
										if (actualMap[scan.row][scan.col] == actualMap[i][j]) violations++;
										// hentikan pencarian sekarang juga
										scan = out;
									}
									// jika tidak lanjut mencari
									else
									{
										m++;
										scan = new Point(i + dir[l][0] * m, j + dir[l][1] * m);
									}
								}
							}
						}
					}
					
					// jika lingkaran sendiri atau batang sendiri tambah violation
					if (neighbours == 0) violations += 2;
			    }
		    }
	    }
		
		// violations pasti genap karena setiap pasangan yang berhadapan pasti dihitung 2 kali
		// bagi 2 kemudian tambah 1 untuk mencegah division by 0
		// jika violations = 0 pasti fitness = 1 (max fitness)
		violations /= 2;
		fitnessValue = fit.calculateFitness(violations + 1);
    }
	
	// fungsi untuk melengkapi semua Lollipop pada peta
	// (atau abaikan) jika posisi Lollipop lain menghalangi pilihan Lollipop tersebut
	protected char[][] pickADir(boolean[][] marked)
	{
		char[][] res = new char[env.mapHeight][env.mapWidth];
		int decision;
		int i, j, k = 0;
		
		for (i = 0; i < res.length; i++)
		{
			for (j = 0; j < res[0].length; j++)
			{
				if (env.precomputedMap[i][j] == '\u0000') res[i][j] = ' ';
				else if (env.pickDir[i][j].length > 0)
				{
					res[i][j] = env.precomputedMap[i][j];
					for (k = 0; k < env.pickDir[i][j].length; k++)
					{
						// tandai tetangganya pasti kosong
						// marked tidak dibaca untuk pengambilan pickADir jadi tandai saja semuanya
						marked[i + dir[env.pickDir[i][j][k]][0]][j + dir[env.pickDir[i][j][k]][1]] = true;
						// kosongkan tetangga dekatnya
						res[i + dir[env.pickDir[i][j][k]][0]][j + dir[env.pickDir[i][j][k]][1]] = ' ';
					}
					
					// pilih arah
					decision = env.pickDir[i][j][rand.nextInt(env.pickDir[i][j].length)];
					
					// cek jika pasangan pada arah tersebut menyentuh pasangan yang sudah dipasang sebelumnya
					for (k = 0; k < 3; k++)
					{
						Point far = new Point(i + check[decision][k][0], j + check[decision][k][1]);
						if (far.row >= 0 && far.col >= 0 && far.row < res.length && far.col < res[0].length
							&& res[far.row][far.col] > ' ') k = 3;
					}
					
					// k = 4 menandakan Lollipop bersentuhan sehingga decision dibatalkan (simbol dibiarkan sendiri)
					if (k == 3)
					{
						switch (env.precomputedMap[i][j])
						{
							case 'O' -> k = 0;
							case '|' -> k = 1;
							case '-' -> k = 2;
						}
						// pasang simbol yang dipilih
						res[i + dir[decision][0]][j + dir[decision][1]] = putSymbol[k][decision];
						
						// tandai petak di sekitar simbol yang baru saja dipasang pasti kosong
						for (k = 0; k < 3; k++)
						{
							Point far = new Point(i + check[decision][k][0], j + check[decision][k][1]);
							if (far.row >= 0 && far.col >= 0 && far.row < res.length && far.col < res[0].length)
							{
								marked[far.row][far.col] = true;
							}
						}
					}
				}
				else if (env.precomputedMap[i][j] >= ' ') res[i][j] = env.precomputedMap[i][j];
			}
		}
		return res;
	}
	
	public abstract Individual createTemplate(Fitness fit, Environment env, Random rand);
	public abstract Individual createRandom();
	public abstract Individual createFromChromosome(int[] chromosome);
	public abstract int getAlleleRange();
}
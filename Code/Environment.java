import java.util.Arrays;
import java.util.LinkedList;

public class Environment
{
    // precompute directions (atas, bawah, kiri, kanan)
    // dibuat static karena semua Environment pasti menggunakan direction yang sama meskipun dalam kasus ini hanya ada 1
    private static final int[][] dir = new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
	private static final int[][][] check = new int[][][]
		{{{-2, 0}, {-1, -1}, {-1, 1}},
		{{2, 0}, {1, 1}, {1, -1}},
		{{0, -2}, {-1, -1}, {1, -1}},
		{{0, 2}, {1, 1}, {-1, 1}}};
	// putSymbol[index][dir] meyatakan simbol yang dapat diletakkan oleh simbol dengan index tersebut pada arah ke-dir
	private static final char putSymbol[][] = {{'|', '|', '-', '-'}, {'O', 'O', ' ', ' '}, {' ', ' ', 'O', 'O'}};
	
    private char[][] map;
    public char[][] precomputedMap;
	// pickDir menyimpan arah arah sebuah simbol bisa dilengkapi
	public int[][][] pickDir;
    public final int mapHeight;
    public final int mapWidth;

    public Environment(char[][] map)
    {
        this.map = map;
        mapHeight = map.length;
        mapWidth = map[0].length;
        // asumsi n (tinggi map) dan m (lebar map) pada setiap testcase >= 1
        
		elimination();
    }

	// tandai petak yang kemungkinannya hanya 1 dengan kompleksitas O(mn) untuk keseluruhan peta
    private void elimination()
	{
		// predeclaration
		// k = 0 untuk menghindari variable k might not have been initialized
		int i, j, k = 0, l, m, n;
		// array yang berisi indeks arah dimana komponen dapat diletakkan
		// ukurannya 4 karena maksimal ada 4 arah yang mungkin
		int[] clear = new int[4];
		
		precomputedMap = new char[mapHeight][mapWidth];
		pickDir = new int[mapHeight][mapWidth][];
		
		// queue simbol yang perlu diperiksa
		LinkedList<Point> queue = new LinkedList<>();
		
		// salin simbol pada map, titik dibiarkan '\u0000' (tentatif)
		for (i = 0; i < mapHeight; i++)
		{
			for (j = 0; j < mapWidth; j++)
			{
				if (map[i][j] != '.')
				{
					precomputedMap[i][j] = map[i][j];
					// semua simbol pada map perlu diperiksa
					queue.add(new Point(i, j));
				}
				pickDir[i][j] = new int[0];
			}
		}
		
		boolean paired;
		while (!queue.isEmpty())
		{
			Point cur = queue.poll();
			
			switch (precomputedMap[cur.row][cur.col])
			{
				case 'O' -> k = 0;
				case '|' -> k = 1;
				case '-' -> k = 2;
			}
			
			// cek jika simbol ini sudah memiliki pasangan
			paired = false;
			for (m = 0; m < 4; m++)
			{
				Point near = new Point(cur.row + dir[m][0], cur.col + dir[m][1]);
				if (near.row >= 0 && near.col >= 0 && near.row < mapHeight && near.col < mapWidth
					&& precomputedMap[near.row][near.col] > ' '
					&& precomputedMap[near.row][near.col] == putSymbol[k][m]) paired = true;
			}
			
			l = 0;
			
			for (m = 0; m < 4; m++)
			{
				Point near = new Point(cur.row + dir[m][0], cur.col + dir[m][1]);
				// cek jika tetangga pada arah yang dipilih berada di dalam map
				// dan belum berisi simbol ataupun dipastikan kosong
				if (near.row >= 0 && near.col >= 0 && near.row < mapHeight && near.col < mapWidth
					&& precomputedMap[near.row][near.col] < ' ')
				{
					// tandai petak di sebelah garis atau pasangan yang sudah lengkap pasti kosong
					if (paired || putSymbol[k][m] == ' ') precomputedMap[near.row][near.col] = ' ';
					else
					{
						// cek jika ada objek selain dirinya sendiri di dekat tetangganya
						for (n = 0; n < 3; n++)
						{
							Point far = new Point(cur.row + check[m][n][0], cur.col + check[m][n][1]);
							if (far.row >= 0 && far.col >= 0 && far.row < mapHeight && far.col < mapWidth
								&& precomputedMap[far.row][far.col] > ' ') n = 3;
							// jika ada objek lain di dekat tetangga tersebut maka nilai n akan diset 3
							// sebelum keluar dari looping n akan diincrement menjadi 4 terlebih dahulu
							// n = 4 menandakan tetangga tersebut pasti kosong
						}
						
						// catat tetangga dalam daftar tetangga yang dapat dipasangi objek
						if (n < 4)
						{
							precomputedMap[near.row][near.col] = '\u0001';
							clear[l++] = m;
						}
						// atau tandai bahwa tidak mungkin ada objek di petak tersebut
						else precomputedMap[near.row][near.col] = ' ';
					}
				}
			}
			
			// jika tetangga dekat yang dapat diisi hanya 1 isi dengan simbol pelengkap
			if (l == 1)
			{
				precomputedMap[cur.row + dir[clear[0]][0]][cur.col + dir[clear[0]][1]] = putSymbol[k][clear[0]];
				pickDir[cur.row][cur.col] = new int[0];
				
				// periksa ulang simbol di sekitar pasangan baru (termasuk pasangan itu sendiri)
				// hanya simbol berjarak maksimal 2 yang opsinya dapat berubah, sehingga O(1) per pemasangan
				for (m = -2; m <= 2; m++)
				{
					for (n = -2; n <= 2; n++)
					{
						Point near = new Point(cur.row + dir[clear[0]][0] + m, cur.col + dir[clear[0]][1] + n);
						if (Math.abs(m) + Math.abs(n) <= 2
							&& near.row >= 0 && near.col >= 0 && near.row < mapHeight && near.col < mapWidth
							&& precomputedMap[near.row][near.col] > ' ') queue.add(near);
					}
				}
			}
			// jika ada 0 atau lebih dari 1 opsi
			else pickDir[cur.row][cur.col] = Arrays.copyOf(clear, l);
		}
		
		// jika di sekitar sebuah petak tentatif pasti kosong semua
		// tidak mungkin ada Lollipop yang menyentuh petak tersebut
		for (i = 0; i < mapHeight; i++)
		{
			for (j = 0; j < mapWidth; j++)
			{
				if (precomputedMap[i][j] == '\u0000')
				{
					for (k = 0; k < 4; k++)
					{
						Point near = new Point(i + dir[k][0], j + dir[k][1]);
						if (near.row >= 0 && near.col >= 0 && near.row < mapHeight && near.col < mapWidth
						&& precomputedMap[near.row][near.col] == '\u0000') k = 4;
					}
					
					if (k == 4) precomputedMap[i][j] = ' ';
				}
			}
		}
	}
}
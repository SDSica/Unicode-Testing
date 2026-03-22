package jpp.qrcode;

public class ReservedModulesMask {
	private final boolean [][] mask;

	public ReservedModulesMask(boolean[][] mask) {
		this.mask = mask;
	}

	public boolean isReserved(int i, int j) {
		return mask[i][j];
	}

	public int size() {
		return mask.length;
	}

	public static ReservedModulesMask forVersion(Version version) {
		int size = version.size();
		boolean[][] mask = new boolean[size][size];

		//1. Finder Pattern (7x7) und Separators (8x8)
		//ObenLinks
		markRectangle(mask,0,0,9,9);
		//ObenRechts
		markRectangle(mask, 0, size - 8,8,8);
		//UntenLinks
		markRectangle(mask,size-8,0,8,8);

		//2. Timing Patern (Reihe 6 und Spalte 6)
		for (int i = 0; i<size; i++){
			mask[6][i] = true;
			mask[i][6] = true;
		}

		//3.Allignment Patters (5x5)
		int[] alingPosition = version.alignmentPositions();
		for (int r: alingPosition){
			for(int c : alingPosition){
				//Skippe wenn Überlappung mit Finder Pattern
				if(!((r<9 && c <9) || (r < 9 && c > size -9)|| (r > size - 9 && c < 9))){
					markRectangle(mask, r-2, c-2, 5 ,5 );
				}
			}
		}
		//4. Format Info Bereich
		//Horizontale Balken
		markRectangle(mask, 8,0,1,9); //links
		markRectangle(mask, 8, size -8,1,8); //rechts
		//Vertikal
		markRectangle(mask,0,8,9,1); //Oben
		markRectangle(mask, size-8,8,8,1); //unten

		//5. Vers Information (ab Vers 6+)
		if (version.number() > 6){
			markRectangle(mask,size - 11, 0, 3, 6); //unten links block
			markRectangle(mask, 0, size - 11, 6, 3); //oben rechts block
		}

		return new ReservedModulesMask(mask);
	}

	private static void markRectangle(boolean[][] mask, int row, int col, int height, int width) {
		for (int r = row; r < row + height; r++) {
			for (int c = col; c < col + width; c++) {
				if (r >= 0 && r < mask.length && c >= 0 && c < mask.length) {
					mask[r][c] = true;
				}
			}
		}
	}
}

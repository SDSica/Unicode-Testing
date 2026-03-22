package jpp.qrcode;

public class QRCode {

	private final boolean [][] matrix;
	private final Version version;
	private final MaskPattern pattern;
	private final ErrorCorrection correction;
	public QRCode(boolean[][] matrix, Version version, MaskPattern pattern, ErrorCorrection correction) {
		this.matrix = matrix;
		this.version = version;
		this.pattern = pattern;
		this.correction = correction;
	}

	public Version version() {
		return this.version;
	}

	public boolean[][] data() {
		return this.matrix;
	}

	public MaskPattern maskPattern() {
		return this.pattern;
	}

	public ErrorCorrection errorCorrection() {
		return this.correction;
	}

	public String matrixToString() {
		StringBuilder sb = new StringBuilder();
		char black = (char) 0x2588;
		char white = (char) 0x2591;

		for (int i = 0; i<matrix.length; i++){
			for (int j = 0; j < matrix[i].length; j++){
				char print = matrix[i][j] ? black : white;
				sb.append(print).append(print);
			}
			sb.append('\n');
		}
		return sb.toString();
	}
	public static QRCode createValidatedFromBooleans(boolean[][] data) throws InvalidQRCodeException {

		//1. Größe überprüfen
		int size = data.length;
		if(size < 21 || (size - 21)%4 != 0){
			throw new InvalidQRCodeException("Ungültige Matrix Größe");
		}
		if(size == 0 || data[0].length != size){
			throw new InvalidQRCodeException("Matrix muss quadratisch sein");
		}
		int versNr = (size -17)/4;
		Version version = Version.fromNumber(versNr);

		//2. Version Validierung (ab 6)
		if (versNr > 6){
			//untere Left Bits
			int blVersBits = 0;
			for (int i = 5; i>= 0; i--){
				for (int j = size - 9; j >= size -11; j--){
					blVersBits = (blVersBits << 1) | (data[j][i] ? 1 : 0);
				}
			}
			//obere Rechts Bits
			int trVersBits = 0;
			for (int j = 5; j >= 0; j--){
				for (int i = size - 9; i>= size - 11; i--){
					trVersBits = (trVersBits << 1) | (data[j][i] ? 1 : 0);
				}
			}
			Version v1 = VersionInformation.fromBits(blVersBits);
			Version v2 = VersionInformation.fromBits(trVersBits);

			//Validierung
			if ((v1 == null || v1.number() != versNr) && (v2 == null || v2.number() != versNr)){
				throw new InvalidQRCodeException("Version mismatch oder korrupte Version");
			}
		}

		//3. Format Info Validierung

		int f1 = 0;
		int[][] coords1 = {{8,0},{8,1},{8,2},{8,3},{8,4},{8,5},{8,7},{8,8},{7,8},{5,8},{4,8},{3,8},{2,8},{1,8},{0,8}};
		for (int[] c : coords1) f1 = (f1 << 1) | (data[c[0]][c[1]] ? 1 : 0);
		int f2 = 0;
		for (int i = 0; i < 7; i++) f2 = (f2 << 1) | (data[size - 1 - i][8] ? 1 : 0); // Vertikal
		for (int i = 0; i < 8; i++) f2 = (f2 << 1) | (data[8][size - 8 + i] ? 1 : 0); // Horizontal

		FormatInformation info1 = FormatInformation.fromBits(f1);
		FormatInformation info2 = FormatInformation.fromBits(f2);
		FormatInformation validInfo = (info1 != null) ? info1:info2;

		if (validInfo == null){
			throw new InvalidQRCodeException("Ungültige Format Information");
		}
		return new QRCode(data,version,validInfo.maskPattern(),validInfo.errorCorrection());

	}
}

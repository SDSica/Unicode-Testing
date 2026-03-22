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

		//1. Größe und Versionscheck
		int height = data.length;
		if (height == 0 || data[0].length != height){
			throw new InvalidQRCodeException("Matrix ist nicht quadratisch");
		}
		int versNr = (height - 17) / 4;
		if (versNr < 1 || versNr > 40){
			throw new InvalidQRCodeException("Matrix hat invalide Größe");
		}
		Version version = Version.fromNumber(versNr);

		//Check ob Version > 6
		if(version.number() > 6){
			int bitsBL = extractVersionBitsBottomLeft(data);
			int bitsTR = extractVersionBitsTopRight(data);

			Version v1 = VersionInformation.fromBits(bitsBL);
			Version v2 = VersionInformation.fromBits(bitsTR);

			boolean v1valid = (v1 != null && v1.number() == version.number());
			boolean v2valid = (v2 != null && v2.number() == version.number());

			if(!v1valid && !v2valid){
				throw new InvalidQRCodeException("Version Information ist invalid oder matrix mismatch");
			}
		}

		int formatBits = extractFormatBits(data);
		FormatInformation formatInfo =FormatInformation.fromBits(formatBits);

		if(formatInfo == null){
			throw new InvalidQRCodeException("Format nicht dekodierbar");

		}
		return new QRCode(data,version,formatInfo.maskPattern(),formatInfo.errorCorrection());
	}
	private static int extractVersionBitsBottomLeft(boolean[][] data) {
		int bits = 0;
		int size = data.length;
		for (int i = 5; i >= 0; i--) {
			for (int j = size - 9; j >= size - 11; j--) {
				bits <<= 1;
				if (data[j][i]) {
					bits |= 1;
				}
			}
		}
		return bits;
	}

	private static int extractFormatBits1(boolean[][] data) {
		int bits = 0;

		int[][] coords = {
				{8, 0}, {8, 1}, {8, 2}, {8, 3}, {8, 4}, {8, 5}, {8, 7}, {8, 8},
				{7, 8}, {5, 8}, {4, 8}, {3, 8}, {2, 8}, {1, 8}, {0, 8}
		};

		for (int[] pair : coords) {
			bits <<= 1;
			if (data[pair[0]][pair[1]]) {
				bits |= 1;
			}
		}
		return bits;
	}
	private static int extractFormatBits2(boolean[][] data) {
		int bits = 0;
		int size = data.length;

		for (int i = 0; i < 7; i++) {
			bits <<= 1;
			if (data[size - 1 - i][8]) {
				bits |= 1;
			}
		}
		for (int i = 0; i < 8; i++) {
			bits <<= 1;
			if (data[8][size - 8 + i]) {
				bits |= 1;
			}
		}

		return bits;
	}
}

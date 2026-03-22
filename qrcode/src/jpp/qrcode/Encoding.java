package jpp.qrcode;

public enum Encoding {
	NUMERIC(0b1), ALPHANUMERIC(0b10), BYTE(0b100), KANJI(0b1000), ECI(0b111), INVALID(-1);

	private final int bitVal;
	Encoding(int bitVal) {
		this.bitVal = bitVal;
	}

	public static Encoding fromBits(int i) {
		for (Encoding e : Encoding.values()){
			if (e.bitVal == i){
				return e;
			}
		}
		return INVALID;
	}

	public int bits() {
		return this.bitVal;
	}
}
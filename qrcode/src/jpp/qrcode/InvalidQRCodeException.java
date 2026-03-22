package jpp.qrcode;

public class InvalidQRCodeException extends QRCodeException {
    public InvalidQRCodeException(){
        super();
    }
    public InvalidQRCodeException(String message) {
        super(message);
    }

    public InvalidQRCodeException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidQRCodeException(Throwable cause) {
        super(cause);
    }
}

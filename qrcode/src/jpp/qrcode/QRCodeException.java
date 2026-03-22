package jpp.qrcode;

public class QRCodeException extends RuntimeException {
    public QRCodeException(){
        super();

    }

    public static QRCodeException fromMessage(String message){
        return new QRCodeException(message);
    }

    public QRCodeException(String message){
        super(message);
    }

    public QRCodeException(String message, Throwable cause){
        super(message,cause);
    }
    public QRCodeException(Throwable cause){
        super(cause);
    }
}

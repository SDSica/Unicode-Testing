import jpp.qrcode.ErrorCorrection;
import jpp.qrcode.ErrorCorrectionInformation;
import jpp.qrcode.InvalidQRCodeException;
import jpp.qrcode.Version;

import java.util.Collections;
public class Main {
    public static void main(String [] args ){
        System.out.println("Test");
        System.out.println(Version.forDataBytesCount(60,ErrorCorrection.LOW));
        //System.out.println(ErrorCorrectionInformation());


    }

    public void encode (String data, ErrorCorrection level){
        try{
            Version v = Version.forDataBytesCount(data.length(),level);
            if (v== null){
                throw new InvalidQRCodeException("Too long for any QR version");

            }

        }catch (Exception e){
            throw new InvalidQRCodeException("Failed");
        }
    }
}

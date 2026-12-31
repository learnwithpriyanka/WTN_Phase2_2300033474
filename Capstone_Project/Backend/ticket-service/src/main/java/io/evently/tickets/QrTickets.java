package io.evently.tickets;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.stereotype.Component;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.*;

@Component
public class QrTickets {
    private final SecureRandom random=new SecureRandom();
    public String newCode() { byte[] bytes=new byte[24];random.nextBytes(bytes);return HexFormat.of().formatHex(bytes); }
    public String image(String code) {
        try {
            var matrix=new QRCodeWriter().encode("EVENTLY:"+code,BarcodeFormat.QR_CODE,320,320,Map.of(EncodeHintType.MARGIN,2));
            var output=new ByteArrayOutputStream(); MatrixToImageWriter.writeToStream(matrix,"PNG",output);
            return "data:image/png;base64,"+Base64.getEncoder().encodeToString(output.toByteArray());
        } catch(Exception e) { throw new IllegalStateException("QR pass could not be rendered",e); }
    }
}

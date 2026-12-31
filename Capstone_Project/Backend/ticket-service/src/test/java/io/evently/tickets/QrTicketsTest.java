package io.evently.tickets;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class QrTicketsTest {
    private final QrTickets qr=new QrTickets();
    @Test void generatesDistinctBearerCodes() { var codes=new HashSet<String>();for(int i=0;i<100;i++) { String code=qr.newCode();assertTrue(code.matches("[a-f0-9]{48}"));assertTrue(codes.add(code)); } }
    @Test void rendersScannableQrEntryPass() throws Exception {
        String code=qr.newCode();String image=qr.image(code);assertTrue(image.startsWith("data:image/png;base64,"));
        var pixels=ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(image.substring(image.indexOf(',')+1))));
        var result=new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(pixels))));
        assertEquals("EVENTLY:"+code,result.getText());assertEquals(320,pixels.getWidth());
    }
}

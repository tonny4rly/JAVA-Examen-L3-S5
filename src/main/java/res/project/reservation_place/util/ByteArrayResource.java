package res.project.reservation_place.util;

import org.springframework.core.io.AbstractResource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

public class ByteArrayResource extends AbstractResource {
    
    private final byte[] byteArray;
    private final String description;
    
    public ByteArrayResource(byte[] byteArray, String description) {
        this.byteArray = byteArray;
        this.description = description;
    }
    
    @Override
    public boolean exists() {
        return true;
    }
    
    @Override
    public InputStream getInputStream() {
        return new ByteArrayInputStream(byteArray);
    }
    
    @Override
    public String getDescription() {
        return description;
    }
}
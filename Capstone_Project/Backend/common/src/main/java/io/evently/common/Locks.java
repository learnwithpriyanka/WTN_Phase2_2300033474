package io.evently.common;

import org.springframework.stereotype.Component;

@Component
public class Locks {
    private final Object[] stripes=new Object[256];
    public Locks() { java.util.Arrays.setAll(stripes,i->new Object()); }
    public Object forKey(String key) { return stripes[Math.floorMod(key.hashCode(),stripes.length)]; }
}

package org.nova.html.chartJs_3_4;

import org.nova.json.ObjectMap;

public class DataPoint extends ObjectMap
{
    public DataPoint(double x, double y)
    {
        put("x", x);
        put("y", y);
    }
    
    public DataPoint(String x, double y)
    {
        put("x", x);
        put("y", y);
    }
    
    public DataPoint setKeyValue(String key,Object value)
    {
        put(key, value);
        return this;
    }
    
    
}

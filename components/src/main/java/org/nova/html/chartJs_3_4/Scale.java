package org.nova.html.chartJs_3_4;

public class Scale
{
    ScaleType type;
    Position position;
    double min;
    double max; 
    
    public Scale()
    {
    }
    
    public Scale min(double min)
    {
        this.min=min;
        return this;
    }
    
    public Scale max(double max)
    {
        this.max=max;
        return this;
    }
    
    public Scale type(ScaleType type)
    {
        this.type=type;
        return this;
    }
    
    public Scale position(Position position)
    {
        this.position=position;
        return this;
    }
    
}

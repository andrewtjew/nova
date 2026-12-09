package org.nova.html.chartJs_3_4;

public enum Position
{
    right("right"), 
    left("left"), 
    top("top"),
    bottom("bottom"),
    center("center"),
    
    ;

    private String value;

    Position(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

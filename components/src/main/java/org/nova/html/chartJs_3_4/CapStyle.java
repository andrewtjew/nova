package org.nova.html.chartJs_3_4;

public enum CapStyle
{
    butt("butt"), 
    round("round"), 
    square("square");

    private String value;

    CapStyle(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

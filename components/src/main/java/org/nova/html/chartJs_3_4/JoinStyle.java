package org.nova.html.chartJs_3_4;

public enum JoinStyle
{
    round("round"), 
    bevel("bevel"), 
    miter("miter");

    private String value;

    JoinStyle(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

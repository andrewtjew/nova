package org.nova.html.chartJs_3_4;

public enum CubicInterpolationMode
{
    default_("default"), 
    monotone("monotone"),
    ; 

    private String value;

    CubicInterpolationMode(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

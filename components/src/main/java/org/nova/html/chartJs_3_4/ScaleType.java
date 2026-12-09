package org.nova.html.chartJs_3_4;

public enum ScaleType
{
    linear("linear"), 
    logarithmic("logarithmic"), 
    category("category"),
//    time("time"),
//    timeseries("timeseries"),
    radialLinear("radialLinear"),
    
    ;

    private String value;

    ScaleType(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

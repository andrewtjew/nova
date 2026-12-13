package org.nova.html.chartJs_3_4;

public enum ChartType
{
    BAR("bar"), 
    LINE("line"), 
    PIE("pie"), 
    DOUGHNUT("doughnut"), 
    POLAR_AREA("polarArea"), 
    RADAR("radar"), 
    BUBBLE("bubble"), 
    SCATTER("scatter");

    private String value;

    ChartType(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

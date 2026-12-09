package org.nova.html.chartJs_3_4;

public enum PointStyle
{

    circle("circle"),
    cross("cross"),
    crossRot("crossRot"),
    dash("dash"),
    line("line"),
    rect("rect"),
    rectRounded("rectRounded"),
    rectRot("rectRot"),
    star("star"),
    triangle("triangle")
    
    ;

    private String value;

    PointStyle(String value)
    {
        this.value = value;
    }

    public String toString()
    {
        return this.value;
    }
}

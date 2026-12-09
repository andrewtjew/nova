package org.nova.html.chartJs_3_4;

import org.nova.html.elements.Composer;
import org.nova.html.ext.Script;
import org.nova.html.properties.Color_;
import org.nova.html.tags.canvas;
import org.nova.html.tags.script;
import org.nova.json.ObjectMapper;

public class ScatterChart extends Chart
{
    final private Dataset dataset;
    public ScatterChart()
    {
        this.content.type="line";
        this.content.data.datasets=new Dataset[1];
        this.content.data.datasets[0]=new Dataset();
        this.dataset=this.content.data.datasets[0];
    }

    public ScatterChart labels(double ... labels)
    {
        this.content.data.labels=labels;
        return this;
    }
    
    public ScatterChart data(Point[] data)
    {
        dataset.data=data;
        return this;
    }

    public ScatterChart data(double[] data)
    {
        dataset.data=data;
        return this;
    }
    public ScatterChart backgroundColor(String color)
    {
        dataset.backgroundColor=color;
        return this;
    }

    public ScatterChart backgroundColor(Color_ color)
    {
        dataset.backgroundColor=color.toString();
        return this;
    }
    
    public ScatterChart borderCapStyle(CapStyle capStyle)
    {
        dataset.borderCapStyle=capStyle;
        return this;
    }
    
    public ScatterChart borderColor(String color)
    {
        dataset.borderColor=color;
        return this;
    }

    public ScatterChart borderColor(Color_ color)
    {
        dataset.borderColor=color.toString();
        return this;
    }
    
    public ScatterChart borderDash(double[] dash)
    {
        dataset.borderDash=dash;
        return this;
    } 
    
    public ScatterChart borderJoinStyle(JoinStyle joinStyle)
    {
        dataset.borderJoinStyle=joinStyle;
        return this;
    }

    public ScatterChart borderWidth(Double width)
    {
        dataset.borderWidth=width;
        return this;
    }

    public ScatterChart clip(Boolean clip)
    {
        dataset.clip=clip;
        return this;
    }

    public ScatterChart clip(Double clip)
    {
        dataset.clip=clip;
        return this;
    }
    
    public ScatterChart cubicInterpolationMode(CubicInterpolationMode cubicInterpolationMode)
    {
        dataset.cubicInterpolationMode=cubicInterpolationMode;
        return this;
    }
    
    public ScatterChart drawActiveElementsOnTop(Boolean drawActiveElementsOnTop)
    {
        dataset.drawActiveElementsOnTop=drawActiveElementsOnTop;
        return this;
    }
    
    public ScatterChart fill(Boolean fill)
    {
        dataset.fill=fill;
        return this;
    }
    
    public ScatterChart fill(String fill)
    {
        dataset.fill=fill;
        return this;
    }
    
    public ScatterChart hoverBackgroundColor(String color)
    {
        dataset.hoverBackgroundColor=color;
        return this;
    }
    public ScatterChart hoverBackgroundColor(Color_ color)
    {
        dataset.hoverBackgroundColor=color.toString();
        return this;
    }
    
    public ScatterChart hoverBorderCapStyle(CapStyle capStyle)
    {
        dataset.hoverBorderCapStyle=capStyle;
        return this;
    }
    
    public ScatterChart hoverBorderColor(String color)
    {
        dataset.hoverBorderColor=color;
        return this;
    }
    
    public ScatterChart hoverBorderColor(Color_ color)
    {
        dataset.hoverBorderColor=color.toString();
        return this;
    }
    
    public ScatterChart hoverBorderDash(Double[] dash)
    {
        dataset.hoverBorderDash=dash;
        return this;
    }
    public ScatterChart hoverBorderDashOffset(Double offset)
    {
        dataset.hoverBorderDashOffset=offset;
        return this;
    }
    public ScatterChart hoverBorderJoinStyle(JoinStyle joinStyle)
    {
        dataset.hoverBorderJoinStyle=joinStyle;
        return this;
    }
    public ScatterChart hoverBorderWidth(Double width)
    {
        dataset.hoverBorderWidth=width;
        return this;
    }
    public ScatterChart indexAxis(String indexAxis)
    {
        dataset.indexAxis=indexAxis;
        return this;
    }
    public ScatterChart label(String label)
    {
        dataset.label=label;
        return this;
    }
    public ScatterChart order(Double order)
    {
        dataset.order=order;
        return this;
    }
    public ScatterChart pointBackgroundColor(String color)
    {
        dataset.pointBackgroundColor=color;
        return this;
    }
    public ScatterChart pointBackgroundColor(Color_ color)
    {
        dataset.pointBackgroundColor=color.toString();
        return this;
    }
    public ScatterChart pointBorderColor(String color)
    {
        dataset.pointBorderColor=color;
        return this;
    }
    public ScatterChart pointBorderColor(Color_ color)
    {
        dataset.pointBorderColor=color.toString();
        return this;
    }
    public ScatterChart pointBorderWidth(Double width)
    {
        dataset.pointBorderWidth=width;
        return this;
    }
    public ScatterChart pointHitRadius(Double radius)
    {
        dataset.pointHitRadius=radius;
        return this;
    }
    public ScatterChart pointHoverBackgroundColor(String color)
    {
        dataset.pointHoverBackgroundColor=color;
        return this;
    }
    public ScatterChart pointHoverBackgroundColor(Color_ color)
    {
        dataset.pointHoverBackgroundColor=color.toString();
        return this;
    }
    public ScatterChart pointHoverBorderColor(String color)
    {
        dataset.pointHoverBorderColor=color;
        return this;
    }
    public ScatterChart pointHoverBorderColor(Color_ color)
    {
        dataset.pointHoverBorderColor=color.toString();
        return this;
    }
    public ScatterChart pointHoverBorderWidth(Double width)
    {
        dataset.pointHoverBorderWidth=width;
        return this;
    }
    public ScatterChart pointHoverRadius(Double radius)
    {
        dataset.pointHoverRadius=radius;
        return this;
    }
    public ScatterChart pointRadius(Double radius)
    {
        dataset.pointRadius=radius;
        return this;
    }
    public ScatterChart pointRotation(Double rotation)
    {
        dataset.pointRotation=rotation;
        return this;
    }
    public ScatterChart pointStyle(String style)
    {
        dataset.pointStyle=style;
        return this;
    }
//    public LineChart segment(Object segment)
//    {
//        dataset.segment=segment;
//        return this;
//    }
    public ScatterChart showLine(Boolean showLine)
    {
        dataset.showLine=showLine;
        return this;
    }
    public ScatterChart spanGaps(Boolean spanGaps)
    {
        dataset.spanGaps=spanGaps;
        return this;
    }
    public ScatterChart spanGaps(Double spanGaps)
    {
        dataset.spanGaps=spanGaps;
        return this;
    }
    public ScatterChart stack(String stack)
    {
        dataset.stack=stack;
        return this;
    }
    public ScatterChart stepped(Boolean stepped)
    {
        dataset.stepped=stepped;
        return this;
    }   
    public ScatterChart stepped(String stepped)
    {
        dataset.stepped=stepped;
        return this;
    }
    public ScatterChart tension(Double tension)
    {
        dataset.tension=tension;
        return this;
    }
    public ScatterChart xAxisID(String xAxisID)
    {
        dataset.xAxisID=xAxisID;
        return this;
    }
    public ScatterChart yAxisID(String yAxisID)
    {
        dataset.yAxisID=yAxisID;
        return this;
    }
    
}
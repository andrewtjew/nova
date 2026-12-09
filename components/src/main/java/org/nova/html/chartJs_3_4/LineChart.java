package org.nova.html.chartJs_3_4;

import org.nova.html.elements.Composer;
import org.nova.html.ext.Script;
import org.nova.html.properties.Color_;
import org.nova.html.tags.canvas;
import org.nova.html.tags.script;
import org.nova.json.ObjectMapper;

public class LineChart extends Chart
{
    final private Dataset dataset;
    public LineChart()
    {
        this.content.type="line";
        this.content.data.datasets=new Dataset[1];
        this.content.data.datasets[0]=new Dataset();
        this.dataset=this.content.data.datasets[0];
    }

    public LineChart labels(String ... labels)
    {
        this.content.data.labels=labels;
        return this;
    }
    
    public LineChart data(Double[] data)
    {
        dataset.data=data;
        return this;
    }

    public LineChart data(double[] data)
    {
        dataset.data=data;
        return this;
    }
    public LineChart backgroundColor(String color)
    {
        dataset.backgroundColor=color;
        return this;
    }

    public LineChart backgroundColor(Color_ color)
    {
        dataset.backgroundColor=color.toString();
        return this;
    }
    
    public LineChart borderCapStyle(CapStyle capStyle)
    {
        dataset.borderCapStyle=capStyle;
        return this;
    }
    
    public LineChart borderColor(String color)
    {
        dataset.borderColor=color;
        return this;
    }

    public LineChart borderColor(Color_ color)
    {
        dataset.borderColor=color.toString();
        return this;
    }
    
    public LineChart borderDash(double[] dash)
    {
        dataset.borderDash=dash;
        return this;
    } 
    
    public LineChart borderJoinStyle(JoinStyle joinStyle)
    {
        dataset.borderJoinStyle=joinStyle;
        return this;
    }

    public LineChart borderWidth(Double width)
    {
        dataset.borderWidth=width;
        return this;
    }

    public LineChart clip(Boolean clip)
    {
        dataset.clip=clip;
        return this;
    }

    public LineChart clip(Double clip)
    {
        dataset.clip=clip;
        return this;
    }
    
    public LineChart cubicInterpolationMode(CubicInterpolationMode cubicInterpolationMode)
    {
        dataset.cubicInterpolationMode=cubicInterpolationMode;
        return this;
    }
    
    public LineChart drawActiveElementsOnTop(Boolean drawActiveElementsOnTop)
    {
        dataset.drawActiveElementsOnTop=drawActiveElementsOnTop;
        return this;
    }
    
    public LineChart fill(Boolean fill)
    {
        dataset.fill=fill;
        return this;
    }
    
    public LineChart fill(String fill)
    {
        dataset.fill=fill;
        return this;
    }
    
    public LineChart hoverBackgroundColor(String color)
    {
        dataset.hoverBackgroundColor=color;
        return this;
    }
    public LineChart hoverBackgroundColor(Color_ color)
    {
        dataset.hoverBackgroundColor=color.toString();
        return this;
    }
    
    public LineChart hoverBorderCapStyle(CapStyle capStyle)
    {
        dataset.hoverBorderCapStyle=capStyle;
        return this;
    }
    
    public LineChart hoverBorderColor(String color)
    {
        dataset.hoverBorderColor=color;
        return this;
    }
    
    public LineChart hoverBorderColor(Color_ color)
    {
        dataset.hoverBorderColor=color.toString();
        return this;
    }
    
    public LineChart hoverBorderDash(Double[] dash)
    {
        dataset.hoverBorderDash=dash;
        return this;
    }
    public LineChart hoverBorderDashOffset(Double offset)
    {
        dataset.hoverBorderDashOffset=offset;
        return this;
    }
    public LineChart hoverBorderJoinStyle(JoinStyle joinStyle)
    {
        dataset.hoverBorderJoinStyle=joinStyle;
        return this;
    }
    public LineChart hoverBorderWidth(Double width)
    {
        dataset.hoverBorderWidth=width;
        return this;
    }
    public LineChart indexAxis(String indexAxis)
    {
        dataset.indexAxis=indexAxis;
        return this;
    }
    public LineChart label(String label)
    {
        dataset.label=label;
        return this;
    }
    public LineChart order(Double order)
    {
        dataset.order=order;
        return this;
    }
    public LineChart pointBackgroundColor(String color)
    {
        dataset.pointBackgroundColor=color;
        return this;
    }
    public LineChart pointBackgroundColor(Color_ color)
    {
        dataset.pointBackgroundColor=color.toString();
        return this;
    }
    public LineChart pointBorderColor(String color)
    {
        dataset.pointBorderColor=color;
        return this;
    }
    public LineChart pointBorderColor(Color_ color)
    {
        dataset.pointBorderColor=color.toString();
        return this;
    }
    public LineChart pointBorderWidth(Double width)
    {
        dataset.pointBorderWidth=width;
        return this;
    }
    public LineChart pointHitRadius(Double radius)
    {
        dataset.pointHitRadius=radius;
        return this;
    }
    public LineChart pointHoverBackgroundColor(String color)
    {
        dataset.pointHoverBackgroundColor=color;
        return this;
    }
    public LineChart pointHoverBackgroundColor(Color_ color)
    {
        dataset.pointHoverBackgroundColor=color.toString();
        return this;
    }
    public LineChart pointHoverBorderColor(String color)
    {
        dataset.pointHoverBorderColor=color;
        return this;
    }
    public LineChart pointHoverBorderColor(Color_ color)
    {
        dataset.pointHoverBorderColor=color.toString();
        return this;
    }
    public LineChart pointHoverBorderWidth(Double width)
    {
        dataset.pointHoverBorderWidth=width;
        return this;
    }
    public LineChart pointHoverRadius(Double radius)
    {
        dataset.pointHoverRadius=radius;
        return this;
    }
    public LineChart pointRadius(Double radius)
    {
        dataset.pointRadius=radius;
        return this;
    }
    public LineChart pointRotation(Double rotation)
    {
        dataset.pointRotation=rotation;
        return this;
    }
    public LineChart pointStyle(String style)
    {
        dataset.pointStyle=style;
        return this;
    }
//    public LineChart segment(Object segment)
//    {
//        dataset.segment=segment;
//        return this;
//    }
    public LineChart showLine(Boolean showLine)
    {
        dataset.showLine=showLine;
        return this;
    }
    public LineChart spanGaps(Boolean spanGaps)
    {
        dataset.spanGaps=spanGaps;
        return this;
    }
    public LineChart spanGaps(Double spanGaps)
    {
        dataset.spanGaps=spanGaps;
        return this;
    }
    public LineChart stack(String stack)
    {
        dataset.stack=stack;
        return this;
    }
    public LineChart stepped(Boolean stepped)
    {
        dataset.stepped=stepped;
        return this;
    }   
    public LineChart stepped(String stepped)
    {
        dataset.stepped=stepped;
        return this;
    }
    public LineChart tension(Double tension)
    {
        dataset.tension=tension;
        return this;
    }
    public LineChart xAxisID(String xAxisID)
    {
        dataset.xAxisID=xAxisID;
        return this;
    }
    public LineChart yAxisID(String yAxisID)
    {
        dataset.yAxisID=yAxisID;
        return this;
    }
    
}
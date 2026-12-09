package org.nova.html.chartJs_3_4;

import org.nova.html.elements.Composer;
import org.nova.html.ext.Script;
import org.nova.html.properties.Color_;
import org.nova.html.tags.canvas;
import org.nova.html.tags.script;
import org.nova.json.ObjectMapper;

public class BarChart extends Chart
{
    final private Dataset dataset;
    public BarChart()
    {
        this.content.type="bar";
        this.content.data.datasets=new Dataset[1];
        this.content.data.datasets[0]=new Dataset();
        this.dataset=this.content.data.datasets[0];
    }

    public BarChart labels(String ... labels)
    {
        this.content.data.labels=labels;
        return this;
    }
    
    public BarChart data(Double[] data)
    {
        dataset.data=data;
        return this;
    }

    public BarChart data(double[] data)
    {
        dataset.data=data;
        return this;
    }
    public BarChart backgroundColor(String color)
    {
        dataset.backgroundColor=color;
        return this;
    }

    public BarChart backgroundColor(Color_ color)
    {
        dataset.backgroundColor=color.toString();
        return this;
    }
    
    public BarChart base(Double base)
    {
        dataset.base=base;
        return this;
    }
    
    public BarChart barPercentage(Double barPercentage)
    {
        dataset.barPercentage=barPercentage;
        return this;
    }
    
    public BarChart barThickness(Double barThickness)
    {
        dataset.barThickness=barThickness;
        return this;
    }
    
    public BarChart borderColor(String color)
    {
        dataset.borderColor=color;
        return this;
    }

    public BarChart borderColor(Color_ color)
    {
        dataset.borderColor=color.toString();
        return this;
    }
    
    public BarChart borderDash(double[] dash)
    {
        dataset.borderDash=dash;
        return this;
    } 
    
    public BarChart borderJoinStyle(JoinStyle joinStyle)
    {
        dataset.borderJoinStyle=joinStyle;
        return this;
    }

    public BarChart borderSkipped(String borderSkipped)
    {
        dataset.borderSkipped=borderSkipped;
        return this;
    }
    
    public BarChart borderSkipped(Boolean borderSkipped)
    {
        dataset.borderSkipped=borderSkipped;
        return this;
    }
    
    public BarChart borderRadius(Double borderRadius)
    {
        dataset.borderRadius=borderRadius;
        return this;
    }
    
    public BarChart borderWidth(Double width)
    {
        dataset.borderWidth=width;
        return this;
    }

    public BarChart clip(Boolean clip)
    {
        dataset.clip=clip;
        return this;
    }

    public BarChart clip(Double clip)
    {
        dataset.clip=clip;
        return this;
    }
    
    public BarChart grouped(Boolean grouped)
    {
        dataset.grouped=grouped;
        return this;
    }
    
    public BarChart hoverBackgroundColor(String color)
    {
        dataset.hoverBackgroundColor=color;
        return this;
    }
    public BarChart hoverBackgroundColor(Color_ color)
    {
        dataset.hoverBackgroundColor=color.toString();
        return this;
    }
    
    public BarChart hoverBorderColor(String color)
    {
        dataset.hoverBorderColor=color;
        return this;
    }
    
    public BarChart hoverBorderColor(Color_ color)
    {
        dataset.hoverBorderColor=color.toString();
        return this;
    }
    
    public BarChart hoverBorderWidth(Double width)
    {
        dataset.hoverBorderWidth=width;
        return this;
    }
    
    public BarChart hoverBorderRadius(Double radius)
    {
        dataset.hoverBorderRadius=radius;
        return this;
    }
    
    public BarChart indexAxis(String indexAxis)
    {
        dataset.indexAxis=indexAxis;
        return this;
    }

    public BarChart inflateAmount(Double inflateAmount)
    {
        dataset.inflateAmount=inflateAmount;
        return this;
    }
    
    public BarChart inflateAmount_auto()
    {
        dataset.inflateAmount="auto";
        return this;
    }

    public BarChart label(String label)
    {
        dataset.label=label;
        return this;
    }
    public BarChart maxBarThickness(Double maxBarThickness)
    {
        dataset.maxBarThickness=maxBarThickness;
        return this;
    }
    
    public BarChart minBarLength(Double minBarLength)
    {
        dataset.minBarLength=minBarLength;
        return this;
    }
    
    public BarChart order(Double order)
    {
        dataset.order=order;
        return this;
    }
    public BarChart pointStyle(String style)
    {
        dataset.pointStyle=style;
        return this;
    }
    
    public BarChart skipNull(Boolean skipNull)
    {
        dataset.skipNull=skipNull;
        return this;
    }
    
    public BarChart stack(String stack)
    {
        dataset.stack=stack;
        return this;
    }
    public BarChart xAxisID(String xAxisID)
    {
        dataset.xAxisID=xAxisID;
        return this;
    }
    public BarChart yAxisID(String yAxisID)
    {
        dataset.yAxisID=yAxisID;
        return this;
    }
    
}
package org.nova.html.chartJs_3_4;

import org.nova.html.properties.Color_;

public class Dataset
{
    Object data;
    String backgroundColor;
    Double base;
    Double barPercentage;
    Double barThickness;
    CapStyle borderCapStyle;
    String borderColor;
    double borderDash[];
    JoinStyle borderJoinStyle;
    Object borderSkipped;
    Double borderRadius;
    Double borderWidth;
    
    Object clip;
    CubicInterpolationMode cubicInterpolationMode;
    Boolean drawActiveElementsOnTop;
    Object fill;
    Boolean grouped;
    String hoverBackgroundColor;
    CapStyle hoverBorderCapStyle;
    String hoverBorderColor;
    Double hoverBorderDash[];
    Double hoverBorderDashOffset;
    JoinStyle hoverBorderJoinStyle;
    Double hoverBorderWidth;
    Double hoverBorderRadius;
    String indexAxis;
    Object inflateAmount;
    String label;
    Double maxBarThickness;
    Double minBarLength;
    Double order;
    String pointBackgroundColor;
    String pointBorderColor;
    Double pointBorderWidth;
    String pointHoverBackgroundColor;
    String pointHoverBorderColor;
    Double pointHitRadius;
    Double pointHoverBorderWidth;
    Double pointHoverRadius;
    Double pointRadius;
    Double pointRotation;
    String pointStyle;
    Object segment;
    Boolean skipNull;
    Boolean showLine;
    Object spanGaps;
    String stack;
    Object stepped;
    Double tension;
    String xAxisID;
    String yAxisID;
    
    public Dataset data(DataPoint[] data)
    {
        this.data=data;
        return this;
    }

    public Dataset data(Double[] data)
    {
        this.data=data;
        return this;
    }

    public Dataset data(double[] data)
    {
        this.data=data;
        return this;
    }
    public Dataset data(long[] data)
    {
        this.data=data;
        return this;
    }
    public Dataset backgroundColor(String color)
    {
        this.backgroundColor=color;
        return this;
    }

    public Dataset backgroundColor(Color_ color)
    {
        this.backgroundColor=color.toString();
        return this;
    }
    
    public Dataset borderCapStyle(CapStyle capStyle)
    {
        this.borderCapStyle=capStyle;
        return this;
    }
    
    public Dataset borderColor(String color)
    {
        this.borderColor=color;
        return this;
    }

    public Dataset borderColor(Color_ color)
    {
        this.borderColor=color.toString();
        return this;
    }
    
    public Dataset borderDash(double[] dash)
    {
        this.borderDash=dash;
        return this;
    } 
    
    public Dataset borderJoinStyle(JoinStyle joinStyle)
    {
        this.borderJoinStyle=joinStyle;
        return this;
    }

    public Dataset borderWidth(Double width)
    {
        this.borderWidth=width;
        return this;
    }

    public Dataset clip(Boolean clip)
    {
        this.clip=clip;
        return this;
    }

    public Dataset clip(Double clip)
    {
        this.clip=clip;
        return this;
    }
    
    public Dataset cubicInterpolationMode(CubicInterpolationMode cubicInterpolationMode)
    {
        this.cubicInterpolationMode=cubicInterpolationMode;
        return this;
    }
    
    public Dataset drawActiveElementsOnTop(Boolean drawActiveElementsOnTop)
    {
        this.drawActiveElementsOnTop=drawActiveElementsOnTop;
        return this;
    }
    
    public Dataset fill(Boolean fill)
    {
        this.fill=fill;
        return this;
    }
    
    public Dataset fill(String fill)
    {
        this.fill=fill;
        return this;
    }
    
    public Dataset hoverBackgroundColor(String color)
    {
        this.hoverBackgroundColor=color;
        return this;
    }
    public Dataset hoverBackgroundColor(Color_ color)
    {
        this.hoverBackgroundColor=color.toString();
        return this;
    }
    
    public Dataset hoverBorderCapStyle(CapStyle capStyle)
    {
        this.hoverBorderCapStyle=capStyle;
        return this;
    }
    
    public Dataset hoverBorderColor(String color)
    {
        this.hoverBorderColor=color;
        return this;
    }
    
    public Dataset hoverBorderColor(Color_ color)
    {
        this.hoverBorderColor=color.toString();
        return this;
    }
    
    public Dataset hoverBorderDash(Double[] dash)
    {
        this.hoverBorderDash=dash;
        return this;
    }
    public Dataset hoverBorderDashOffset(Double offset)
    {
        this.hoverBorderDashOffset=offset;
        return this;
    }
    public Dataset hoverBorderJoinStyle(JoinStyle joinStyle)
    {
        this.hoverBorderJoinStyle=joinStyle;
        return this;
    }
    public Dataset hoverBorderWidth(Double width)
    {
        this.hoverBorderWidth=width;
        return this;
    }
    public Dataset indexAxis(String indexAxis)
    {
        this.indexAxis=indexAxis;
        return this;
    }
    public Dataset label(String label)
    {
        this.label=label;
        return this;
    }
    public Dataset order(Double order)
    {
        this.order=order;
        return this;
    }
    public Dataset pointBackgroundColor(String color)
    {
        this.pointBackgroundColor=color;
        return this;
    }
    public Dataset pointBackgroundColor(Color_ color)
    {
        this.pointBackgroundColor=color.toString();
        return this;
    }
    public Dataset pointBorderColor(String color)
    {
        this.pointBorderColor=color;
        return this;
    }
    public Dataset pointBorderColor(Color_ color)
    {
        this.pointBorderColor=color.toString();
        return this;
    }
    public Dataset pointBorderWidth(Double width)
    {
        this.pointBorderWidth=width;
        return this;
    }
    public Dataset pointHitRadius(Double radius)
    {
        this.pointHitRadius=radius;
        return this;
    }
    public Dataset pointHoverBackgroundColor(String color)
    {
        this.pointHoverBackgroundColor=color;
        return this;
    }
    public Dataset pointHoverBackgroundColor(Color_ color)
    {
        this.pointHoverBackgroundColor=color.toString();
        return this;
    }
    public Dataset pointHoverBorderColor(String color)
    {
        this.pointHoverBorderColor=color;
        return this;
    }
    public Dataset pointHoverBorderColor(Color_ color)
    {
        this.pointHoverBorderColor=color.toString();
        return this;
    }
    public Dataset pointHoverBorderWidth(Double width)
    {
        this.pointHoverBorderWidth=width;
        return this;
    }
    public Dataset pointHoverRadius(Double radius)
    {
        this.pointHoverRadius=radius;
        return this;
    }
    public Dataset pointRadius(Double radius)
    {
        this.pointRadius=radius;
        return this;
    }
    public Dataset pointRotation(Double rotation)
    {
        this.pointRotation=rotation;
        return this;
    }
    public Dataset pointStyle(String style)
    {
        this.pointStyle=style;
        return this;
    }
//    public Dataset segment(Object segment)
//    {
//        this.segment=segment;
//        return this;
//    }
    public Dataset showLine(Boolean showLine)
    {
        this.showLine=showLine;
        return this;
    }
    public Dataset spanGaps(Boolean spanGaps)
    {
        this.spanGaps=spanGaps;
        return this;
    }
    public Dataset spanGaps(Double spanGaps)
    {
        this.spanGaps=spanGaps;
        return this;
    }
    public Dataset stack(String stack)
    {
        this.stack=stack;
        return this;
    }
    public Dataset stepped(Boolean stepped)
    {
        this.stepped=stepped;
        return this;
    }   
    public Dataset stepped(String stepped)
    {
        this.stepped=stepped;
        return this;
    }
    public Dataset tension(Double tension)
    {
        this.tension=tension;
        return this;
    }
    public Dataset xAxisID(String xAxisID)
    {
        this.xAxisID=xAxisID;
        return this;
    }
    public Dataset yAxisID(String yAxisID)
    {
        this.yAxisID=yAxisID;
        return this;
    }

    public Dataset base(Double base)
    {
        this.base=base;
        return this;
    }
    
    public Dataset barPercentage(Double barPercentage)
    {
        this.barPercentage=barPercentage;
        return this;
    }
    
    public Dataset barThickness(Double barThickness)
    {
        this.barThickness=barThickness;
        return this;
    }

    public Dataset borderSkipped(String borderSkipped)
    {
        this.borderSkipped=borderSkipped;
        return this;
    }
    
    public Dataset borderSkipped(Boolean borderSkipped)
    {
        this.borderSkipped=borderSkipped;
        return this;
    }
    
    public Dataset borderRadius(Double borderRadius)
    {
        this.borderRadius=borderRadius;
        return this;
    }
    
    public Dataset grouped(Boolean grouped)
    {
        this.grouped=grouped;
        return this;
    }
    
    public Dataset hoverBorderRadius(Double radius)
    {
        this.hoverBorderRadius=radius;
        return this;
    }

    public Dataset inflateAmount(Double inflateAmount)
    {
        this.inflateAmount=inflateAmount;
        return this;
    }
    
    public Dataset inflateAmount_auto()
    {
        this.inflateAmount="auto";
        return this;
    }

    public Dataset maxBarThickness(Double maxBarThickness)
    {
        this.maxBarThickness=maxBarThickness;
        return this;
    }
    
    public Dataset minBarLength(Double minBarLength)
    {
        this.minBarLength=minBarLength;
        return this;
    }
    
    public Dataset skipNull(Boolean skipNull)
    {
        this.skipNull=skipNull;
        return this;
    }
//    public LineChart segment(Object segment)
//    {
//        this.segment=segment;
//        return this;
//    }
    
}
//package org.nova.html.chartJs_3_4;
//
//import org.nova.html.chartJs_3_4.Chart.Data;
//import org.nova.html.elements.Composer;
//import org.nova.html.ext.Script;
//import org.nova.html.properties.Color_;
//import org.nova.html.tags.canvas;
//import org.nova.html.tags.script;
//import org.nova.json.ObjectMapper;
//
//public class BarChart extends Chart
//{
//    final private Dataset dataset;
//    public BarChart(String id,Options options)
//    {
//        super(id,options);
//        this.content.type="bar";
//        this.content.data=new Data();
//        this.content.data.datasets=new Dataset[1];
//        this.content.data.datasets[0]=new Dataset();
//        this.dataset=this.content.data.datasets[0];
//    }
//    public BarChart(Options options)
//    {
//        this(null,options);
//    }
//
//    public BarChart labels(String ... labels)
//    {
//        this.content.data.labels=labels;
//        return this;
//    }
//    
//    public BarChart data(Double[] data)
//    {
//        dataset.data=data;
//        return this;
//    }
//
//    public BarChart data(double[] data)
//    {
//        dataset.data=data;
//        return this;
//    }
//    
//}
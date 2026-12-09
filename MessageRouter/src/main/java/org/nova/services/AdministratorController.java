package org.nova.services;

import java.time.format.DateTimeFormatter;

import org.nova.frameworks.OperatorPage;
import org.nova.frameworks.ServerOperatorPages.OperatorTable;
import org.nova.html.elements.Element;
import org.nova.html.elements.HtmlElementWriter;
import org.nova.html.ext.Page;
import org.nova.html.operator.MenuBar;
import org.nova.html.operator.NameValueList;
import org.nova.html.properties.Length_;
import org.nova.html.properties.Unit_;
import org.nova.html.remote.RemoteResponseWriter;
import org.nova.html.tags.a;
import org.nova.http.server.BrotliContentEncoder;
import org.nova.http.server.DeflaterContentEncoder;
import org.nova.http.server.GzipContentDecoder;
import org.nova.http.server.GzipContentEncoder;
import org.nova.http.server.HtmlContentWriter;
import org.nova.http.server.JSONContentReader;
import org.nova.http.server.JSONContentWriter;
import org.nova.http.server.annotations.ContentDecoders;
import org.nova.http.server.annotations.ContentEncoders;
import org.nova.http.server.annotations.ContentReaders;
import org.nova.http.server.annotations.ContentWriters;
import org.nova.http.server.annotations.Filters;
import org.nova.http.server.annotations.GET;
import org.nova.http.server.annotations.Path;
import org.nova.http.server.annotations.QueryParam;
import org.nova.tracing.Trace;
import org.nova.html.bootstrap.*;
import org.nova.html.chartJs_3_4.BarChart;
import org.nova.html.chartJs_3_4.Chart;
import org.nova.html.chartJs_3_4.ChartType;
import org.nova.html.chartJs_3_4.Dataset;
import org.nova.html.chartJs_3_4.LineChart;
import org.nova.html.chartJs_3_4.Point;
import org.nova.html.chartJs_3_4.Scale;
import org.nova.html.chartJs_3_4.ScaleType;
import org.nova.html.chartJs_3_4.ScatterChart;

@ContentWriters({HtmlElementWriter.class,RemoteResponseWriter.class,JSONContentWriter.class})
@ContentReaders({JSONContentReader.class})
@ContentEncoders({BrotliContentEncoder.class,DeflaterContentEncoder.class,GzipContentEncoder.class })
public class AdministratorController
{
    final private Service service;
    public AdministratorController(Service service) throws Exception
    {
        this.service=service;
    }
    @GET
    @Path("/test")
    public Element viewRouteMapcs(Trace parent) throws Throwable
    {
        var page=new BootStrapPage();
        page.head().addInner(Chart.SCRIPT);
        {
            var chart=new LineChart();
            chart.labels("Red","Blue","Yellow","Green","Purple","Orange");
            chart.data(new double[]{12,19,3,5,2,3});
            Item item=page.body().returnAddInner(new Item()).style("width:600px;height:400px;");
            item.addInner(chart);
        }
        {
            var chart=new ScatterChart();
            chart.labels(1,2,3,4,5,6);
            chart.data(new Point[]{new Point(1,12),new Point(2,19),new Point(1,3),new Point(4,5),new Point(5,2),new Point(6,3)});
            Item item=page.body().returnAddInner(new Item()).style("width:600px;height:400px;");
            item.addInner(chart);
        }
        {
            var chart=new BarChart();
            chart.labels("Red","Blue","Yellow","Green","Purple","Orange");
            chart.data(new double[]{12,19,3,5,2,3});
            chart.yAxisID("xAxis");
            
            Scale scale=new Scale();
            scale.type=ScaleType.logarithmic;
            
            chart.setScale("xAxis", scale);
            
            Item item=page.body().returnAddInner(new Item()).style("width:600px;height:400px;");
            item.addInner(chart);
        }
        
        return page;        
    }
}

package org.nova.services;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.nova.frameworks.OperatorPage;
import org.nova.frameworks.ServerOperatorPages.OperatorTable;
import org.nova.html.elements.Element;
import org.nova.html.elements.HtmlElementWriter;
import org.nova.html.enums.link_rel;
import org.nova.html.enums.target;
import org.nova.html.ext.HtmlUtils;
import org.nova.html.ext.LiteralHtml;
import org.nova.html.ext.Page;
import org.nova.html.ext.Script;
import org.nova.html.ext.Text;
import org.nova.html.operator.MenuBar;
import org.nova.html.operator.NameValueList;
import org.nova.html.properties.Length_;
import org.nova.html.properties.Unit_;
import org.nova.html.remote.Remote;
import org.nova.html.remote.RemoteElement;
import org.nova.html.remote.RemoteResponse;
import org.nova.html.remote.RemoteResponseWriter;
import org.nova.html.tags.a;
import org.nova.html.tags.link;
import org.nova.html.tags.script;
import org.nova.http.client.PathAndQuery;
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
import org.nova.http.server.annotations.POST;
import org.nova.http.server.annotations.Path;
import org.nova.http.server.annotations.PathAndQuerySecured;
import org.nova.http.server.annotations.QueryParam;
import org.nova.http.server.annotations.StateParam;
import org.nova.service.deviceSession.DeviceSession;
import org.nova.services.ServerMonitor.ServerKey;
import org.nova.tracing.Trace;
import org.nova.html.DataTables.DataTableOptions;
import org.nova.html.bootstrap.*;
import org.nova.html.bootstrap.classes.FontWeight;
import org.nova.html.bootstrap.classes.StyleColor;
import org.nova.html.bootstrap.classes.TextAlign;
import org.nova.html.bootstrap.ext.LeftRightHeader;
import org.nova.html.bootstrap.ext.DataTables.DataTable;
import org.nova.html.bootstrap.remote.RemoteItem;
import org.nova.html.chartJs_3_4.Chart;
import org.nova.html.chartJs_3_4.ChartType;
import org.nova.html.chartJs_3_4.Dataset;
import org.nova.html.chartJs_3_4.Options;
import org.nova.html.chartJs_3_4.DataPoint;
import org.nova.html.chartJs_3_4.Scale;
import org.nova.html.chartJs_3_4.Scale.DisplayFormats;
import org.nova.html.chartJs_3_4.Scale.Time;
import org.nova.html.chartJs_3_4.Scale.Title;
import org.nova.html.chartJs_3_4.ScaleType;

@ContentWriters({HtmlElementWriter.class,RemoteResponseWriter.class,JSONContentWriter.class})
@ContentReaders({JSONContentReader.class})
@ContentEncoders({BrotliContentEncoder.class,DeflaterContentEncoder.class,GzipContentEncoder.class })
@Filters({ControllerFilter.class})
//@PathAndQuerySecured(true)
public class AdministratorController
{
    final static String PATH="/$/admin";
    static class Page extends BootStrapPage
    {
        LeftRightHeader headerBar;
        Item content;
        public Page(String title) throws Throwable
        {
            super();
            head().addInner(new script().src("https://ajax.googleapis.com/ajax/libs/jquery/3.3.1/jquery.min.js"));
            head().addInner(new DataTable.PageBindings());
            head().addInner(new script().src("/resources/html/js/nova/nova-remote.js"));
            this.head().addInner(Chart.SCRIPT);
            this.head().addInner(Chart.SCRIPT_DATE_FNS);

            this.headerBar=this.body().returnAddInner(new LeftRightHeader());
            this.headerBar.py(2).px(2).bg(StyleColor.primary).text(StyleColor.light).fs(5);
            this.headerBar.addToLeft(new Text(title));
            this.headerBar.returnAddToRight(new LinkButton()).color(StyleColor.light).addInner("Servers").href(new PathAndQuery(PATH+"/servers/tables").toString());
            this.headerBar.returnAddToRight(new LinkButton()).color(StyleColor.light).addInner("Graphs").href(new PathAndQuery(PATH+"/servers/graphs").toString());
            
            
            this.content=this.body().returnAddInner(new Item()).px(2);
        }
        public Item content()
        {
            return this.content;
        }
    }
    
    
    final private Service service;
    final private ServerMonitor serverMonitor;
    public AdministratorController(Service service) throws Exception
    {
        this.service=service;
        this.serverMonitor=service.getServerMonitor();
    }

    @GET
    @Path("/test")
    @PathAndQuerySecured(false)
    public Element viewRouteMapcs(Trace parent) throws Throwable
    {
        Options options=new Options();
//        options.animation(false);
        var page=new Page("Test Charts");
        page.head().addInner(Chart.SCRIPT);
        {
            var chart=new Chart(ChartType.LINE,options);
            chart.labels("Red","Blue","Yellow","Green","Purple","Orange");
            
            Dataset dataset=new Dataset();
            dataset.label("My First Dataset");
            dataset.data(new double[]{12,19,3,5,2,3});
            chart.dataset(dataset);
            
            Item item=page.content().returnAddInner(new Item()).style("width:600px;height:400px;");
            item.addInner(chart);
        }
//        {
//            var chart=new ScatterChart(options);
//            chart.labels(1,2,3,4,5,6);
//            chart.data(new Point[]{new Point(1,12),new Point(2,19),new Point(1,3),new Point(4,5),new Point(5,2),new Point(6,3)});
//            Item item=page.content().returnAddInner(new Item()).style("width:600px;height:400px;");
//            item.addInner(chart);
//        }
//        {
//            var chart=new BarChart(options);
//            chart.labels("Red","Blue","Yellow","Green","Purple","Orange");
//            chart.data(new double[]{12,19,3,5,2,3});
//            chart.yAxisID("xAxis");
//            
//            Scale scale=new Scale();
//            scale.type=ScaleType.logarithmic;
//            
////            chart.setScale("xAxis", scale);
//            
//            Item item=page.content().returnAddInner(new Item()).style("width:600px;height:400px;");
//            item.addInner(chart);
//        }
        
        return page;        
    }
    
    @GET
    @Path("/")
    @PathAndQuerySecured(false)
    public Element root(Trace parent) throws Throwable
    {
        var page=new Page("Server Monitor");
        return page;
    }
    
    static double toPercentage(long amount,long total)
    {
        return amount*100.0/total;
    }

    static double toPercentage(double amount)
    {
        return amount*100;
    }

    static String toPercentageString(long amount,long total)
    {
        double percentage=amount*100.0/total;
        return String.format("%.2f%%",percentage);
    }

    static String format(double value)
    {
        return String.format("%.2f%%",value);
    }
    
    
    
    
    public static double adjustLoad(ServerStatus status,double hyperThreadingFactor)
    {
        double efficiency=(status.logicalProcessors-status.physicalProcessors)*hyperThreadingFactor+status.physicalProcessors;
        return status.load*status.logicalProcessors/efficiency;
    }
    
    static class ServerTable extends DataTable
    {
        public ServerTable(DataTableOptions options,ServerStatus[] servers) throws Throwable
        {
            super(options);
            
            
        }
    }
    
    
    @GET
    @Path(PATH+"/servers/tables")
    public Element serversTables(Trace parent) throws Throwable
    {
        var page=new Page("Servers");
        
        var servers=page.content().returnAddInner(new Item()).w(100).id("servers");
        
        var js=Remote.js_postStatic(PATH+"/servers/tables");
        page.content.addInner(new Script(js));
        String script=HtmlUtils.js_setInterval(10000, js);
        page.content.addInner(new Script(script));

        return page;
    }

    @POST
    @Path(PATH+"/servers/tables")
    public RemoteResponse respondWithServersTables(Trace parent) throws Throwable
    {
        Item content=new Item().w(100);
        var map=this.serverMonitor.getServerStatusHistoryMaps();
        
        DataTableOptions options=new DataTableOptions();
        options.searching=false;
        options.paging=false;
        options.info=false;
        options.ordering=false;
        DataTable table=new DataTable(options,"Namespace","Host Name","Updated","Processor","Physical Mem","Runtime Mem","Storage","");
        content.addInner(table);
        synchronized(map)
        {
            for (var namespaceMap:map.entrySet())
            {
                var namespace=namespaceMap.getKey();
                var histories=namespaceMap.getValue();
                
                for (var keyHistory:histories.entrySet())
                {                
                    var key=keyHistory.getKey();
                    var history=keyHistory.getValue();
                    var status=history.getMostRecent();
                    if (status!=null)
                    {
                        LocalDateTime created=LocalDateTime.ofEpochSecond(status.created/1000, 0, ZoneOffset.UTC);
                        String processorUsed=format(toPercentage(adjustLoad(status,0.3)));
                        String memoryUsed=format(toPercentage(status.physicalMemoryCapacity-status.physicalMemoryAvailable,status.physicalMemoryCapacity));
                        String runtimeMemoryUsed=format(toPercentage(status.runtimeMemoryCapacity-status.runtimeMemoryAvailable,status.runtimeMemoryCapacity));
                        String storageUsed=format(toPercentage(status.storageCapacity-status.storageAvailable,status.storageCapacity));
                        String href=new PathAndQuery("/server/history").addQuery("namespace", namespace).addQuery("hostName", key.hostName()).addQuery("macAddress", key.macAddress()).toString();
                     
                        table.body().addRow(namespace,key.hostName(),created
                                ,processorUsed,memoryUsed,runtimeMemoryUsed,storageUsed
                                ,new LinkButton().color(StyleColor.primary).addInner(new LiteralHtml("&vellip;")).href(href));
                    }
                    else
                    {
                        table.body().addRow(namespace,key.hostName(),"","");
                    }
                }
            }
        }        
        RemoteResponse response=new RemoteResponse();
        response.script(table.js_new());
        response.innerHtml("servers", table);
        return response;
    }
    
    static class ServersChartContainer extends Item
    {
        public ServersChartContainer(String title,String namespace,ServerKey serverKey,ArrayList<String> labels,ArrayList<Double> data,boolean percentage,String axisTitle) throws Throwable
        {
            Scale scale=new Scale();
            if (percentage)
            {
                scale.min(0).max(110);
            }

            if (axisTitle!=null)
            {
                Title axistitle=new Title();
                axistitle.display(true).text(axisTitle);
                scale.title(axistitle);
            }
            Options chartOptions=new Options();
            chartOptions.animation(false);
            chartOptions.onClick(Options.js_openLink("url", target._parent));
            chartOptions.onHover(Options.js_hoverPointer());
            chartOptions.scale("y", scale);

            p(2).mb(5);
            w(100).style("height:40em;");
            Item titleItem=this.returnAddInner(new Item()).w(100).text(TextAlign.center);
            titleItem.addInner(title).fs(5);
            
            DataPoint points[]=new DataPoint[data.size()];
            for (int i=0;i<data.size();i++)
            {
                points[i]=new DataPoint(labels.get(i),data.get(i));
                points[i].setKeyValue("url",new PathAndQuery(PATH+"/server/history").addQuery("namespace", namespace).addQuery("macAddress", serverKey.macAddress()).addQuery("hostName", serverKey.hostName()).toString());
            }

            var chart=new Chart(ChartType.BAR,chartOptions);
            chart.style("width:100%;height:100%;");
            Dataset dataset=new Dataset();
            dataset.label("");
            dataset.data(points);
            chart.dataset(dataset);
            this.addInner(chart);
            addInner(new Script(chart.js_new()));
        }
    }
    
    
    @GET
    @Path(PATH+"/servers/graphs")
    public Element serversGraphs(Trace parent,@StateParam DeviceSession deviceSesion) throws Throwable
    {
        var page=new Page("Servers");
        
        page.content().returnAddInner(new Item()).w(100).id("content");
        
        var js=Remote.js_postStatic(PATH+"/servers/graphs");
        page.content.addInner(new Script(js));
        String script=HtmlUtils.js_setInterval(10000, js);
        page.content.addInner(new Script(script));

        return page;
    }

    @POST
    @Path(PATH+"/servers/graphs")
    public RemoteResponse respondWithServersGraphs(Trace parent,@StateParam DeviceSession deviceSesion) throws Throwable
    {
        RemoteResponse response=new RemoteResponse();

        Item content=new Item().w(100);
        var map=this.serverMonitor.getServerStatusHistoryMaps();

        Scale percentageScale=new Scale();
        percentageScale.min(0).max(110);
        Options percentageOptions=new Options();
        percentageOptions.animation(false);
        percentageOptions.scale("y", percentageScale);

        Options options=new Options();
        options.animation(false);
        synchronized(map)
        {
            for (var namespaceMap:map.entrySet())
            {
                var namespace=namespaceMap.getKey();
                Item container=content.returnAddInner(new Item()).w(100).border(1).rounded().my(2);
                Item heading=container.returnAddInner(new Item()).w(100).text(TextAlign.center).color(StyleColor.light).px(2).py(1).fs(3).fw(FontWeight.bold);   
                heading.addInner("Namespace: "+namespace);
                var histories=namespaceMap.getValue();

                synchronized(histories)
                {
                    for (var keyHistory:histories.entrySet())
                    {
                        var key=keyHistory.getKey();
                        ArrayList<String> labels=new ArrayList<>();
                        ArrayList<Double> processorData=new ArrayList<>();
                        ArrayList<Double> physicalMemData=new ArrayList<>();
                        ArrayList<Double> runtimeMemData=new ArrayList<>();
                        ArrayList<Double> storageData=new ArrayList<>();
                        var history=keyHistory.getValue();
                        synchronized(history)
                        {
                            var status=history.getMostRecent();
                            if (status!=null)
                            {
                                LocalDateTime created=LocalDateTime.ofEpochSecond(status.created/1000, 0, ZoneOffset.UTC);
                                labels.add(status.hostName);
                                
                                processorData.add(toPercentage(adjustLoad(status,0.3)));
                                physicalMemData.add(toPercentage(status.physicalMemoryCapacity-status.physicalMemoryAvailable,status.physicalMemoryCapacity));
                                runtimeMemData.add(toPercentage(status.runtimeMemoryCapacity-status.runtimeMemoryAvailable,status.runtimeMemoryCapacity));
                                storageData.add(toPercentage(status.storageCapacity-status.storageAvailable,status.storageCapacity));
                            }
                            else
                            {
                            }
                        }
                        container.returnAddInner(new ServersChartContainer("Processor Usage",namespace,key,labels,processorData,true,"Processor Usage %"));
                        container.returnAddInner(new ServersChartContainer("Physical Memory",namespace,key,labels,physicalMemData,true,"Physical Memory Usage %"));
                        container.returnAddInner(new ServersChartContainer("Runtime Memory",namespace,key,labels,runtimeMemData,true,"Runtime Memory Usage %"));
                        container.returnAddInner(new ServersChartContainer("Storage",namespace,key,labels,storageData,true,"Storage Usage %"));
                    }
                }
            }
        }        
        response.innerHtml("content", content);
        return response;
    }
    
    static class ServerHistoryChartContainer extends Item
    {
        public ServerHistoryChartContainer(String title,String[] labels,boolean percentage,double[] data) throws Throwable
        {
            Options chartOptions=new Options();
            chartOptions.animation(false);

            Scale scale=new Scale();
            if (percentage)
            {
                scale.min(0).max(110);

                Title axistitle=new Title();
                axistitle.display(true).text("%");
                scale.title(axistitle);
            }
            else
            {
                scale.min(0);
            }
                
            chartOptions.scale("y", scale);

            DisplayFormats displayFormats=new DisplayFormats();
            displayFormats.hour("HH:mm");
            displayFormats.minute("HH:mm");
            
            Time time=new Time();
            time.unit("hour");
            time.displayFormats(displayFormats);
            
            Scale xScale=new Scale();
            xScale.type(ScaleType.time);
            xScale.time(time);
            chartOptions.scale("x", xScale);
            
            p(2).mb(2);
            w(100).style("height:20em;");
//            Item titleItem=this.returnAddInner(new Item()).w(100).text(TextAlign.center);
//            titleItem.addInner(title).fs(5);
            
            var chart=new Chart(ChartType.LINE,chartOptions);
            chart.style("width:100%;height:100%;");
            chart.labels(labels);
            Dataset dataset=new Dataset();
            dataset.label(title);
            dataset.data(data);
            dataset.pointRadius(1.0);
            dataset.borderWidth(1.0);
            dataset.borderColor("#222");
            dataset.backgroundColor("#000");
            chart.dataset(dataset);
            
            this.addInner(chart);
            addInner(new Script(chart.js_new()));
            
            this.addInner(new Item()).addInner(title).fs(5).fw(FontWeight.bold).mb(5).text(TextAlign.center);
        }
    }

    static class ServerHistoryLatencyChartContainer extends Item
    {
        public ServerHistoryLatencyChartContainer(String[] labels,double[] data,long[] maximumData) throws Throwable
        {
            Options chartOptions=new Options();
            chartOptions.animation(false);

            Scale scale=new Scale();
            scale.min(0);
            Title axistitle=new Title();
            axistitle.display(true).text("ms");
            scale.title(axistitle);
            chartOptions.scale("y", scale);

            DisplayFormats displayFormats=new DisplayFormats();
            displayFormats.hour("HH:mm");
            displayFormats.minute("HH:mm");
            
            Time time=new Time();
            time.unit("hour");
            time.displayFormats(displayFormats);
            
            Scale xScale=new Scale();
            xScale.type(ScaleType.time);
            xScale.time(time);
            chartOptions.scale("x", xScale);
            
            p(2).mb(2);
            w(100).style("height:20em;");
            var chart=new Chart(ChartType.LINE,chartOptions);
            chart.style("width:100%;height:100%;");
            chart.labels(labels);

            Dataset dataset=new Dataset();
            dataset.label("Average");
            dataset.data(data);
            dataset.pointRadius(1.0);
            dataset.borderWidth(1.0);
            dataset.borderColor("#222");
            dataset.backgroundColor("#000");
            
            Dataset dataset2=new Dataset();
            dataset2.label("Maximum");
            dataset2.data(maximumData);
            dataset2.pointRadius(1.0);
            dataset2.borderWidth(1.0);
            dataset2.borderColor("#f00");
            dataset2.backgroundColor("#f00");
            
            
            chart.dataset(dataset);
            chart.dataset(dataset2);
            
            this.addInner(chart);
            addInner(new Script(chart.js_new()));

            this.addInner(new Item()).addInner("Request Latency").fs(5).fw(FontWeight.bold).mb(5).text(TextAlign.center);
        }
    }
    
    
    @GET
    @Path(PATH+"/server/history")
    public Element serverHistory(Trace parent,@StateParam DeviceSession deviceSesion,@QueryParam("namespace") String namespace,@QueryParam("macAddress") String macAddress,@QueryParam("hostName") String hostName) throws Throwable
    {
        var page=new Page("Server History");
        page.content().returnAddInner(new Item()).w(100).id("content");
        
        var js=Remote.js_postStatic(new PathAndQuery(PATH+"/server/history").addQuery("namespace", namespace).addQuery("macAddress", macAddress).addQuery("hostName", hostName));
        page.content.addInner(new Script(js));
        String script=HtmlUtils.js_setIntervalScript(10000, js);
        page.content.addInner(new Script(script));
        return page;
    }

    @POST
    @Path(PATH+"/server/history")
    public RemoteResponse showServerHistory(Trace parent,@StateParam DeviceSession deviceSesion,@QueryParam("namespace") String namespace,@QueryParam("macAddress") String macAddress,@QueryParam("hostName") String hostName) throws Throwable
    {
        RemoteResponse response=new RemoteResponse();

        Item content=new Item().w(100);
        var map=this.serverMonitor.getServerStatusHistoryMaps();

        Scale percentageScale=new Scale();
        percentageScale.min(0).max(110);
        Options percentageOptions=new Options();
        percentageOptions.animation(false);
        percentageOptions.scale("y", percentageScale);

        Options options=new Options();
        options.animation(false);

        
        ArrayList<String> scripts=new ArrayList<>();
        
        synchronized(map)
        {
            var serverHistoryMap=map.get(namespace);
            synchronized(serverHistoryMap)
            {
                var serverStatusHistory=serverHistoryMap.get(new ServerKey(hostName,macAddress));
                var list=serverStatusHistory.getEvents();
                ServerStatus[] array=list.toArray(new ServerStatus[list.size()]);

                double[] processorData=new double[array.length];
                double[] physicalMemData=new double[array.length];
                double[] runtimeMemData=new double[array.length];
                double[] storageData=new double[array.length];
                double[] averageLatencyData=new double[array.length];
                long[] maximumLatencyData=new long[array.length];
                double[] rateData=new double[array.length];
                
                String[] labels=new String[array.length];
                for (int i=0;i<array.length;i++)
                {
                    var status=array[i];
                    labels[i]=LocalDateTime.ofEpochSecond(status.created/1000, 0, ZoneOffset.UTC).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    processorData[i]=toPercentage(adjustLoad(status,0.3));
                    physicalMemData[i]=toPercentage(status.physicalMemoryCapacity-status.physicalMemoryAvailable,status.physicalMemoryCapacity);
                    runtimeMemData[i]=toPercentage(status.runtimeMemoryCapacity-status.runtimeMemoryAvailable,status.runtimeMemoryCapacity);
                    storageData[i]=toPercentage(status.storageCapacity-status.storageAvailable,status.storageCapacity);
                    averageLatencyData[i]=status.averageLatency;
                    maximumLatencyData[i]=status.maximumLatency;
                    rateData[i]=status.rate;
                }
                content.returnAddInner(new ServerHistoryChartContainer("Request Rate",labels,false,rateData));
                content.returnAddInner(new ServerHistoryLatencyChartContainer(labels,averageLatencyData,maximumLatencyData));
                content.returnAddInner(new ServerHistoryChartContainer("Processor Usage",labels,true,processorData));
                content.returnAddInner(new ServerHistoryChartContainer("Runtime Memory Usage",labels,true,runtimeMemData));
                content.returnAddInner(new ServerHistoryChartContainer("Physical Memory Usage",labels,true,physicalMemData));
                content.returnAddInner(new ServerHistoryChartContainer("Storage Usage",labels,true,storageData));

            }
        }        
        response.innerHtml("content", content);
//        System.out.println("serverHistory: response="+content.toString());
        return response;
    }
    
}

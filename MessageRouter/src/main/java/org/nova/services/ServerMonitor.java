package org.nova.services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.InputStreamEntity;
import org.eclipse.jetty.http.HttpStatus;
import org.nova.collections.ExpireMap;
import org.nova.concurrent.TimeBase;
import org.nova.concurrent.TimerScheduler;
import org.nova.concurrent.TimerTask;
import org.nova.configuration.Configuration;
import org.nova.frameworks.CoreEnvironment;
import org.nova.frameworks.ServerApplication;
import org.nova.frameworks.ServerApplicationRunner;
import org.nova.http.client.HttpClientConfiguration;
import org.nova.http.client.HttpClientFactory;
import org.nova.http.client.PathAndQuery;
import org.nova.http.server.Context;
import org.nova.http.server.GzipContentDecoder;
import org.nova.http.server.GzipContentEncoder;
import org.nova.http.server.HeaderParam;
import org.nova.http.server.HttpTransport;
import org.nova.http.server.JSONContentReader;
import org.nova.http.server.JSONContentWriter;
import org.nova.html.elements.Element;
import org.nova.html.elements.HtmlElementWriter;
import org.nova.html.ext.Page;
import org.nova.html.tags.p;
import org.nova.http.server.annotations.ContentDecoders;
import org.nova.http.server.annotations.ContentEncoders;
import org.nova.http.server.annotations.ContentParam;
import org.nova.http.server.annotations.ContentReaders;
import org.nova.http.server.annotations.ContentWriters;
import org.nova.http.server.annotations.GET;
import org.nova.http.server.annotations.POST;
import org.nova.http.server.annotations.Path;
import org.nova.http.server.annotations.PathAndQuerySecured;
import org.nova.http.server.annotations.QueryParam;
import org.nova.http.server.annotations.Test;
import org.nova.sqldb.Insert;
import org.nova.sqldb.Select;
import org.nova.sqldb.Update;
import org.nova.tracing.Trace;

@ContentDecoders(GzipContentDecoder.class)
@ContentEncoders(GzipContentEncoder.class)
@ContentReaders(
{
        JSONContentReader.class
})
@ContentWriters({JSONContentWriter.class,HtmlElementWriter.class})
public class ServerMonitor 
{
    static final String RECEIVE_PATH="/$/receive";
    static final int GENERATIONS=4;
    static final boolean DEBUG=true;

    
    
    static public record Server(ServerStatus status, LocalDateTime lastUpdated)
    {
    }
    
    static public record ServerKey(String hostName,String macAddress)
    {
    }
    
    static public class ServerStatusHistory
    {
        final private LinkedList<ServerStatus> events;
        final private long serverId;
        
        public ServerStatusHistory(long serverId)
        {
            this.serverId=serverId; 
            this.events=new LinkedList<>();
        }
        
        public int add(ServerStatus status,long minutes)
        {
            this.events.add(status);
            long expiration=System.currentTimeMillis()-(minutes*60*1000L);
            while (this.events.size()>0 && this.events.getFirst().created<expiration)
            {
                this.events.removeFirst();
            }
            return this.events.size();
        }
        
        public ServerStatus getMostRecent()
        {
            if (this.events.size()>0)
            {
                return this.events.getLast();
            }
            return null;
        }
        public LinkedList<ServerStatus> getEvents()
        {
            return this.events;
        }
    }
    
    static public class ServerHistoryMap extends HashMap<ServerKey,ServerStatusHistory>
    {

        /**
         * 
         */
        private static final long serialVersionUID = 1L;
    }
    
    
    
    final private HttpClient client;
//    final private ExpireMap<String, Server> servers;
    final private Service service;
    final private HashMap<String,ServerHistoryMap> serverStatusHistoryMaps;
    final private long serverHistoryMinutes;
    
    public ServerMonitor(Trace parent,Service service) throws Throwable
    {
        this.service=service;
        Configuration configuration=service.getConfiguration();

        long serverExpiration=configuration.getIntegerValue("MessageRouter.serverExpirationSeconds",40)*1000L;
//        this.servers=new ExpireMap<>(GENERATIONS,null);
//        this.servers.start(service.getTimerScheduler(),"serverMap",serverExpiration);
        this.serverHistoryMinutes=configuration.getIntegerValue("MessageRouter.serverHistoryMinutes",60*36);
        this.serverStatusHistoryMaps=new HashMap<String, ServerHistoryMap>();

        HttpClientConfiguration httpClientConfiguration=new HttpClientConfiguration();
        httpClientConfiguration.maxConnections=1000;
        httpClientConfiguration.maxPerRoute=2;
        
        httpClientConfiguration=configuration.getJSONObject("Application.httpClientConfiguration", httpClientConfiguration, HttpClientConfiguration.class);
        this.client=HttpClientFactory.createClient(httpClientConfiguration);

        Timestamp ts=new Timestamp(System.currentTimeMillis()-(this.serverHistoryMinutes*60*1000L));
        try (var accessor=this.service.getConnector().openAccessor(parent))
        {
            var rowSet=Select.source("namespace JOIN server on namespaceId=server.namespaceId JOIN status ON server.id=status.serverId").where("created>=?",ts).orderBy("created").execute(parent, accessor);
            for (var row:rowSet)
            {
                String namespace=row.getVARCHAR("namespace");
                String hostName=row.getVARCHAR("hostName");
                String macAddress=row.getVARCHAR("macAddress");
                ServerKey key=new ServerKey(hostName,macAddress);
                long serverId=row.getBIGINT("id");
                var map=this.serverStatusHistoryMaps.get(namespace);;
                if (map==null)
                {
                    map=new ServerHistoryMap();
                    this.serverStatusHistoryMaps.put(namespace,map);
                }
                ServerStatusHistory history=map.get(key);
                if (history==null)
                {
                    history=new ServerStatusHistory(serverId);
                    map.put(key,history);
                }
                ServerStatus status=new ServerStatus();
                status.created=row.getTIMESTAMP("created").getTime();
                status.namespace=row.getVARCHAR("namespace");
                status.computerModel=row.getVARCHAR("computerModel");
                status.hostName=row.getVARCHAR("hostName");
                status.macAddress=row.getVARCHAR("macAddress");
                status.operatingSystem=row.getVARCHAR("operatingSystem");
                status.processor=row.getVARCHAR("processor");
                status.processorMaximumFrequency=row.getBIGINT("processorMaximumFrequency");
                status.load=row.getDOUBLE("load");
                status.logicalProcessors=row.getINTEGER("logicalProcessors");
                status.physicalProcessors=row.getINTEGER("physicalProcessors");
                status.physicalMemoryCapacity=row.getBIGINT("physicalMemoryCapacity");
                status.physicalMemoryAvailable=row.getBIGINT("physicalMemoryAvailable");
                status.storageCapacity=row.getBIGINT("storageCapacity");
                status.storageAvailable=row.getBIGINT("storageAvailable");
                status.runtimeMemoryCapacity=row.getBIGINT("runtimeMemoryCapacity");
                status.runtimeMemoryAvailable=row.getBIGINT("runtimeMemoryAvailable");
                status.rate=row.getDOUBLE("rate");
                status.averageLatency=row.getDOUBLE("averageLatency");
                status.maximumLatency=row.getBIGINT("maximumLatency");
                history.add(status,this.serverHistoryMinutes);
            }
            
        }
        
    }

    
    public void onStop()
    { 
    }


    public Map<String,ServerHistoryMap> getServerStatusHistoryMaps()
    {
        return this.serverStatusHistoryMaps;
    }
    
    @POST
    @Path("/update")
    public void update(Trace parent,Context context,@QueryParam("server") String server,@ContentParam ServerStatus status) throws Exception, Throwable
    {
        ServerKey key=new ServerKey(status.hostName,status.macAddress);
        
        try (var accessor=this.service.getConnector().openAccessor(parent))
        {
            synchronized(this.serverStatusHistoryMaps)
            {
                var map=this.serverStatusHistoryMaps.get(status.namespace);
                if (map==null)
                {
                    map=new ServerHistoryMap();
                    this.serverStatusHistoryMaps.put(status.namespace,map);
                }
                long serverId;
                ServerStatusHistory history=map.get(key);
                if (history==null)
                {
                    var row=Select.source("namespace join server on namespace.id=server.namespaceId").columns("server.id").where("macAddress=? AND hostName=? AND namespace=?",key.macAddress,key.hostName,status.namespace).executeOne(parent, accessor);
                    if (row!=null)
                    {
                        serverId=row.getBIGINT("id");
                    }
                    else
                    {
                        long namespaceId;
                        var namespaceRow=Select.source("namespace").where("namespace=?",status.namespace).executeOne(parent, accessor);
                        if (namespaceRow!=null)
                        {
                            namespaceId=namespaceRow.getBIGINT("id");
                        }
                        else
                        {
                            namespaceId=Insert.table("namespace").value("namespace",status.namespace).executeAndReturnLongKey(parent, accessor);
                        }
                        serverId=Insert.table("server").value("macAddress",key.macAddress).value("hostName",key.hostName).value("namespaceId",namespaceId).executeAndReturnLongKey(parent, accessor);
                    }
                    history=new ServerStatusHistory(serverId);
                    map.put(key,history);
                }
                else
                {
                    serverId=history.serverId;
                }
                synchronized(history)
                {
                    history.add(status,this.serverHistoryMinutes);
                    Insert.table("status").value("serverId",serverId)
                    .value("created",new Timestamp(status.created))
                    .value("operatingSystem",status.operatingSystem)
                    .value("computerModel",status.computerModel)
                    .value("processor",status.processor)
                    .value("processorMaximumFrequency",status.processorMaximumFrequency)
                    .value(accessor.escapeKey("load"),status.load)
                    .value("logicalProcessors",status.logicalProcessors)
                    .value("physicalProcessors",status.physicalProcessors)
                    .value("physicalMemoryCapacity",status.physicalMemoryCapacity)
                    .value("physicalMemoryAvailable",status.physicalMemoryAvailable)
                    .value("storageCapacity",status.storageCapacity)
                    .value("storageAvailable",status.storageAvailable)
                    .value("runtimeMemoryCapacity",status.runtimeMemoryCapacity)
                    .value("runtimeMemoryAvailable",status.runtimeMemoryAvailable)
                    .value("rate", status.rate)
                    .value("averageLatency", status.averageLatency)
                    .value("maximumLatency", status.maximumLatency)
                    .value("meters",status.meters)
                    .execute(parent, accessor);
                }
            }
        }
    }
    
//    @GET
//    @Test
//    @Path("/test")
//    public Element test(Trace parent) throws Throwable
//    {
//        var page=new Page();
//        String identifier="testIdentifier";
//        this.testMessageRouterService.open(parent,identifier);
//        page.body().returnAddInner(new p()).addInner("value="+this.endPoints.get(identifier));
//        this.testMessageRouterService.close(parent,identifier);
//        page.body().returnAddInner(new p()).addInner("value="+this.endPoints.get(identifier));
//        this.testMessageRouterService.open(parent,identifier);
//        page.body().returnAddInner(new p()).addInner("value="+this.endPoints.get(identifier));
//        
//        this.testMessageRouterService.send(parent,identifier,"text/plain","Test MessageRouterClient");
//        page.body().addInner("sent: "+LocalDateTime.now().toString());
//        return page;
//    }   
}

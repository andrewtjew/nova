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
public class MessageRouter 
{
    static final String RECEIVE_PATH="/$/receive";
    static final int GENERATIONS=4;
    static final boolean DEBUG=true;

    
    static public record EndPoint(String endPoint, LocalDateTime lastUpdated)
    {
    }
    
    static class EndPointMap extends ExpireMap<String,EndPoint> 
    {
        final private long namespaceId;
        public EndPointMap(long namespaceId,int generations) throws Exception
        {
            super(generations,null);
            this.namespaceId=namespaceId;
        }
    }
    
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
    }
    
    static public class ServerHistoryMap extends HashMap<ServerKey,ServerStatusHistory>
    {

        /**
         * 
         */
        private static final long serialVersionUID = 1L;
    }
    
    
    final private HashMap<String, EndPointMap> endPointMaps;
    
    final private HttpClient client;
    final private ExpireMap<String, Server> servers;
    final private Service service;
    final private ServerHistoryMap serverStatusHistoryMap;
    final private long serverHistoryMinutes;
    
    public MessageRouter(Trace parent,Service service) throws Throwable
    {
        this.service=service;
        Configuration configuration=service.getConfiguration();
        
        long endPointExpiration=configuration.getIntegerValue("MessageRouter.endPointExpirationDays",7)*24*60*60*1000L;
        long checkInterval=endPointExpiration/(GENERATIONS-1);
        this.endPointMaps=new HashMap<>();
        
        long serverExpiration=configuration.getIntegerValue("MessageRouter.serverExpirationSeconds",40)*1000L;
        this.servers=new ExpireMap<>(GENERATIONS,null);
        this.servers.start(service.getTimerScheduler(),"serverMap",serverExpiration);
        this.serverHistoryMinutes=configuration.getIntegerValue("MessageRouter.serverHistoryMinutes",60*36);
        this.serverStatusHistoryMap=new ServerHistoryMap();

        HttpClientConfiguration httpClientConfiguration=new HttpClientConfiguration();
        httpClientConfiguration.maxConnections=1000;
        httpClientConfiguration.maxPerRoute=2;
        
        httpClientConfiguration=configuration.getJSONObject("Application.httpClientConfiguration", httpClientConfiguration, HttpClientConfiguration.class);
        this.client=HttpClientFactory.createClient(httpClientConfiguration);

        try (var accessor=this.service.getConnector().openAccessor(parent))
        {
            var expiration=LocalDateTime.now().minusSeconds(endPointExpiration/1000);
            var rowset=Select.source("endPoint JOIN namespace ON endPoint.namespaceId=namespace.id").where("lastupdated>=?",expiration).execute(parent, accessor);
            for (var row:rowset)
            {
                long id=row.getBIGINT("namespaceId");
                String namespace=row.getVARCHAR("namespace");
                String endPoint=row.getVARCHAR("endPoint");
                LocalDateTime lastUpdated=row.getLocalDateTime("lastUpdated");
                String identifier=row.getVARCHAR("identifier");

                var map=this.endPointMaps.get(namespace);
                if (map==null)
                {
                    map=new EndPointMap(id,GENERATIONS);
                    this.endPointMaps.put(namespace,map);
                }
                {
                    map.put(identifier,new EndPoint(endPoint,lastUpdated));
                }
            }
        }        
        
        service.getTimerScheduler().schedule("endpointMaps",TimeBase.FREE,checkInterval,checkInterval,(Trace trace,TimerTask task)->expireEndPoints(trace,task));
    }

    private void expireEndPoints(Trace parent,TimerTask task) throws Throwable
    {
        synchronized(this.endPointMaps)
        {
            for (var map:this.endPointMaps.values())
            {
                synchronized(map)
                {
                    map.expire(parent);
                }
            }
        }
    }
    
    
    public void onStop()
    { 
    }

    public Map<String,EndPoint> getEndPoints(String namespace)
    {
        var map=this.endPointMaps.get(namespace);
        if (map==null)
        {
            return null;
        }
        return map.getEntries();
    }

    public String[] getNamespaces()
    {
        synchronized(this.endPointMaps)
        {
            return this.endPointMaps.keySet().toArray(new String[this.endPointMaps.size()]);
        }
    }

    public Map<String,Server> getServers()
    {
        return this.servers.getEntries();
    }
    
    @GET
    @Path("/")
    public Element root(Trace parent)
    {
        var page=new Page();
        page.body().addInner(LocalDateTime.now().toString());
        return page;
    }
    
    @POST
    @Path("/open")
    public void open(Trace parent,@QueryParam("namespace") String namespace, @QueryParam("identifier") String identifier,@QueryParam("endPoint") String endPoint) throws Throwable
    {
        EndPointMap map;
        try (var accessor=this.service.getConnector().openAccessor(parent))
        {
            synchronized(this.endPointMaps)
            {
                long id;
                map=this.endPointMaps.get(namespace);
                if (map==null)
                {
                    var row=Select.source("namespace").columns("id").where("namespace=?",namespace).executeOne(parent, accessor);
                    if (row!=null)
                    {
                        id=row.getBIGINT("id");
                    }
                    else
                    {
                        id=Insert.table("namespace").value("namespace",namespace).executeAndReturnLongKey(parent, accessor);
                    }
                    map=new EndPointMap(id,GENERATIONS);
                    this.endPointMaps.put(namespace,map);
                }
            }
            LocalDateTime now=LocalDateTime.now();
            synchronized(map)
            {
                int updated=Update.table("endpoint").value("endPoint",endPoint).value("lastupdated", now).where("namespaceId=? and identifier=?",map.namespaceId,identifier).execute(parent, accessor);
                if (updated==0)
                {
                    Insert.table("endpoint").value("namespaceId",map.namespaceId).value("identifier",identifier).value("endPoint",endPoint).value("lastupdated", now).execute(parent, accessor);
                }
                map.put(identifier,new EndPoint(endPoint,now));
            }
        }
    }
    
    @POST
    @Path("/close")
    public void close(Trace parent,@QueryParam("namespace") String namespace, @QueryParam("identifier") String identifier)
    {
        synchronized(this.endPointMaps)
        {
            var map=this.endPointMaps.get(namespace);
            if (map==null)
            {
                return;
            }
            synchronized(map)
            {
                map.remove(identifier);
            }
        }
    }

    EndPoint getEndPoint(String namespace,String identifier)
    {
        synchronized(this.endPointMaps)
        {
            var map=this.endPointMaps.get(namespace);
            if (map==null)
            {
                return null;
            }
            synchronized(map)
            {
                return map.get(identifier);
            }
        }
    }
    
    @POST
    @Path("/send")
    public void send(Trace parent,Context context,@QueryParam("namespace") String namespace, @QueryParam("identifier") String identifier) throws Throwable
    {
        try
        {
            EndPoint endPoint=getEndPoint(namespace,identifier);
            if (endPoint==null)
            {
                context.getHttpServletResponse().setStatus(HttpStatus.NOT_FOUND_404);
                return;
            }
            var request=context.getHttpServletRequest();
            InputStreamEntity entity=new InputStreamEntity(request.getInputStream());
            HttpPost post=new HttpPost(new PathAndQuery(endPoint.endPoint).addQuery("namespace", namespace).addQuery("identifier", identifier).toString());
            post.setEntity(entity);
            post.setHeader("Content-Type",request.getContentType());
            var response=this.client.execute(post);
            if (response.getStatusLine().getStatusCode()!=HttpStatus.OK_200)
            {
                context.getHttpServletResponse().setStatus(HttpStatus.INTERNAL_SERVER_ERROR_500);
                return;
            }
        }
        catch (Throwable t)
        {
            context.getHttpServletResponse().setStatus(HttpStatus.BAD_GATEWAY_502);
            throw t;
        }
        
    }
    
    @GET
    @Path("/endPoint")
    public String endPoint(Trace parent,Context context,@QueryParam("namespace") String namespace, @QueryParam("identifier") String identifier) throws Throwable
    {
        EndPoint endPoint=getEndPoint(namespace,identifier);
        if (endPoint==null)
        {
            context.getHttpServletResponse().setStatus(HttpStatus.NOT_FOUND_404);
            return null;
        }
        return endPoint.endPoint;
    }
    

    @POST
    @Path("/update")
    public void update(Trace parent,Context context,@QueryParam("server") String server,@ContentParam ServerStatus status) throws Exception, Throwable
    {
        String host=context.getHttpServletRequest().getRemoteHost();
        this.servers.put(host, new Server(status,LocalDateTime.now()));
        
        ServerKey key=new ServerKey(status.hostName,status.macAddress);
        
        try (var accessor=this.service.getConnector().openAccessor(parent))
        {
            synchronized(this.serverStatusHistoryMap)
            {
                ServerStatusHistory history=this.serverStatusHistoryMap.get(key);
                long serverId;
                if (history==null)
                {
                    var row=Select.source("server").columns("id").where("macAddress=? AND hostName=?",key.macAddress,key.hostName).executeOne(parent, accessor);
                    if (row!=null)
                    {
                        serverId=row.getBIGINT("id");
                    }
                    else
                    {
                        serverId=Insert.table("server").value("macAddress",key.macAddress).value("hostName",key.hostName).executeAndReturnLongKey(parent, accessor);
                    }
                    history=new ServerStatusHistory(serverId);
                    this.serverStatusHistoryMap.put(key,history);
                }
                else
                {
                    serverId=history.serverId;
                }
                history.add(status,this.serverHistoryMinutes);
                Insert.table("status").value("serverId",serverId)
                .value("created",new Timestamp(status.created))
                .value("operatingSystem",status.operatingSystem)
                .value("computerModel",status.computerModel)
                .value("processor",status.processor)
                .value("processorMaximumFrequency",status.processorMaximumFrequency)
                .value("`load`",status.load)
                .value("logicalProcessors",status.logicalProcessors)
                .value("physicalProcessors",status.physicalProcessors)
                .value("physicalMemoryCapacity",status.physicalMemoryCapacity)
                .value("physicalMemoryAvailable",status.physicalMemoryAvailable)
                .value("storageCapacity",status.storageCapacity)
                .value("storageAvailable",status.storageAvailable)
                .value("runtimeMemoryCapacity",status.runtimeMemoryCapacity)
                .value("runtimeMemoryAvailable",status.runtimeMemoryAvailable)
                .value("meters",status.meters)
                .execute(parent, accessor);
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

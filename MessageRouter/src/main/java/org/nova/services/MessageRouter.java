package org.nova.services;

import java.time.LocalDateTime;
import java.util.HashMap;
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

    
    static public record EndPoint(String value, LocalDateTime lastUpdated)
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
    
    
    final private HashMap<String, EndPointMap> endPointMaps;
    
    final private HttpClient client;
    final private ExpireMap<String, Server> servers;
    final private Service service;
    
    
    public MessageRouter(Service service) throws Throwable
    {
        this.service=service;
        Configuration configuration=service.getConfiguration();
        
        long endPointExpiration=configuration.getIntegerValue("MessageRouter.endPointExpirationDays",400)*24*60*60*1000L;
        long checkInterval=endPointExpiration/(GENERATIONS-1);
        this.endPointMaps=new HashMap<>();
        
        long serverExpiration=configuration.getIntegerValue("MessageRouter.serverExpirationSeconds",40)*1000L;
        this.servers=new ExpireMap<>(GENERATIONS,null);
        this.servers.start(service.getTimerScheduler(),"serverMap",serverExpiration);

        int port=configuration.getIntegerValue("HttpServer.public.port");
        
        HttpClientConfiguration httpClientConfiguration=new HttpClientConfiguration();
        httpClientConfiguration.maxConnections=1000;
        httpClientConfiguration.maxPerRoute=2;
        
        httpClientConfiguration=configuration.getJSONObject("Application.httpClientConfiguration", httpClientConfiguration, HttpClientConfiguration.class);
        this.client=HttpClientFactory.createClient(httpClientConfiguration);

        service.getTimerScheduler().schedule("endpointMaps",TimeBase.FREE,checkInterval,checkInterval,(Trace trace,TimerTask task)->expire(trace,task));
//        if (isTest())
//        {
//            this.testMessageRouterService=new MessageRouterService(this.getTimerScheduler(),this.getBaseDirectory(),"http://localhost:"+port,"http://localhost:"+port+RECEIVE_PATH)
//            {
//                @Override
//                public void onReceive(Trace parent,Context context,String identifier) throws Throwable
//                {
//                    var request=context.getHttpServletRequest();
//                    var contentType=request.getContentType();
//                    System.out.println("----- Receive: identifier="+identifier+" contentType="+contentType);
//                    if (contentType!=null)
//                    {
//                        contentType=contentType.toLowerCase();
//                        if (contentType.startsWith("text/")||contentType.startsWith("application/json")||contentType.startsWith("application/xml"))
//                        {
//                            request.getInputStream().transferTo(System.out);
//                        }
//                    }
//                }
//            };
//            var method=testMessageRouterService.getClass().getMethod("receive", Trace.class,Context.class,String.class);
//            this.getPublicServer().registerHandler(RECEIVE_PATH, testMessageRouterService, method);
//        }
    }

    private void expire(Trace parent,TimerTask task) throws Throwable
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
    public void open(Trace parent,Context context,@QueryParam("namespace") String namespace, @QueryParam("identifier") String identifier,@QueryParam("endPoint") String endPoint) throws Throwable
    {
        EndPointMap map;
        long id;
        try (var accessor=this.service.getConnector().openAccessor(parent))
        {
            synchronized(this.endPointMaps)
            {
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
                int updated=Update.table("endpoint").set("endPoint",endPoint).where("namespaceId=? and identifier=?",map.namespaceId,identifier).execute(parent, accessor);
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
            HttpPost post=new HttpPost(new PathAndQuery(endPoint.value).addQuery("namespace", namespace).addQuery("identifier", identifier).toString());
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
        return endPoint.value;
    }
    

    @POST
    @Path("/update")
    public void update(Trace parent,Context context,@QueryParam("server") String server,@ContentParam ServerStatus status)
    {
        String host=context.getHttpServletRequest().getRemoteHost();
        this.servers.put(host, new Server(status,LocalDateTime.now()));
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

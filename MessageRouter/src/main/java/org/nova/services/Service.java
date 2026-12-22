package org.nova.services;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.InputStreamEntity;
import org.eclipse.jetty.http.HttpStatus;
import org.nova.collections.ExpireMap;
import org.nova.concurrent.TimeBase;
import org.nova.concurrent.TimerRunnable;
import org.nova.concurrent.TimerScheduler;
import org.nova.concurrent.TimerTask;
import org.nova.configuration.Configuration;
import org.nova.frameworks.ConnectorController;
import org.nova.frameworks.CoreEnvironment;
import org.nova.frameworks.ServerApplication;
import org.nova.frameworks.ServerApplicationRunner;
import org.nova.http.client.HttpClientConfiguration;
import org.nova.http.client.HttpClientFactory;
import org.nova.http.client.PathAndQuery;
import org.nova.http.server.Context;
import org.nova.http.server.FileDownloadHandler;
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
import org.nova.json.MicroDomainPayload;
import org.nova.service.deviceSession.DeviceSessionService;
import org.nova.sqldb.Connector;
import org.nova.sqldb.MySqlConfiguration;
import org.nova.sqldb.MySqlConnector;
import org.nova.tracing.Trace;


@ContentDecoders(GzipContentDecoder.class)
@ContentEncoders(GzipContentEncoder.class)
@ContentReaders(
{
        JSONContentReader.class
})
@ContentWriters({JSONContentWriter.class,HtmlElementWriter.class})
public class Service extends DeviceSessionService
{
    public static void main(String[] args) throws Throwable
    {
        new ServerApplicationRunner().run(args,(coreEnvironment,operatorServer)->{return new Service(coreEnvironment,operatorServer);});
    }

    public Service(CoreEnvironment coreEnvironment,HttpTransport operatorServer) throws Throwable
    {
        super("MessageRouter", coreEnvironment,operatorServer);
    }

    private MessageRouter messageRouter;
    private ServerMonitor serverMonitor;
    private Connector connector;
    FileDownloadHandler fileDownloadHandler;
    
    static final String RECEIVE_PATH="/$/receive";
    
    public void onStart(Trace parent) throws Throwable
    {
        Configuration configuration=this.getConfiguration();
        
        var user=configuration.getValue("Application.mySql.user",null);
        if (user!=null)
        {
            MySqlConfiguration mySql=new MySqlConfiguration("mr");
            this.connector = new MySqlConnector(parent,getTraceManager(), getLogger(),
                    "dev", "password", true,mySql);
        }
        else
        {
            ConnectorController connectorController=new ConnectorController(this);
            this.connector=connectorController.createConnector(parent, "mr");
        }
        if (connector==null)
        {
            throw new Exception("No connector configured");
        }
        
        this.messageRouter=new MessageRouter(parent,this);
        this.getPublicServer().registerHandlers(messageRouter);

        this.serverMonitor=new ServerMonitor(parent,this);
        this.getPublicServer().registerHandlers(serverMonitor);
        
        var controllerFilter=new ControllerFilter(this);
        addDeviceSessionControllerFilter(getPublicServer(), ControllerFilter.DEVICE_SESSION_PATH, controllerFilter);

        boolean cache=!isTest();
        String fileDownloadRoot=getBaseDirectory()+File.separatorChar+"client";
        this.fileDownloadHandler=new FileDownloadHandler(fileDownloadRoot, cache, cache?"public":null, 1_000_000,1_000_000); 
        getPublicServer().registerBackServletHandlers(this.fileDownloadHandler);
        
        
        this.getOperatorServer().registerHandlers(new OperatorController(this));
        this.getPublicServer().registerHandlers(new AdministratorController(this));
        
//        var result=MicroDomainPayload.benchmarkWrite(parent, 5000000);
//        System.out.println("MicroDomainPayload.benchmarkWrite result="+result.getActiveS());
        
//        if (isTest())
//        {
//            int port=configuration.getIntegerValue("HttpServer.public.port");
//            
//            var testMessageRouterService=new MessageRouterClient(this.getTimerScheduler(),"graphTest","gt",this.getBaseDirectory(),"http://localhost:"+port,"http://localhost:"+port+RECEIVE_PATH)
//            {
//                @Override
//                public void onReceive(Trace parent, Context context, String namespace, String identifier) throws Throwable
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
//            
//            
//            testMessageRouterService.registerReceiveHandler(getPublicServer(), RECEIVE_PATH);
//            this.getTimerScheduler().schedule("testOpen", TimeBase.FIXED, 1000,10000, new TimerRunnable()
//            {
//                @Override
//                public void run(Trace parent, TimerTask event) throws Throwable
//                {
//                    testMessageRouterService.open(parent, "test");
//                }
//            });
//        }
    }
    public ServerMonitor getServerMonitor()
    {
        return this.serverMonitor;
    }
    
    public MessageRouter getMessageRouter()
    {
        return this.messageRouter;
    }

    public Connector getConnector()
    {
        return this.connector;
    }
    
    public void onStop()
    { 
    }

}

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
public class Service extends ServerApplication
{
    public static void main(String[] args) throws Throwable
    {
        new ServerApplicationRunner().run(args,(coreEnvironment,operatorServer)->{return new Service(coreEnvironment,operatorServer);});
    }

    public Service(CoreEnvironment coreEnvironment,HttpTransport operatorServer) throws Throwable
    {
        super("MessageRouter", coreEnvironment,operatorServer);
    }

    MessageRouter messageRouter;
    Connector connector;
    
    
    public void onStart(Trace parent) throws Throwable
    {
        Configuration configuration=this.getConfiguration();
        MySqlConfiguration mySql=new MySqlConfiguration("mr");
        this.connector = new MySqlConnector(parent,getTraceManager(), getLogger(),
                "dev", "password", true,mySql);

        this.messageRouter=new MessageRouter(this);
        this.getOperatorServer().registerHandlers(new OperatorController(this));

        this.getPublicServer().registerHandlers(messageRouter);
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

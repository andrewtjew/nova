package org.nova.services;

import java.lang.reflect.Method;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.eclipse.jetty.http.HttpStatus;
import org.nova.concurrent.TimeBase;
import org.nova.concurrent.TimerScheduler;
import org.nova.http.client.HttpClientConfiguration;
import org.nova.http.client.HttpClientFactory;
import org.nova.http.client.PathAndQuery;
import org.nova.http.server.Context;
import org.nova.http.server.HeaderParam;
import org.nova.http.server.HttpServer;
import org.nova.http.server.annotations.POST;
import org.nova.http.server.annotations.QueryParam;
import org.nova.json.ObjectMapper;
import org.nova.tracing.Trace;
import org.nova.utils.Utils;

import oshi.SystemInfo;
public class ServerMonitorClient
{
    static final boolean DEBUG=true;
    static final String DEBUG_CATEGORY=ServerMonitorClient.class.getSimpleName();
    final private HttpClient client;
    final private String endPoint;
    final private SystemInfo systemInfo;
    final private String workStore;
    private ServerStatus status;
    
    public ServerMonitorClient(String serverNamespace,String workStore,String endPoint,HttpClientConfiguration configuration) throws Throwable
    {
        this.systemInfo=new SystemInfo();
        this.workStore=workStore;
        this.status=new ServerStatus();
        
        var hardware=this.systemInfo.getHardware();
        var os=this.systemInfo.getOperatingSystem();
        this.status.namespace=serverNamespace;
        this.status.hostName=InetAddress.getLocalHost().getHostName();
        this.status.macAddress=Utils.getMacAddress();
        this.status.operatingSystem=os.getFamily()+" "+os.getVersionInfo().getVersion();
        this.status.computerModel=hardware.getComputerSystem().getModel();
        this.status.logicalProcessors=hardware.getProcessor().getLogicalProcessorCount();
        this.status.physicalProcessors=hardware.getProcessor().getPhysicalProcessorCount();
        this.status.processorMaximumFrequency=hardware.getProcessor().getMaxFreq();
        this.status.processor=hardware.getProcessor().getProcessorIdentifier().getName();
        this.status.physicalMemoryCapacity=hardware.getMemory().getTotal();
        this.status.runtimeMemoryCapacity=Runtime.getRuntime().maxMemory();
        
        this.status.storageCapacity=Files.getFileStore(Paths.get(workStore)).getTotalSpace();
        this.client=HttpClientFactory.createClient(configuration);
        this.endPoint=endPoint;
    }

    public void update(Trace parent,double rate,double averageLatency,long maximumLatency) throws Throwable
    {
        try
        {
            this.status.runtimeMemoryAvailable=Runtime.getRuntime().freeMemory();
            this.status.physicalMemoryAvailable=this.systemInfo.getHardware().getMemory().getAvailable();
            this.status.storageAvailable=Files.getFileStore(Paths.get(workStore)).getUsableSpace();
            this.status.load=this.systemInfo.getHardware().getProcessor().getSystemCpuLoad(1000);
            this.status.averageLatency=averageLatency;
            this.status.maximumLatency=maximumLatency;
            this.status.rate=rate;
            this.status.created=System.currentTimeMillis();
            post(parent,"/update",this.status);
        }
        catch (Throwable t)
        {
            parent.close(t);
        }
    }
    private boolean post(Trace parent,String pathAndQueries,Object object) throws Throwable
    {
        return post(parent,pathAndQueries,"application/json",ObjectMapper.writeObjectToString(object));
    }
    private boolean post(Trace parent,String pathAndQueries,String contentType,String content) throws Throwable
    {
        try (Trace trace=new Trace(parent,this))
        {
            HttpPost post=new HttpPost(this.endPoint+pathAndQueries);
            if (content!=null)
            {
                StringEntity entity=new StringEntity(content);
                post.setEntity(entity);
            }
            if (contentType!=null)
            {
                post.setHeader("Content-Type",contentType);
            }
            var response=this.client.execute(post);
            return response.getStatusLine().getStatusCode()==HttpStatus.OK_200;
            
        }
    }

}

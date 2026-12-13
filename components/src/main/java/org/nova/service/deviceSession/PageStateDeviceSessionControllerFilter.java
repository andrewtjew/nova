package org.nova.service.deviceSession;

import java.time.ZoneId;

import org.nova.geo.LatitudeLongitude;
import org.nova.html.remote.RemoteObjectBinding;
import org.nova.http.server.Context;
import org.nova.localization.CountryCode;
import org.nova.sqldb.Connector;
import org.nova.sqldb.Insert;
import org.nova.sqldb.Select;
import org.nova.sqldb.SqlUtils;
import org.nova.tracing.Trace;

abstract public class PageStateDeviceSessionControllerFilter extends DeviceSessionControllerFilter
{
    public PageStateDeviceSessionControllerFilter(DeviceSessionManager deviceSessionManager,String deviceSessionControllerPath,String cookieName,Integer cookieAge,String defaultRedirect)
    {
        super(deviceSessionManager, deviceSessionControllerPath,cookieName,cookieAge,defaultRedirect);
    }
    @Override
    protected SessionRequestHandling applySessionBinding(Trace parent, Context context, DeviceSession deviceSession) throws Throwable
    {
        var typeKey=context.getHttpServletRequest().getParameter(PageStateSession.TYPE_KEY);
        if (typeKey==null)
        {
            return null;
        }
        try
        {
            int id=Integer.parseInt(typeKey);
            var state=deviceSession.getState(id);
            if (context.getMethodObject()==null)
            {
                if (state instanceof RemoteObjectBinding)
                {
                    RemoteObjectBinding binding=(RemoteObjectBinding)state;
                    var object=binding.getState(context);
                    context.setMethodObject(object);
                }
            }
            if (state instanceof SessionRequestHandling)
            {
                return (SessionRequestHandling)state;
            }
        }
        catch (Throwable t)
        {
        }
        return null;
    }
    
}
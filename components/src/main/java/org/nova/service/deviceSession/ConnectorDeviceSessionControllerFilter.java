package org.nova.service.deviceSession;

import java.time.ZoneId;

import org.nova.debug.Debug;
import org.nova.debug.Debugging;
import org.nova.geo.LatitudeLongitude;
import org.nova.html.remote.RemoteObjectBinding;
import org.nova.http.server.Context;
import org.nova.localization.CountryCode;
import org.nova.sqldb.Connector;
import org.nova.sqldb.Insert;
import org.nova.sqldb.Select;
import org.nova.sqldb.SqlUtils;
import org.nova.tracing.Trace;

abstract public class ConnectorDeviceSessionControllerFilter extends PageStateDeviceSessionControllerFilter
{
    final static String LOG_CATEGORY_DEBUG=DeviceSessionControllerFilter.class.getSimpleName();
    
    final private String deviceType;
    final private Connector connector;
    final private long deviceSessionMaxAgeSeconds;
    final private String querySecurityKey;
    public ConnectorDeviceSessionControllerFilter(String querySecurityKey,DeviceSessionManager deviceSessionManager,String deviceSessionControllerPath,String cookieName,Integer cookieAge,String defaultRedirect,String deviceType,Connector connector,long deviceSessionMaxAgeSeconds)
    {
        super(deviceSessionManager, deviceSessionControllerPath,cookieName,cookieAge,defaultRedirect);
        this.deviceType=deviceType;
        this.connector=connector;
        this.deviceSessionMaxAgeSeconds=deviceSessionMaxAgeSeconds;
        this.querySecurityKey=querySecurityKey;
    }
    @Override
    protected DeviceSession getDeviceSession(Trace parent, Context context, String token) throws Throwable
    {
        try (var accessor=this.connector.openAccessor(parent))
        {
            var row=Select.source("devicesession JOIN device ON devicesession.deviceId=device.id").columns("*").where("identifier=?", token).orderBy("devicesession.created DESC").limit(1).executeOne(parent, accessor);
            if (row==null)
            {
                if (Debug.ENABLE && DeviceSessionControllerFilter.DEBUG && DeviceSessionControllerFilter.DEBUG_SESSION)
                {
                    Debugging.log(LOG_CATEGORY_DEBUG, "No device session found for token: "+token);
                }
                return null;
            }
            long created=row.getTIMESTAMP("created").getTime();
            long age=System.currentTimeMillis()-created;
            if (age>this.deviceSessionMaxAgeSeconds*1000)
            {
                if (Debug.ENABLE && DeviceSessionControllerFilter.DEBUG && DeviceSessionControllerFilter.DEBUG_SESSION)
                {
                    Debugging.log(LOG_CATEGORY_DEBUG, "Device session expired for token: "+token+" age: "+age+" maxAge: "+this.deviceSessionMaxAgeSeconds*1000);
                }
                return null;
            }
            
            long deviceSessionId=row.getBIGINT("id");
            String language=row.getVARCHAR("language");
            Double latitude=row.getNullableFLOAT("latitude");
            Double longitude=row.getNullableFLOAT("longitude");
            
            
            LatitudeLongitude position=null;
            if ((latitude!=null)&&(longitude!=null))
            {
                position=new LatitudeLongitude(latitude,longitude);
            }
            var countryCode=CountryCode.fromAlpha2Code(row.getVARCHAR("countryCode"));
            var zoneId=ZoneId.of(row.getVARCHAR("zoneId"));

            DeviceSession deviceSession=new DeviceSession(this.querySecurityKey,deviceSessionId, token,language,position,countryCode,zoneId);
            if (Debug.ENABLE && DeviceSessionControllerFilter.DEBUG && DeviceSessionControllerFilter.DEBUG_SESSION)
            {
                Debugging.log(LOG_CATEGORY_DEBUG, "getDevicesession: token="+token);
            }
            return deviceSession;
        }
    }
        
    @Override
    protected DeviceSession createDeviceSession(Trace parent, Context context, String token, String language,LatitudeLongitude position,CountryCode countryCode,ZoneId zoneId) throws Throwable
    {
        var request=context.getHttpServletRequest();
        try (var accessor=this.connector.openAccessor(parent))
        {
            try (var transaction=accessor.beginTransaction("createDeviceSession"))
            {
                Long deviceId=null;
                var row=Select.source("device").columns("id").where("identifier=?", token).executeOne(parent, accessor);
                if (row==null)
                {
                    deviceId=Insert.table("device")
                    .value("created", SqlUtils.now())
                    .value("type",this.deviceType)
                    .value("identifier", token)
                    .executeAndReturnLongKey(parent, accessor);
                }    
                else
                {
                    deviceId=row.getBIGINT(0);
                }
                
                var insert=Insert.table("devicesession");
                insert
                .value("deviceId",deviceId)
                .value("created",SqlUtils.now())
                .value("userAgent",request.getHeader("User-Agent"))
                .value("remote",request.getRemoteAddr())
                .value("language",language);
                
                if (countryCode!=null)
                {
                    insert               
                    .value("countryCode", countryCode.getValue().alpha2Code);
                }

                if (position!=null)
                {
                    insert
                    .value("latitude",position.latitude)
                    .value("longitude",position.longitude);
                }
                if (zoneId!=null)
                {
                    insert
                    .value("zoneId", zoneId.getId());
                }
                var deviceSessionId=insert.executeAndReturnLongKey(parent, accessor);
                transaction.commit();

                return this.getDeviceSession(parent, context, token);
            }
        }
    }
    
}
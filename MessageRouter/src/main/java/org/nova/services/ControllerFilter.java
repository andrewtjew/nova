package org.nova.services;

import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicLong;

import org.nova.geo.LatitudeLongitude;
import org.nova.http.server.Context;
import org.nova.localization.CountryCode;
import org.nova.service.deviceSession.DeviceSession;
import org.nova.service.deviceSession.DeviceSessionManager;
import org.nova.service.deviceSession.PageStateDeviceSessionControllerFilter;
import org.nova.tracing.Trace;

public class ControllerFilter extends PageStateDeviceSessionControllerFilter
{
    final public static String QUERY_SECURITY_KEY="_";
    final public static String DEVICE_TYPE="browser";
    final public static String DEVICE_SESSION_PATH="/$/device";
    final public static String DEVICE_SESSION_COOKIE_NAME="X-MR";
    final public static int DEVICE_SESSION_COOKIE_AGE=3600*24*10;
    final public static int DEVICE_SESSION_AGE=3600*24*5; 

    final private Service service;
    final private AtomicLong deviceSessionIdCounter=new AtomicLong(0);

    public ControllerFilter(Service service)
    {
        super(service.getDeviceSessionManager(), DEVICE_SESSION_PATH, DEVICE_SESSION_COOKIE_NAME, DEVICE_SESSION_COOKIE_AGE,"/");
        this.service=service;
    }
    
    @Override
    protected CountryCode resolveDeviceCountryCode(Trace parent, LatitudeLongitude position, Context context) throws Throwable
    {
        return CountryCode.US; 
    }

    @Override
    protected DeviceSession createDeviceSession(Trace parent, Context context, String token, String language, LatitudeLongitude position, CountryCode countryCode, ZoneId zoneId) throws Throwable
    {
        return new DeviceSession(QUERY_SECURITY_KEY,this.deviceSessionIdCounter.getAndIncrement(),token,language,position,countryCode,zoneId);
    }

    @Override
    protected DeviceSession getDeviceSession(Trace parent, Context context, String token) throws Throwable
    {
        return this.deviceSessionManager.get(token);
    }

}

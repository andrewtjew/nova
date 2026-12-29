package org.nova.service.deviceSession;

import java.lang.reflect.Method;
import java.time.ZoneId;
import java.util.List;
import java.util.TimeZone;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.nova.concurrent.Lock;
import org.nova.debug.Debug;
import org.nova.debug.Debugging;
import org.nova.debug.LogLevel;
import org.nova.geo.GeoLocation;
import org.nova.geo.LatitudeLongitude;
import org.nova.html.elements.Element;
import org.nova.html.ext.HtmlUtils;
import org.nova.html.ext.Page;
import org.nova.html.ext.Redirect;
import org.nova.html.remote.RemoteResponse;
import org.nova.html.tags.button_button;
import org.nova.html.tags.div;
import org.nova.html.tags.h3;
import org.nova.html.tags.p;
import org.nova.html.tags.pre;
import org.nova.http.client.PathAndQuery;
import org.nova.http.server.Context;
import org.nova.http.server.Filter;
import org.nova.http.server.RequestMethod;
import org.nova.http.server.Response;
import org.nova.http.server.ValueQ;
import org.nova.http.server.annotations.ContentEncoders;
import org.nova.http.server.annotations.ContentReaders;
import org.nova.http.server.annotations.ContentWriters;
import org.nova.http.server.annotations.GET;
import org.nova.http.server.annotations.Path;
import org.nova.http.server.annotations.QueryParam;
import org.nova.http.server.annotations.StateParam;
import org.nova.localization.CountryCode;
import org.nova.localization.LanguageCode;
import org.nova.security.AbnormalResponse;
import org.nova.services.AllowNoLock;
import org.nova.services.AllowNoSession;
import org.nova.services.RequiredRoles;
import org.nova.services.TokenGenerator;
import org.nova.tracing.Trace;
import org.nova.utils.TypeUtils;
import org.nova.utils.Utils;

import org.nova.html.elements.HtmlElementWriter;
import org.nova.html.remote.RemoteResponseWriter;
import org.nova.http.server.BrotliContentEncoder;
import org.nova.http.server.DeflaterContentEncoder;
import org.nova.http.server.GzipContentEncoder;
import org.nova.http.server.JSONContentReader;
import org.nova.http.server.JSONContentWriter;


@ContentWriters({HtmlElementWriter.class,RemoteResponseWriter.class,JSONContentWriter.class})
@ContentReaders({JSONContentReader.class})
@ContentEncoders({BrotliContentEncoder.class,DeflaterContentEncoder.class,GzipContentEncoder.class})
@RequiredRoles()
public abstract class DeviceSessionControllerFilter extends Filter
{
    final static String LOG_CATEGORY_DEBUG=DeviceSessionControllerFilter.class.getSimpleName();
    public final static boolean DEBUG=true;
    public final static boolean DEBUG_REQUEST=true;
    public final static boolean DEBUG_SESSION_COOKIE=false;
    public final static boolean DEBUG_SESSION=true;
    public final static boolean DEBUG_SECURITY=true;
    public final static boolean DEBUG_SECURITY_ACCESS_DENIED=true;
    public final static boolean DEBUG_STATE_HANDLING=true;
    public final static boolean DEBUG_SHOW_EXCEPTION_ON_PAGE=true;
    public final static boolean DEBUG_SHOW_EXCEPTION_ON_CONSOLE=true;
    public final static boolean DEBUG_DISPATCH=true;

    static final public String NO_DEVICE_SESSION_PATH="/e1";
    static final public String INVAID_QUERY_PATH="/e2";
    static final public String NO_LOCK_PATH="/e3";
    static final public String EXCEPTION_PATH="/e4";

    static public record DeviceSessionResult(DeviceSession deviceSession,Response<?> response) 
    {
        public DeviceSessionResult(Response<?> response)
        {
            this(null,response);
        }
        public DeviceSessionResult()
        {
            this(null,null);
        }
        public DeviceSessionResult(DeviceSession deviceSession)
        {
            this(deviceSession,null);
        }
    }

    
    public Response<?> dispatchHandler(Context context,String path) throws Throwable
    {
        if (Debug.ENABLE && DEBUG && DEBUG_DISPATCH)
        {
            Debugging.log(LOG_CATEGORY_DEBUG, "DispatchHander: path="+path);
        }
        
        if (context.getContentWriter() instanceof RemoteResponseWriter)
        {
            RemoteResponse response=new RemoteResponse();
            response.location(this.deviceSessionControllerPath+path);
            return new Response<RemoteResponse>(response);
            
        }
        if (context.getHttpServletRequest().getMethod().equals("POST"))
        {
            context.seeOther(this.deviceSessionControllerPath+path);
            return null;
        }
        return new Response<Redirect>(new Redirect(this.deviceSessionControllerPath+path));
    }    
    

    final protected DeviceSessionManager deviceSessionManager;
    final protected String deviceSessionControllerPath;
    final protected String cookieName;
    final protected Integer cookieAge;
    final protected TokenGenerator tokenGenerator;
    final protected String defaultRedirect;
    
    public DeviceSessionControllerFilter(DeviceSessionManager deviceSessionManager,String deviceSessionControllerPath,String cookieName,Integer cookieAge,String defaultRedirect)
    {
        this.tokenGenerator=new TokenGenerator();
        this.deviceSessionManager=deviceSessionManager;
        this.deviceSessionControllerPath=deviceSessionControllerPath;
        this.cookieName=cookieName;
        this.cookieAge=cookieAge;
        this.defaultRedirect=defaultRedirect;
    }
    public String generateToken()
    {
        return this.tokenGenerator.next();
    }    
    private String getCookieToken(HttpServletRequest request)
    {
        try
        {
            Cookie[] cookies = request.getCookies();
            if (cookies != null)
            {
                for (Cookie cookie : cookies)
                {
                    if (this.cookieName.equals(cookie.getName()))
                    {
                        String value = cookie.getValue();
                        if (Debug.ENABLE && DEBUG && DEBUG_SESSION_COOKIE)
                        {
                            Debugging.log(LOG_CATEGORY_DEBUG, "getCookieToken: "+value);
                        }
                        
                        return value;
                    }
                }
            }
        } 
        catch (Throwable t)
        {
        }
        if (Debug.ENABLE && DEBUG && DEBUG_SESSION_COOKIE)
        {
            Debugging.log(LOG_CATEGORY_DEBUG, "No token cookie found");
        }
        return null;
    }
    void setCookieToken(HttpServletResponse response,String token) throws Throwable
    {
        if (Debug.ENABLE && DEBUG && DEBUG_SESSION_COOKIE)
        {
            Debugging.log(LOG_CATEGORY_DEBUG, "setCookieToken: "+token+", age="+this.cookieAge);
        }
        Cookie cookie=new Cookie(this.cookieName, token);
        cookie.setPath("/");
        if (this.cookieAge!=null)
        {
            cookie.setMaxAge(this.cookieAge);
        }
        response.addCookie(cookie);    
     }    
    
    
    @Override
    public Response<?> executeNext(Trace parent, Context context) throws Throwable 
    {
        if (Debug.ENABLE && DEBUG && DEBUG_REQUEST)
        {
            Debugging.log(LOG_CATEGORY_DEBUG, "Request: method="+context.getRequestMethod().getHttpMethod()+", pathAndQuery="+HtmlUtils.getRequestPathAndQuery(context));
        }
        String token=getCookieToken(context.getHttpServletRequest());
        DeviceSession deviceSession=this.deviceSessionManager.get(token);
        if (deviceSession==null)
        {
            if (token!=null)
            {
                if (Debug.ENABLE && DEBUG && DEBUG_SESSION)
                {
                    Debugging.log(LOG_CATEGORY_DEBUG, "getDeviceSession is null: token="+token);
                }
                deviceSession=getDeviceSession(parent,context,token);
            }
            if (deviceSession==null)
            {
                if (Debug.ENABLE && DEBUG && DEBUG_SESSION)
                {
                    Debugging.log(LOG_CATEGORY_DEBUG, "initializeDeviceSession");
                }
                var result=initializeDeviceSession(parent,context);
                if (result==null)
                {
                    return dispatchNoDeviceSession(parent, context);
                }
                if (result.deviceSession==null)
                {
                    return result.response;
                }
                deviceSession=result.deviceSession;
            }
            deviceSession=this.deviceSessionManager.add(parent, deviceSession);
            if (TypeUtils.equals(token,deviceSession.getSessionToken())==false)
            {
                setCookieToken(context.getHttpServletResponse(), deviceSession.getSessionToken());
            }
        }
        
        //deviceSesion is not null after this
        deviceSession.setContext(context);
        //System.out.println("session:"+deviceSession.getDeviceSessionId());
        RequestMethod requestMethod=context.getRequestMethod();
        Method method=requestMethod.getMethod();
        Lock<String> lock=null;
        if (method.getAnnotation(AllowNoLock.class)==null)
        {
            lock=deviceSessionManager.waitForLock(parent,deviceSession.getSessionToken());
            if (lock==null)
            {
                return dispatchNoLock(parent, context, deviceSession);
            }
        }
        
        deviceSession.throwable=null;
        try
        {
            AbnormalResponse abnormalResponse=deviceSession.handleRequest(parent, context);
            if (abnormalResponse!=null)
            {
                if (abnormalResponse.statusCode()!=null)
                {
                    context.getHttpServletResponse().setStatus(abnormalResponse.statusCode());
                }
                if (abnormalResponse.response()!=null)
                {
                    return abnormalResponse.response();
                }
                if (TypeUtils.isNullOrEmpty(abnormalResponse.seeOther())==false)
                {
                    context.seeOther(abnormalResponse.seeOther());
                    return null;
                }
                if (Debug.ENABLE && DEBUG && DEBUG_SECURITY_ACCESS_DENIED)
                {
                    Debugging.log(LOG_CATEGORY_DEBUG, "PathAndQuerySecurity abnormal: pathAndQuery="+HtmlUtils.getRequestPathAndQuery(context)+", key="+requestMethod.getKey()+", method="+Debugging.toString(requestMethod.getMethod()),LogLevel.ERROR);
                }
                return dispatchInvalidQuery(parent, context,deviceSession);
            }
            var requestMethodStateType=requestMethod.getStateType();
            
            Response<?> response=null;
            try (Trace trace=new Trace(parent,requestMethod.getKey()))
            {
//                this.getRequestHandling(parent, context, deviceSession);
                
                SessionRequestHandling sessionRequestHandling=this.applySessionBinding(parent, context, deviceSession);
                if (requestMethodStateType==deviceSession.getClass())
                {
                    context.setState(deviceSession);
                    if (Debug.ENABLE && DEBUG && DEBUG_STATE_HANDLING)
                    {
                        Debugging.log(LOG_CATEGORY_DEBUG, "State Handling: state=DeviceSession");
                    }
                }
                else
                {
                    var state=deviceSession.getState(requestMethodStateType);
                    if ((state==null)&&(requestMethodStateType!=null)&&(method.getAnnotation(AllowNoSession.class)==null))
                    {
                        if (Debug.ENABLE && DEBUG)
                        {
                            Debugging.log(LOG_CATEGORY_DEBUG, "State required: key="+requestMethod.getKey()+", method="+Debugging.toString(requestMethod.getMethod())+", type="+requestMethodStateType.getSimpleName(),LogLevel.ERROR);
                        }
                        return dispatchInvalidQuery(parent, context, deviceSession);
                    }
                    context.setState(state);

                    if (sessionRequestHandling==null)
                    {
                        sessionRequestHandling=state instanceof SessionRequestHandling?(SessionRequestHandling)state:null;
                        if (Debug.ENABLE && DEBUG && DEBUG_STATE_HANDLING)
                        {
                            if (sessionRequestHandling==null)
                            {
                                Debugging.log(LOG_CATEGORY_DEBUG, "No SessionRequestHandling: pathAndQuery="+HtmlUtils.getRequestPathAndQuery(context)+", method="+Debugging.toString(requestMethod.getMethod()));
                            }
                        }
                    }
                    
                }
                    
                if (sessionRequestHandling!=null)
                {
                    abnormalResponse=sessionRequestHandling.beginRequest(parent, context);
                    if (abnormalResponse!=null)
                    {
                        return returnAbnormalResult(parent, abnormalResponse, context, deviceSession);
                    }
                }
                try
                {
                    response=context.next(parent);
                }
                finally
                {
                    if (sessionRequestHandling!=null)
                    {
                        sessionRequestHandling.endRequest(parent, context,response);
                    }
                }
            }
            return response;
        }
        catch (Throwable t)
        {
            parent.close(t);
            deviceSession.throwable=t;
            if (Debug.ENABLE && DEBUG && DEBUG_SHOW_EXCEPTION_ON_CONSOLE)
            {
                t.printStackTrace();
            }
            Response<?> exceptionResponse=dispatchException(parent, context, deviceSession, t);
            if (exceptionResponse!=null)
            {
                return exceptionResponse;
            }
            throw t;
        }
        finally
        {
            if (lock!=null)
            {
                lock.close();
            }
            HttpServletResponse response=context.getHttpServletResponse();
            response.setHeader("Cache-Control","no-store, no-cache, must-revalidate, max-age=0");
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Expires", "0");
        }
    }
    
    String resolveAcceptableLanguage(HttpServletRequest request)
    {
        String accepts = request.getHeader("Accept-Language");
        if (accepts != null)
        {
            List<ValueQ> values = ValueQ.sortDescending(accepts);
            for (ValueQ valueQ : values)
            {
                LanguageCode code = LanguageCode.fromCodeISO_639_1(valueQ.value);
                if (code != null)
                {
                    return valueQ.value;
                }
            }
        }
        return "en";
    }

    Response<?> returnAbnormalResult(Trace parent,AbnormalResponse abnormalResult,Context context,DeviceSession deviceSession) throws Throwable
    {
        if (abnormalResult.statusCode()!=null)
        {
            context.getHttpServletResponse().setStatus(abnormalResult.statusCode());
        }
        if (abnormalResult.response()!=null)
        {
            return abnormalResult.response();
        }
        if (TypeUtils.isNullOrEmpty(abnormalResult.seeOther())==false)
        {
            context.seeOther(abnormalResult.seeOther());
            return null;
        }
        if (Debug.ENABLE && DEBUG && DEBUG_SECURITY)
        {
            RequestMethod requestMethod=context.getRequestMethod();
            Debugging.log(LOG_CATEGORY_DEBUG, "Access denied: key="+requestMethod.getKey()+", method="+Debugging.toString(requestMethod.getMethod()),LogLevel.ERROR);
        }
        return dispatchInvalidQuery(parent, context,deviceSession);
    }
    
    
    GeoLocation getLocation(Trace parent,Context context,String timeZone,Double latitude,Double longitude) throws Throwable
    {
        var zoneId=resolveDeviceZoneId(parent, timeZone, context);
        var location=resolveDevicePosition(parent, latitude, longitude, context);
        CountryCode countryCode=resolveDeviceCountryCode(parent,location,context);
        return new GeoLocation(location,countryCode,zoneId);
    }
    
    @GET
    @Path("/initialize")
    public Element initialize(Trace parent, Context context, @QueryParam("redirect") String redirect) throws Throwable
    {
        try
        {
            return getInitializationPage(parent, context, redirect);
        }
        catch (Throwable t)
        {
            Object element=dispatchNoDeviceSession(parent, context);
            if (element instanceof Element)
            {
                return (Element)element;
            }
            return null;
        }
    }

    @GET
    @Path("/createDeviceSession")
    public Element createDeviceSession(Trace parent, Context context, @QueryParam("timeZone") String timeZone, @QueryParam("latitude") Double latitude, @QueryParam("longitude") Double longitude, @QueryParam("redirect") String redirect) throws Throwable
    {
        try
        {
            HttpServletRequest request = context.getHttpServletRequest();
            String language = resolveAcceptableLanguage(request);
            var location=getLocation(parent, context, timeZone, latitude, longitude);
            
            var token=generateToken(); 
            if (Debug.ENABLE && DEBUG && DEBUG_SESSION)
            {
                Debugging.log(LOG_CATEGORY_DEBUG, "createDeviceSession: token="+token);
            }
            var deviceSession=createDeviceSession(parent, context, token, language,location.position(),location.countryCode(),location.zoneId());
            if (deviceSession==null)
            {
                throw new Exception();
            }
            this.setCookieToken(context.getHttpServletResponse(), token);
            this.deviceSessionManager.add(parent, deviceSession);
            if ((redirect!=null)&&(redirect.startsWith(this.deviceSessionControllerPath)==false))
            {
                return new Redirect(redirect);
            }
            return new Redirect(this.defaultRedirect);
        }
        catch (Throwable t)
        {
            parent.close(t);
            Object element=dispatchNoDeviceSession(parent, context);
            if (element instanceof Element)
            {
                return (Element)element;
            }
            return null;
        }
    }

    
    @GET
    @Path("/redirectWithLocation")
    public Redirect redirectWithCurrentLocation(Trace parent, Context context,@StateParam DeviceSession session,@QueryParam("redirect") String redirect, @QueryParam("timeZone") String timeZone, @QueryParam("latitude") Double latitude, @QueryParam("longitude") Double longitude) throws Throwable
    {
        try
        {
            var location=getLocation(parent, context, timeZone, latitude, longitude);
            session.updateLocation(location.position(),location.countryCode(),location.zoneId());
        }
        catch (Throwable t)
        {
            //OK if we cannot update location
        }
        return new Redirect(redirect);
    }

    static class DefaultHandlerPage extends Page
    {
        public DefaultHandlerPage(String source,Throwable t)
        {
            if (source.startsWith("/"))
            {
                source=source.substring(1);
            }
            body().returnAddInner(new h3()).addInner("Server status: "+source);
            body().returnAddInner(new p());
            body().returnAddInner(new button_button()).addInner("continue").onclick(HtmlUtils.js_location("/"));
            
            if (Debug.ENABLE && DEBUG && DEBUG_SHOW_EXCEPTION_ON_PAGE)
            {
                if (t!=null)
                {
                    body().returnAddInner(new p());
                    var stackTrace=Utils.toString(t);
                    body().returnAddInner(new pre()).addInner(stackTrace);
                    
//                    servletResponse.setHeader("Content-Type","text/html");
//                    servletResponse.getOutputStream().print(Utils.toString(e));
//                    e.printStackTrace();
//                    
                }
            }
        }
        public DefaultHandlerPage(String source)
        {
            this(source,null);
        }
    }

    @GET
    @Path(NO_DEVICE_SESSION_PATH)
    public Element noDeviceSession(Trace parent, Context context) throws Throwable
    {
        return handleNoDeviceSession(parent, context);
    }
        
    @GET
    @Path(INVAID_QUERY_PATH)
    public Element invalidQuery(Trace parent, Context context) throws Throwable
    {
        String token=this.getCookieToken(context.getHttpServletRequest());
        var deviceSession=this.deviceSessionManager.get(token);
        return handleInvalidQuery(parent, context,deviceSession);
    }
        
    @GET
    @Path(NO_LOCK_PATH)
    public Element noLock(Trace parent, Context context) throws Throwable
    {
        String token=this.getCookieToken(context.getHttpServletRequest());
        var deviceSession=this.deviceSessionManager.get(token);
        return handleNoLock(parent, context,deviceSession);
    }
        
    @GET
    @Path(EXCEPTION_PATH)
    public Element exception(Trace parent, Context context) throws Throwable
    {
        String token=this.getCookieToken(context.getHttpServletRequest());
        var deviceSession=this.deviceSessionManager.get(token);
        return handleException(parent, context,deviceSession,deviceSession!=null?deviceSession.throwable:null);
    }

    @GET
    @Path("/check/token")
    public Page token(Trace parent, Context context) throws Throwable
    {
        Page page=new Page();
        String token=this.getCookieToken(context.getHttpServletRequest());
        page.body().returnAddInner(new div()).addInner("token="+token);
        return page;
    }

    @GET
    @Path("/check/initialize")
    public Element initialize(Trace parent, Context context) throws Throwable
    {
        return this.getInitializationPage(parent, context, context.getHttpServletRequest().getRequestURI()+"/result");
    }

    @GET
    @Path("/check/initialize/result")
    public Page session(Trace parent, Context context) throws Throwable
    {
        Page page=new Page();
        String token=this.getCookieToken(context.getHttpServletRequest());
        var deviceSession=this.deviceSessionManager.get(token);
        if (deviceSession!=null)
        {
            page.body().returnAddInner(new div()).addInner("deviceSessionId="+deviceSession.getSessionId());
            page.body().returnAddInner(new div()).addInner("language="+deviceSession.getLanguage());
    
            page.body().returnAddInner(new div()).addInner("zoneId="+deviceSession.getZoneId()+", countryCode="+deviceSession.getCountryCode());
            var position=deviceSession.getPosition();
            if (position!=null)
            {
                page.body().returnAddInner(new div()).addInner("latitude="+position.latitude+", longitude="+position.longitude);
            }
        }
        else
        {
            page.body().returnAddInner(new div()).addInner("no session. token="+token);
        }
        return page;
    }

    abstract protected CountryCode resolveDeviceCountryCode(Trace parent,LatitudeLongitude position,Context context) throws Throwable;
    abstract protected DeviceSession createDeviceSession(Trace parent,Context context,String token,String language,LatitudeLongitude position,CountryCode countryCode,ZoneId zoneId) throws Throwable;
    abstract protected DeviceSession getDeviceSession(Trace parent,Context context,String token) throws Throwable;
    
    protected SessionRequestHandling applySessionBinding(Trace parent,Context context,DeviceSession deviceSession) throws Throwable
    {
        return null;
    }
    

    //Override methods below as needed
    protected DeviceSessionResult initializeDeviceSession(Trace parent,Context context) throws Throwable
    {
        var returnType=context.getRequestMethod().getMethod().getReturnType(); 
        var pathAndQuery=HtmlUtils.getRequestPathAndQuery(context);
        String redirect=new PathAndQuery(this.deviceSessionControllerPath+ "/initialize").addQuery("redirect", pathAndQuery).toString();
        if (returnType==RemoteResponse.class)
        {
            
            RemoteResponse response=new RemoteResponse();
            response.location(this.deviceSessionControllerPath+"/sessionLost");
            return new DeviceSessionResult(new Response<>(response));
        }
        else if (returnType==null)
        {
            context.seeOther(redirect);
            return new DeviceSessionResult();
        }
        else
        {
            context.seeOther(redirect);
            return new DeviceSessionResult(new Response<>(new Redirect(redirect)));
        }
    }

    //Override to add position lookup by IP
    protected LatitudeLongitude resolveDevicePosition(Trace parent,Double latitude,Double longitude,Context context) throws Throwable
    {
        if ((latitude!=null)&&(longitude!=null))
        {
            return new LatitudeLongitude(latitude, longitude);
        }
        return null;
    }

    //Override to add zoneId lookup by IP
    protected ZoneId resolveDeviceZoneId(Trace parent,String timeZone,Context context) throws Throwable
    {
        try
        {
            if (TypeUtils.isNullOrSpace(timeZone)==false)
            {
                return TimeZone.getTimeZone(timeZone).toZoneId();
            }
        }
        catch (Throwable t)
        {
        }
        return null;
    }

    protected Response<?> dispatchNoDeviceSession(Trace parent,Context context) throws Throwable
    {
        return dispatchHandler(context, NO_DEVICE_SESSION_PATH);
    }
    protected Response<?> dispatchInvalidQuery(Trace parent,Context context,DeviceSession session) throws Throwable
    {
        return dispatchHandler(context, INVAID_QUERY_PATH);
    }
    protected Response<?> dispatchNoLock(Trace parent,Context context,DeviceSession session) throws Throwable
    {
        return dispatchHandler(context, NO_LOCK_PATH);
    }
    protected Response<?> dispatchException(Trace parent,Context context,DeviceSession session,Throwable t) throws Throwable
    {
        return dispatchHandler(context, EXCEPTION_PATH);
    }

    protected InitializationPage getInitializationPage(Trace parent, Context context, String redirect)
    {
        var page=new InitializationPage(this.deviceSessionControllerPath,false,redirect);
        page.content().addInner("Initializing...");
        return page;
    }

    protected Element handleNoDeviceSession(Trace parent,Context context) throws Throwable
    {
        return new DefaultHandlerPage(NO_DEVICE_SESSION_PATH);
    }
    protected Element handleInvalidQuery(Trace parent,Context context,DeviceSession deviceSession) throws Throwable
    {
        return new DefaultHandlerPage(INVAID_QUERY_PATH);
    }
    protected Element handleNoLock(Trace parent,Context context,DeviceSession deviceSession) throws Throwable
    {
        return new DefaultHandlerPage(NO_LOCK_PATH);
    }
    protected Element handleException(Trace parent,Context context,DeviceSession deviceSession,Throwable t) throws Throwable
    {
        return new DefaultHandlerPage(EXCEPTION_PATH,t);
    }
    
}

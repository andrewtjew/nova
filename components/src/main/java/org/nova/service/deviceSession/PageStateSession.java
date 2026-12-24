package org.nova.service.deviceSession;

import java.util.HashMap;
import org.nova.html.elements.FormElement;
import org.nova.html.elements.TagElement;
import org.nova.html.ext.InputHidden;
import org.nova.html.operator.NameValueList;
import org.nova.html.remote.RemoteObjectBinding;
import org.nova.http.client.PathAndQuery;
import org.nova.http.server.Context;
import org.nova.utils.Utils;


public abstract class PageStateSession<ROLE extends Enum<?>> extends RoleSession<ROLE> implements RemoteObjectBinding,AdditionalSessionInformation
{
    final static boolean DEBUG=false;
    final static boolean DEBUG_PAGESTATE=false;
    final static String LOG_DEBUG_CATEGORY=PageStateSession.class.getSimpleName();

    private HashMap<String,Object> states;
    private HashMap<String,Object> newStates;
    private Integer typeId;
    
    public PageStateSession(Class<ROLE> roleType,Integer typeId) throws Throwable
    {
        super(roleType);
        this.typeId=typeId;
    }

    public PageStateSession(Class<ROLE> roleType) throws Throwable
    {
        this(roleType,null);
    }

    public <T> T peekCurrentPageState(String key)
    {
        if (this.newStates!=null)
        {
            return (T)this.newStates.get(key);
        }
        return null;
    }
    public <T> T peekPageState(String key)
    {
        Object state=null;
        if (this.newStates!=null)
        {
            state=this.newStates.get(key);
        }
        if (state==null)
        {
            if (this.states!=null)
            {
                state=this.states.get(key);
            }
        }
        return (T)state;
    }
    
    public <T> T getPageState(String key)
    {
        Object state=null;
        if (this.newStates!=null)
        {
            state=this.newStates.get(key);
        }
        if (state==null)
        {
            if (this.states!=null)
            {
                state=this.states.get(key);
                if (state!=null)
                {
                    //As long as the handler refers to the state, we keep it alive.
                    if (this.newStates==null)
                    {
                        this.newStates=new HashMap<String, Object>();
                    }
                    this.newStates.put(key, state);
                }
            }
        }
        return (T)state;
    }
    @Override
    public void setPageState(String key,Object state) throws Throwable
    {
        if (state!=null)
        {
            if (this.newStates==null)
            {
                this.newStates=new HashMap<>();
            }
            this.newStates.put(key, state);
        }
    }
    public <T> T removePageState(String key)
    {
        Object removed=null;
        if (this.newStates!=null)
        {
            removed=this.newStates.remove(key);
        }
        if (this.states!=null)
        {
            if (removed!=null)
            {
                this.states.remove(key);
            }
            else
            {
                removed=this.states.remove(key);
            }
        }
        return (T)removed;
    }
    public void expirePageStates()
    {
        if (this.newStates!=null)
        {
            this.states=this.newStates;
            this.newStates=null;
        }
    }

    public void setPageState(long key,Object state) throws Throwable
    {
        setPageState(Long.toString(key),state);
    }
    
    
    @Override
    final public String getQueryBinding(TagElement<?> element)
    {
        return STATE_KEY+"="+element.id();
    }
    
    
    @Override
    final public <T> T getState(Context context) throws Throwable
    {
        String stateKey=context.getHttpServletRequest().getParameter(STATE_KEY);
        return (T)getPageState(stateKey);
    }
    final static public String STATE_KEY="@state";
    final static public String TYPE_KEY="@type";

    @Override
    final public <PATHANDQUERY extends PathAndQuery> PATHANDQUERY bind(String id,Object state,PATHANDQUERY pathAndQuery) throws Throwable
    {
        setPageState(id,state);
        pathAndQuery.addQuery(STATE_KEY, id);
        if (this.typeId!=null)  
        {
            pathAndQuery.addQuery(TYPE_KEY, this.typeId);
        }
        
        return pathAndQuery;
    }
  
    @Override
    final public void bind(FormElement<?> element,String action) throws Throwable
    {
        setPageState(element.id(),element);
        if (action!=null)
        {
            var pathAndQuery=new PathAndQuery(action).addQuery(STATE_KEY, element.id());
            if (this.typeId!=null)  
            {
                pathAndQuery.addQuery(TYPE_KEY, this.typeId);
            }
            element.action(pathAndQuery.toString());
        }
        else
        {
            element.addInner(new InputHidden(STATE_KEY,element.id()));
            if (this.typeId!=null)  
            {
                element.addInner(new InputHidden(TYPE_KEY,Integer.toString(this.typeId)));
            }
        }
    }


    @Override
    public void fill(NameValueList list)
    {
        list.add("PageStateSession", "--------------------");
        var roles=Utils.combine(this.getRoles(), ",");
        list.add("Roles", roles);
        HashMap<String,Object> states=new HashMap<String, Object>();
        if (this.states!=null)
        {
            for (var entry:this.states.entrySet())
            {
                states.put(entry.getKey()+":old", entry.getValue());
            }
        }
        if (this.newStates!=null)
        {
            for (var entry:this.newStates.entrySet())
            {
                states.put(entry.getKey()+":new", entry.getValue());
            }
        }
        for (var entry:states.entrySet())
        {
            var value=entry.getValue();
            if (value!=null)
            {
              list.add(entry.getKey()+":"+value.getClass().getName(), entry.getValue());
            }
            else
            {
                list.add(entry.getKey()+":null", "");
            }
        }
    }
}

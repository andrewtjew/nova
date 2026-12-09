package org.nova.html.chartJs_3_4;

import org.nova.html.elements.Composer;
import org.nova.html.ext.Script;
import org.nova.html.tags.canvas;
import org.nova.html.tags.script;
import org.nova.json.ObjectMap;
import org.nova.json.ObjectMapper;

public class Chart extends canvas
{
    final public static String CHART_JS_3_4="https://cdn.jsdelivr.net/npm/chart.js@3.4.1/dist/chart.min.js";
    final public static script SCRIPT=new script().src(CHART_JS_3_4);
    
    final protected Content content;
    final protected Options options;
    
    public Chart()
    {
        this.content=new Content();
        this.content.data=new Data();
        this.options=new Options();
        this.options.scales=new ObjectMap();
    }

    public void setScale(String scaleName, Scale scale)
    {
        this.options.scales.put(scaleName, scale);
    }
    static public class Data
    {
        Object labels;
        Dataset[] datasets;
    }

    static public class Content
    {
        String type;
        Data data;
        Options options;
    }
    
    static public class Options
    {
        ObjectMap scales;
    }

    
    boolean composed=false;
    @Override
    public void compose(Composer composer) throws Throwable
    {
        if (composed==false)
        {
            composed=true;
            
            if (this.options!=null)
            {
                this.content.options=this.options;
            }
            
            StringBuilder sb=new StringBuilder();
            sb.append("new Chart(document.getElementById('"+this.id()+"'),"
                    +ObjectMapper.writeObjectToString(this.content)
            +");");
            composer.compose(this);
            Script script=new Script(sb.toString());
            System.out.println(script.toString());
            composer.compose(script);
            return;
        }
        super.compose(composer);        
        
        
    }

    
}

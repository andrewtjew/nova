package org.nova.html.chartJs_3_4;

import java.util.ArrayList;

import org.nova.html.elements.Composer;
import org.nova.html.ext.Script;
import org.nova.html.tags.canvas;
import org.nova.html.tags.script;
import org.nova.json.ObjectMapper;

public class Chart extends canvas
{
    final public static String CHART_JS_3_4="https://cdn.jsdelivr.net/npm/chart.js@3.4.1/dist/chart.min.js";
    final public static script SCRIPT=new script().src(CHART_JS_3_4);
    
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
    
    final protected Content content;
    final ArrayList<Dataset> datasets=new ArrayList<>();
    
    public Chart(String id,ChartType type,Options options)
    {
        if (id==null)
        {
            id();
        }
        else
        {
            id(id);
        }
        this.content=new Content();
        this.content.data=new Data();
        this.content.type=type.toString();
        this.content.options=options;
    }
    
    public Chart(ChartType type,Options options)
    {
        this(null,type,options);
    }
    
    public Chart(ChartType type)
    {
        this(null,type,null);
    }

    public Chart labels(double ... labels)
    {
        this.content.data.labels=labels;
        return this;
    }
    
    public Chart labels(String ... labels)
    {
        this.content.data.labels=labels;
        return this;
    }
    
    public Chart dataset(Dataset dataset)
    {
        this.datasets.add(dataset);
        return this;
    }
    
    
//    boolean composed=false;
//    @Override
//    public void compose(Composer composer) throws Throwable
//    {
//        if (composed==false)
//        {
//            composed=true;
//
//            composer.compose(this);
//            Script script=new Script(js_new());
//            System.out.println(script.toString());
//            composer.compose(script);
//            return;
//        }
//        super.compose(composer);        
//    }
//    
    public String js_new() throws Throwable
    {
        this.content.data.datasets=this.datasets.toArray(new Dataset[this.datasets.size()]);
        var script="new Chart(document.getElementById('"+this.id()+"'),"
                +ObjectMapper.writeObjectToString(this.content)+");";

//        var script="new Chart(document.getElementById('"+this.id()+"'),"+
//                
//                """
// {
//  type: 'bar',
//  data: {
//    labels: ['January', 'February', 'March'],
//    datasets: [{
//      label: 'Sales',
//      data: [12, 19, 3]
//    }]
//  },
//  options: {
//    onClick: (event, elements) => {alert('Clicked on bar!');
//    
//    },
//    onHover: (event, elements) => {
//      // Change cursor to pointer when hovering over a clickable bar
//      event.native.target.style.cursor = elements.length > 0 ? 'pointer' : 'default';
//    }
//  }
//});                
//                """;
        System.out.println(script);
        return script;
    }

    public script newScript() throws Throwable
    {
        return new Script(js_new());
    }
    
}

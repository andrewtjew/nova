package org.nova.html.chartJs_3_4;

import org.nova.html.enums.target;
import org.nova.json.ObjectMap;
import org.nova.json.ObjectMapper.JavascriptString;
import org.nova.json.ValueString;

public class Options
{
    Object animation;
    ObjectMap scales;
    
    JavascriptString onClick;
    JavascriptString onHover;
    
    public Options()
    {
        //this.scales=new ObjectMap();
    }
    public Options animation(boolean animation)
    {
        this.animation=animation;
        return this;
    }
    public Options scale(String scaleName, Scale scale)
    {
        if (this.scales==null)
        {
            this.scales=new ObjectMap();
        }
        this.scales.put(scaleName, scale);
        return this;
    }
    
    public Options onClick(String script)
    {
        this.onClick=new JavascriptString(script);
        return this;
    }
 
    public Options onHover(String script)
    {
        this.onHover=new JavascriptString(script);
        return this;
    }
 
    public static String js_openLink(String dataPointLinkName,target target)
    {
        return "(event,activeElements,chart)=>{if (!activeElements.length) return;const {datasetIndex, index}=activeElements[0];const point=chart.data.datasets[datasetIndex].data[index];if (point?."+dataPointLinkName+") {window.open(point."+dataPointLinkName+",'"+target+"');}}";
    }
    public static String js_hoverPointer()
    {
//        return "(event,chartElement)=>{event.native.target.style.cursor=chartElement[0]?'pointer':'default';}";
        return "(event,elements)=>{const target=event.native?.target;if (target){target.style.cursor = elements.length?'pointer':'default';}}";
    }
    
}
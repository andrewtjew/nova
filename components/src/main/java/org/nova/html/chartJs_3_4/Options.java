package org.nova.html.chartJs_3_4;

import org.nova.json.ObjectMap;
import org.nova.json.ObjectMapper.JavascriptString;
import org.nova.json.ValueString;

public class Options
{
    Object animation;
    ObjectMap scales;
    
    JavascriptString onClick;
    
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
    
    public Options onClick()
    {
        this.onClick=new JavascriptString(
                "(event,activeElements,chart)=>{if (!activeElements.length) return;const { datasetIndex, index } = activeElements[0];const point = chart.data.datasets[datasetIndex].data[index];if (point?.url) {window.open(point.url, '_blank');}}");
//        this.onclick="(event,activeElements,chart)=>{if (!activeElements.length) return;const { datasetIndex, index } = activeElements[0];const point = chart.data.datasets[datasetIndex].data[index];alert(5);}});";
        
  //      this.onClick=new JavascriptString("(event, elements) => {alert('Clicked on bar!');}");
        return this;
    }
}
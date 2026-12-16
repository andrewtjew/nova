package org.nova.html.chartJs_3_4;

public class Scale
{
    static public class Title
    {
        Boolean display;
        String text;

        public Title display(boolean display)
        {
            this.display=display;
            return this;
        }
        public Title text(String text)
        {
            this.text=text;
            return this;
        }
    }
    
    static public class DisplayFormats
    {
        String hour;
        String minute;
        String second;
        String millisecond;
        String day;
        
        public DisplayFormats hour(String hour)
        {
            this.hour=hour;
            return this;
        }
        public DisplayFormats minute(String minute)
        {
            this.minute=minute;
            return this;
        }
        public DisplayFormats second(String second)
        {
            this.second=second;
            return this;
        }
        public DisplayFormats millisecond(String millisecond)
        {
            this.millisecond=millisecond;
            return this;
        }
        public DisplayFormats day(String day)
        {
            this.day=day;
            return this;
        }
    }
    
    static public class Time
    {
        String unit;
        String tooltipFormat;
        DisplayFormats displayFormats;
        
        public Time unit(String unit)
        {
            this.unit=unit;
            return this;
        }
        public Time tooltipFormat(String tooltipFormat)
        {
            this.tooltipFormat=tooltipFormat;
            return this;
        }
        public Time displayFormats(DisplayFormats displayFormats)
        {
            this.displayFormats=displayFormats;
            return this;
        }
    }
    
    
    ScaleType type;
    Time time;
    Position position;
    Double min;
    Double max; 
    Title title;
    
    public Scale()
    {
    }
    
    public Scale min(double min)
    {
        this.min=min;
        return this;
    }
    
    public Scale max(double max)
    {
        this.max=max;
        return this;
    }
    
    public Scale type(ScaleType type)
    {
        this.type=type;
        return this;
    }
    
    public Scale position(Position position)
    {
        this.position=position;
        return this;
    }
    
    public Scale title(Title title)
    {
        this.title=title;
        return this;
    }
    
    public Scale time(Time time)
    {
        this.time=time;
        return this;
    }
}

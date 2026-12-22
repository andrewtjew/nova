/*******************************************************************************
BackgroundColor(null) * Copyright (C) 2016-2019 Kat Fung Tjew
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 ******************************************************************************/
package org.nova.metrics;

public class RateLatencyMeter 
{
    private long max;
    private long markNs;
    private long samples;
    private long totalLatency;

	public RateLatencyMeter()
	{
	    this.max=0;
	    this.markNs=System.nanoTime();
	}
	
	public void update(long latency)
	{
		synchronized(this)
		{
			this.samples++;
			this.totalLatency+=latency;
			if (latency>=this.max)
			{
			    this.max=latency;
			}
		}
	}

	public RateLatencySample sample()
    {
        long nowNs=System.nanoTime();
        synchronized (this)
        {
            long durationNs=nowNs-this.markNs+1;
            double averageRate=(this.samples/(double)durationNs)*1e-9;
            double averageLatency=(this.samples==0)?0:(this.totalLatency/(double)this.samples);
            long maximumLatency=this.max;
            
            this.markNs=nowNs;
            this.samples=0;
            this.totalLatency=0;
            this.max=0;
            
            return new RateLatencySample(averageRate,averageLatency,maximumLatency);
        }
    }
	
}

/*******************************************************************************
 * Copyright (C) 2017-2019 Kat Fung Tjew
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
package org.nova.sqldb;

import java.util.ArrayList;

import org.nova.debug.Debug;
import org.nova.debug.Debugging;
import org.nova.json.ObjectMapper;
import org.nova.tracing.Trace;

public class Insert 
{
    static final boolean DEBUG=false;
    static final String DEBUG_CATEGORY=Select.class.getSimpleName();
    
	final private StringBuilder columns;
	final ArrayList<Object> parameters;
	final private String table;
	private String categoryOverride;
	
	public static Insert table(String table)
	{
	    return new Insert(table);
	}
	
	public Insert(String table)
	{
		this.columns=new StringBuilder();
		this.parameters=new ArrayList<Object>();
		this.table=table;
	}
	
	public Insert value(String columnName,Object value)
	{
		if (this.parameters.size()>0)
		{
			this.columns.append(',');
		}
		this.columns.append(columnName);
		this.parameters.add(value);
		return this;
	}
	
	public Insert categoryOverride(String categoryOverride)
	{
		this.categoryOverride=categoryOverride;
		return this;
	}
	
	public void execute(Trace parent,Accessor accessor) throws Throwable
	{
		StringBuilder sql=new StringBuilder("INSERT INTO "+this.table+" ("+this.columns.toString()+") VALUES (?");
        for (int i=1;i<this.parameters.size();i++)
        {
            sql.append(",?");
        }
        sql.append(')');
        if (Debug.ENABLE && DEBUG)
        {
            Debugging.log(DEBUG_CATEGORY,"sql="+sql+", parameters="+ObjectMapper.writeObjectToString(parameters));
        }
        accessor.executeUpdate(parent, this.categoryOverride, parameters, sql.toString());
	}

    public long executeAndReturnLongKey(Trace parent,Accessor accessor) throws Throwable
    {
        StringBuilder sql=new StringBuilder();
        if (this.columns.length()>0)
        {
            sql.append("INSERT INTO "+this.table+" ("+this.columns.toString()+") VALUES (?");
            for (int i=1;i<this.parameters.size();i++)
            {
                sql.append(",?");
            }
            sql.append(')');
        }
        else
        {
            sql.append("INSERT INTO "+this.table+" VALUES()");
        }
        if (Debug.ENABLE && DEBUG)
        {
            Debugging.log(DEBUG_CATEGORY,"sql="+sql+", parameters="+ObjectMapper.writeObjectToString(parameters));
        }
        
        return accessor.executeUpdateAndReturnGeneratedKeys(parent, this.categoryOverride, parameters, sql.toString()).getAsLong(0);
    }
    public int executeAndReturnIntKey(Trace parent,Accessor accessor) throws Throwable
    {
        StringBuilder sql=new StringBuilder("INSERT INTO "+this.table+" ("+this.columns.toString()+") VALUES (?");
        for (int i=1;i<this.parameters.size();i++)
        {
            sql.append(",?");
        }
        sql.append(')');
        if (Debug.ENABLE && DEBUG)
        {
            Debugging.log(DEBUG_CATEGORY,"sql="+sql+", parameters="+ObjectMapper.writeObjectToString(parameters));
        }
        return (int)accessor.executeUpdateAndReturnGeneratedKeys(parent, this.categoryOverride, parameters, sql.toString()).getAsLong(0);
    }
	public void execute(Trace parent,Connector connector) throws Throwable
	{
		try (Accessor accessor=connector.openAccessor(parent))
		{
			execute(parent, accessor);
		}
	}

	public long executeAndReturnLongKey(Trace parent,Connector connector) throws Throwable
	{
		try (Accessor accessor=connector.openAccessor(parent))
		{
			return executeAndReturnLongKey(parent, accessor);
		}
	}
	
	public int getNumberOfColumns()
	{
	    return this.parameters.size();
	}
	
}

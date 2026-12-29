 package xp.nova.sqldb.graph;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.nova.collections.ContentCache.ValueSize;
import org.nova.debug.Debug;
import org.nova.debug.Debugging;
import org.nova.debug.LogLevel;
import org.nova.metrics.CountMeter;
import org.nova.sqldb.Accessor;
import org.nova.sqldb.Connector;
import org.nova.sqldb.Row;
import org.nova.sqldb.RowSet;
import org.nova.tracing.Trace;
import org.nova.utils.TypeUtils;

public class Graph
{
    static final boolean DEBUG=true;
    static final boolean DEBUG_UPGRADE=false;
    static final boolean DEBUG_QUERY=true;
    static final boolean DEBUG_CACHING=false;
    static final boolean DEBUG_VERIFY_CACHING=true;
    static final String DEBUG_CATEGORY=Graph.class.getSimpleName();
    public static Class<? extends NodeObject> DEBUG_UPGRADETYPE=null;

    static final boolean DEBUG_VERIFY_LINK_QUERY_REFACTORING=true; //This should go away at some point
    
    private int defaultVARCHARLength=45;
    
    FieldDescriptor getColumnAccessor(Field field) throws Exception
    {
        FieldDescriptor descriptor=null;
        synchronized(columnAccessorMap)
        {
            descriptor=columnAccessorMap.get(field.getName());
        }
        if (descriptor!=null)
        {
            return descriptor;
        }
        Class<?> type=field.getType();
        if (type == String.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getVARCHAR(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    long value=defaultVARCHARLength;
                    MaxLength length=this.field.getDeclaredAnnotation(MaxLength.class);
                    if (length!=null)
                    {
                        value=length.value();
                    }
                    return new SqlType("VARCHAR",true,value);
                }
            };
        }
        else if (type == Boolean.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getNullableBIT(getColumnName(typeName)));
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("BIT",true);
                }
            };
        }
        else if (type == boolean.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getBIT(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("BIT",false);
                }
            };
        }
        else if (type == int.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getINTEGER(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("INT",false);
                }
            };
        }
        else if (type == Integer.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getNullableINTEGER(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("INT",true);
                }
            };
        }
        else if (type == long.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getBIGINT(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("BIGINT",false);
                }
            };
        }
        else if (type == Long.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    String columnName=getColumnName(typeName);
                    Long value=row.getNullableBIGINT(columnName);
                    field.set(object,value);
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("BIGINT",true);
                }
            };
        }
        else if (type == float.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getREAL(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("FLOAT",false);
                }
            };
        }
        else if (type == Float.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getNullableREAL(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("FLOAT",true);
                }
            };
        }
        else if (type == double.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getFLOAT(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("DOUBLE",false);
                }
            };
        }
        else if (type == Double.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getNullableFLOAT(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("DOUBLE",true);
                }
            };
        }
        else if (type == short.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getSMALLINT(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("SMALLINT",false);
                }
            };
        }
        else if (type == Short.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getSMALLINT(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("SMALLINT",true);
                }
            };
        }
        else if (type == LocalTime.class)
        {
            descriptor=new FieldDescriptor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    Time value=row.getTIME(getColumnName(typeName));
                    if (value!=null)
                    {
                        field.set(object,value.toLocalTime());
                    }
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("TIME",true);
                }

                @Override
                public Object get(Object object) throws Throwable
                {
                    Object value=field.get(object);
                    if (value==null)
                    {
                        return null;
                    }
                    return Time.valueOf((LocalTime)value);
                }
            };
        }
        else if (type == LocalDate.class)
        {
            descriptor=new FieldDescriptor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    Date value=row.getDATE(getColumnName(typeName));
                    if (value!=null)
                    {
                        field.set(object,value.toLocalDate());
                    }
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("DATE",true);
                }

                @Override
                public Object get(Object object) throws Throwable
                {
                    Object value=field.get(object);
                    if (value==null)
                    {
                        return null;
                    }
                    return Date.valueOf((LocalDate)value);
                }
            };
        }
        else if (type == LocalDateTime.class)
        {
            descriptor=new FieldDescriptor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    Timestamp value=row.getTIMESTAMP(getColumnName(typeName));
                    if (value!=null)
                    {
                        field.set(object,value.toLocalDateTime());
                    }
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("TIMESTAMP",true);
                }

                @Override
                public Object get(Object object) throws Throwable
                {
                    Object value=field.get(object);
                    if (value==null)
                    {
                        return null;
                    }
                    return Timestamp.valueOf((LocalDateTime)value);
                }
            };
        }
        else if (type == Timestamp.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getTIMESTAMP(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("TIMESTAMP",true);
                }
            };
        }
        else if (type == Date.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getDATE(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("DATE",true);
                }
            };
        }
        else if (type == Time.class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getTIME(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    return new SqlType("TIME",true);
                }
            };
        }
        else if (type == byte[].class)
        {
            descriptor=new GetColumnAccessor(field)
            {
                @Override
                public void set(Object object, String typeName, Row row) throws Throwable
                {
                    field.set(object,row.getVARBINARY(getColumnName(typeName)));
                    
                }

                @Override
                public SqlType getSqlType() throws Throwable
                {
                    long value=defaultVARCHARLength;
                    MaxLength length=this.field.getDeclaredAnnotation(MaxLength.class);
                    if (length!=null)
                    {
                        value=length.value();
                    }
                    return new SqlType("VARBINARY",true,value);
                }
            };
        }
        else if (type.isEnum())
        {
            for (Class<?> interfaceType:type.getInterfaces())
            {
                if (ShortEnummerable.class==interfaceType)
                {
                    descriptor=new FieldDescriptor(field)
                    {
                        @Override
                        public void set(Object object, String typeName, Row row) throws Throwable
                        {
                            Short value=row.getNullableSMALLINT(getColumnName(typeName));
                            Object enumValue=null;
                            if (value!=null)
                            {
                                for (Object enumConstantObject:type.getEnumConstants())
                                {
                                    if (((ShortEnummerable)enumConstantObject).getValue()==value)
                                    {
                                        enumValue=enumConstantObject;
                                        break;
                                    }
                                }
                            }
                            field.set(object, enumValue);
                        }

                        @Override
                        public Object get(Object object) throws Throwable
                        {
                            
                            object=field.get(object);
                            if (object==null)
                            {
                                return null;
                            }
                            return ((ShortEnummerable)object).getValue();
                        }

                        @Override
                        public SqlType getSqlType() throws Throwable
                        {
                            return new SqlType("SMALLINT",true);
                        }
                    };
                }
                else if (IntegerEnummerable.class==interfaceType)
                {
                    descriptor=new FieldDescriptor(field)
                    {
                        @Override
                        public void set(Object object, String typeName, Row row) throws Throwable
                        {
                            Integer value=row.getNullableINTEGER(getColumnName(typeName));
                            Object enumValue=null;
                            if (value!=null)
                            {
                                for (Object enumConstantObject:type.getEnumConstants())
                                {
                                    if (((IntegerEnummerable)enumConstantObject).getValue()==value)
                                    {
                                        enumValue=enumConstantObject;
                                        break;
                                    }
                                }
                            }
                            field.set(object, enumValue);
                        }

                        @Override
                        public Object get(Object object) throws Throwable
                        {
                            
                            object=field.get(object);
                            if (object==null)
                            {
                                return null;
                            }
                            return ((IntegerEnummerable)object).getValue();
                        }

                        @Override
                        public SqlType getSqlType() throws Throwable
                        {
                            return new SqlType("INT",true);
                        }
                    };
                }
                else if (LongEnummerable.class==interfaceType)
                {
                    descriptor=new FieldDescriptor(field)
                    {
                        @Override
                        public void set(Object object, String typeName, Row row) throws Throwable
                        {
                            Long value=row.getNullableBIGINT(getColumnName(typeName));
                            Object enumValue=null;
                            if (value!=null)
                            {
                                for (Object enumConstantObject:type.getEnumConstants())
                                {
                                    if (((IntegerEnummerable)enumConstantObject).getValue()==value)
                                    {
                                        enumValue=enumConstantObject;
                                        break;
                                    }
                                }
                            }
                            field.set(object, enumValue);
                        }

                        @Override
                        public Object get(Object object) throws Throwable
                        {
                            
                            object=field.get(object);
                            if (object==null)
                            {
                                return null;
                            }
                            return ((LongEnummerable)object).getValue();
                        }

                        @Override
                        public SqlType getSqlType() throws Throwable
                        {
                            return new SqlType("BIGINT",true);
                        }
                    };
                }
            }
            if (descriptor==null)
            {
                throw new Exception(type.getName()+" must include an Enumerable interface");
            }
        }
//        else if (type == BigDecimal.class)
//        {
//            accessor=new DefaultGetColumnAccessor(field)
//            {
//                @Override
//                public void set(Object object, String typeName, Row row) throws Throwable
//                {
//                    field.set(object,row.getDECIMAL(getSelectColumnName(typeName)));
//                    
//                }
//
//                @Override
//                public String getSqlType() throws Throwable
//                {
//                    return "`decimal` DEFAULT NULL";
//                }
//            };
//        }
        else
        {
            throw new Exception();
        }
        synchronized(columnAccessorMap)
        {
            columnAccessorMap.put(type.getName(), descriptor);
        }
        return descriptor;
    }
    
    protected Connector getConnector()
    {
        return this.connector;
    }

    protected GraphObjectDescriptor register(Class<? extends NodeObject> type) throws Exception
    {
        GraphObjectDescriptor descriptor=null;
        String simpleTypeName=type.getSimpleName();
        
        synchronized (descriptorMap)
        {
            descriptor= descriptorMap.get(simpleTypeName);
        }
        if (descriptor==null)
        {
            HashMap<String, FieldDescriptor> map = new HashMap<String, FieldDescriptor>();
            for (Class<?> c = type; c != null; c = c.getSuperclass())
            {
                for (Field field : c.getDeclaredFields())
                {
                    int modifiers = field.getModifiers();
                    if (Modifier.isTransient(modifiers))
                    {
                        continue;
                    }
                    if (Modifier.isStatic(modifiers))
                    {
                        continue;
                    }
                    if (map.containsKey(field.getName()) == false)
                    {
                        try
                        {
                            field.setAccessible(true);
                        }
                        catch (Throwable t)
                        {
                            continue;
                        }
                        FieldDescriptor accessor=getColumnAccessor(field);
                        map.put(field.getName(), accessor);
                    }
                }
            }
            GraphObjectType objectType;
            if (type.getSuperclass()==IdentityNodeObject.class)
            {
                objectType=GraphObjectType.IDENTITY_NODE;
            }
            else if (type.getSuperclass()==NodeObject.class)
            {
                objectType=GraphObjectType.NODE;
            }
            else
            {
                throw new Exception(type.getName()+" needs to extend from a subclass of Node.");
            }
            
            descriptor = new GraphObjectDescriptor(simpleTypeName,type,objectType,map.values().toArray(new FieldDescriptor[map.size()]));
            synchronized (descriptorMap)
            {
                descriptorMap.put(simpleTypeName, descriptor);
            }
        }
        return descriptor;
    }
    
    protected GraphObjectDescriptor getGraphObjectDescriptor(Class<? extends NodeObject> type) throws Exception
    {
        String simpleTypeName=type.getSimpleName();
        return descriptorMap.get(simpleTypeName);
    }
    protected GraphObjectDescriptor getGraphObjectDescriptor(String simpleTypeName) throws Exception
    {
        return descriptorMap.get(simpleTypeName);
    }
    
    public String[] getTypes()
    {
        return this.descriptorMap.keySet().toArray(new String[this.descriptorMap.size()]);
    }
    
    final private HashMap<String,GraphObjectDescriptor> descriptorMap=new HashMap<String, GraphObjectDescriptor>();
    final private HashMap<String, FieldDescriptor> columnAccessorMap=new HashMap<>();
    final private Connector connector;
    final GraphPerformanceMonitor performanceMonitor;
    final private String catalog;

    static final public CountMeter hits=new CountMeter();
    static final public CountMeter misses=new CountMeter();
//    public boolean caching;
    final private QueryResultSetCache queryResultSetCache;
    final private CountCache countCache;
    final private HashMap<String,HashSet<QueryCacheKey>> typeNameQueryKeyCacheSets;
    final private HashMap<Long,HashSet<String>> nodeTypeNameCacheSets; 
    
    public Graph(Connector connector,String catalog,GraphPerformanceMonitor performanceMonitor) throws Throwable
    {
        this.connector=connector;
        this.performanceMonitor=performanceMonitor;
        this.catalog=catalog;

        this.countCache=new CountCache(this);
        this.queryResultSetCache=new QueryResultSetCache(this);
        this.typeNameQueryKeyCacheSets=new HashMap<String, HashSet<QueryCacheKey>>();
        this.nodeTypeNameCacheSets=new HashMap<Long, HashSet<String>>();
    }
    
    static public record DebugCacheState(QueryResultSetCache queryResultSetCache
            ,HashMap<String,HashSet<QueryCacheKey>> typeNameQueryKeyCacheSets
            ,HashMap<Long,HashSet<String>> nodeTypeNameCacheSets
            ,CountCache countCache)
    {
    }

    public DebugCacheState debug_getDebugCacheState()
    {
        if (DEBUG)
        {
            return new DebugCacheState(queryResultSetCache, typeNameQueryKeyCacheSets, nodeTypeNameCacheSets, countCache);
        }
        else
        {
            return null;
        }
    }
    public String getCatalog()
    {
        return this.catalog;
    }
    public Map<String,GraphObjectDescriptor> getGraphObjectDescriptorMap()
    {
        return this.descriptorMap;
    }
    
    public GraphAccessor openGraphAccessor(Trace parent) throws Throwable
    {
        return new GraphAccessor(this,this.connector.openAccessor(parent, null, this.catalog));
    }
    


    public void upgradeTable(Trace parent,GraphAccessor graphAccessor,Class<? extends NodeObject> type) throws Throwable
    {
        String table=type.getSimpleName();
        GraphObjectDescriptor descriptor=this.register(type);
        
        Accessor accessor=graphAccessor.accessor;
        if (accessor.executeQuery(parent,"existTable:"+table,"SELECT count(*) FROM information_schema.tables WHERE table_name=? AND table_schema=?",table,catalog).getRow(0).getBIGINT(0)==0)
        {
            StringBuilder createTableSql=new StringBuilder();
            StringBuilder _createTableSql=new StringBuilder();
            if (TypeUtils.isDerivedFrom(type, IdentityNodeObject.class))
            {
                createTableSql.append("CREATE TABLE "+descriptor.getTableName()+" (`_id` bigint NOT NULL AUTO_INCREMENT,`_nodeId` bigint NOT NULL,`_transactionId` bigint NOT NULL,");
                _createTableSql.append("CREATE TABLE "+descriptor.getVersionedTableName()+" (`@version` bigint NOT NULL AUTO_INCREMENT,`_id` bigint NOT NULL,`_nodeId` bigint NOT NULL,`_transactionId` bigint NOT NULL,");
            }
            else
            {
                createTableSql.append("CREATE TABLE "+descriptor.getTableName()+" (`_nodeId` bigint NOT NULL,`_transactionId` bigint NOT NULL,");
                _createTableSql.append("CREATE TABLE "+descriptor.getVersionedTableName()+" (`@version` bigint NOT NULL AUTO_INCREMENT,`_nodeId` bigint NOT NULL,`_transactionId` bigint NOT NULL,");
            }
            for (FieldDescriptor columnAccessor:descriptor.fieldDescriptors)
            {
                if (columnAccessor.isInternal())
                {
                    continue;
                }
                createTableSql.append("`"+columnAccessor.getName()+"` "+columnAccessor.getSqlType().getSql()+",");
                _createTableSql.append("`"+columnAccessor.getName()+"` "+columnAccessor.getSqlType().getSql()+",");
            }
            if (TypeUtils.isDerivedFrom(type, IdentityNodeObject.class))
            {
                createTableSql.append("PRIMARY KEY (`_id`),KEY `_nodeIdIndex` (`_nodeId`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;");
                _createTableSql.append("PRIMARY KEY (`@version`),KEY `_idIndex` (`_id`),KEY `_nodeIdIndex` (`_nodeId`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;");
            }
            else
            {
                createTableSql.append("PRIMARY KEY (`_nodeId`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;");
                _createTableSql.append("PRIMARY KEY (`@version`),KEY `_nodeIdIndex` (`_nodeId`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;");
            }
            if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE)
            {
                Debugging.log(DEBUG_CATEGORY,createTableSql);
                Debugging.log(DEBUG_CATEGORY,_createTableSql);
            }
            accessor.executeUpdate(parent, "createTable:"+descriptor.getTableName(), createTableSql.toString());
            accessor.executeUpdate(parent, "createTable:"+descriptor.getVersionedTableName(), _createTableSql.toString());
        }
        else
        {
            
            RowSet rowSet=accessor.executeQuery(parent,"columnsOfTable:"+table,"SELECT * FROM information_schema.columns WHERE table_name=? AND table_schema=?",table,catalog);

            ArrayList<String> alters=new ArrayList<String>();

            HashMap<String,Row> tableColumns=new HashMap<String, Row>();
            for (int i=0;i<rowSet.size();i++)
            {
                Row row=rowSet.getRow(i);
                String columnName=row.getVARCHAR("COLUMN_NAME");
                if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE)
                {
                    Debugging.log(DEBUG_CATEGORY,"columnName="+columnName);
                }
                if (columnName.startsWith("_"))
                {
                    continue;
                }
                tableColumns.put(columnName, row);
            }
            
            //Pass for when columnName==fieldName.
            ArrayList<FieldDescriptor> notInTableDescriptors=new ArrayList<FieldDescriptor>();
            for (int index=0;index<descriptor.fieldDescriptors.length;index++)
            {
                FieldDescriptor fieldDescriptor=descriptor.fieldDescriptors[index];
                String fieldName=fieldDescriptor.getName();
                Row row=tableColumns.remove(fieldName);
                SqlType fieldSqlType=fieldDescriptor.getSqlType();
                if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE && (DEBUG_UPGRADETYPE==type))
                {
                    Debugging.log(DEBUG_CATEGORY,"fieldIndex="+index+", field="+fieldSqlType.getType()+" "+fieldName+", exists="+(row!=null));
                }
                if (fieldDescriptor.isInternal())
                {
                    continue;
                }
                if (row!=null)
                {
                    String dataType=row.getVARCHAR("DATA_TYPE").toUpperCase();
                    Long length=row.getNullableBIGINT("CHARACTER_MAXIMUM_LENGTH");
                    boolean nullable=row.getVARCHAR("IS_NULLABLE").equals("YES");
                    if (fieldSqlType.isEqual(dataType, nullable, length)==false)
                    {
                        if (fieldSqlType.isLengthAcceptable(length)==false)
                        {
                            throw new Exception("Catalog="+catalog+", type="+type.getSimpleName()+", field="+fieldName+", field type="+fieldSqlType+", field length="+fieldSqlType.getLength()+", db type="+dataType+", db length="+length);
                        }
                        alters.add(" CHANGE COLUMN `"+fieldName+"` `"+fieldName+"` "+fieldSqlType.getSql());
                    }
                }
                else
                {
                    notInTableDescriptors.add(fieldDescriptor);
//                    alters.push(" ADD COLUMN `"+fieldName+"` "+fieldSqlType.getSql()+" AFTER `"+after+'`');
                }
            }
            
            //In production, we only allow new columns to be added.
            
            //Discover renames. 
            ArrayList<FieldDescriptor> addFieldDescriptors=new ArrayList<FieldDescriptor>();
            //if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE)
            {
                for (FieldDescriptor fieldDescriptor:notInTableDescriptors)
                {
                    String fieldName=fieldDescriptor.getName();
                    SqlType fieldSqlType=fieldDescriptor.getSqlType();
                    Row rename=null;
                    for (Row row:tableColumns.values())
                    {
                        String dataType=row.getVARCHAR("DATA_TYPE").toUpperCase();
                        Long length=row.getNullableBIGINT("CHARACTER_MAXIMUM_LENGTH");
                        boolean nullable=row.getVARCHAR("IS_NULLABLE").equals("YES");
                        if (fieldSqlType.isEqual(dataType, nullable, length))
                        {
                            if (rename!=null)
                            {
                                throw new Exception("Rename conflict: table="+table+", fieldName="+fieldName+", candidates="+row.getVARCHAR("COLUMN_NAME")+", "+rename.getVARCHAR("COLUMN_NAME"));
                            }
                            rename=row;
                        }
                    }
                    if (rename!=null)
                    {
                        String columnName=rename.getVARCHAR("COLUMN_NAME");
                        alters.add(" CHANGE COLUMN `"+columnName+"` `"+fieldName+"` "+fieldSqlType.getSql());
                        tableColumns.remove(columnName);
                    }
                    else
                    {
                        addFieldDescriptors.add(fieldDescriptor);
                    }
                }
            }

            FieldDescriptor[] inTableFieldFieldDescriptors=new FieldDescriptor[descriptor.fieldDescriptors.length];
            if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE)
            {
                for (int index=0;index<descriptor.fieldDescriptors.length;index++)
                {
                    FieldDescriptor fieldDescriptor=descriptor.fieldDescriptors[index];
                    boolean inTable=true;
                    for (FieldDescriptor add:addFieldDescriptors)
                    {
                        if (add.getName().equals(fieldDescriptor.getName()))
                        {
                            inTable=false;
                            break;
                        }
                    }
                    if (inTable)
                    {
                        inTableFieldFieldDescriptors[index]=fieldDescriptor;
                    }
                }

                //Delete columns
                for (Row row:tableColumns.values())
                {
                    String columnName=row.getVARCHAR("COLUMN_NAME");
                    if (columnName.startsWith("~")||columnName.equals("_nodeId")||columnName.equals("_id"))
                    {
                        continue;
                    }
                    if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE)
                    {
                        Debugging.log(DEBUG_CATEGORY,"DROP column="+columnName+", table="+table,LogLevel.WARNING);
                    }
                    alters.add(" DROP COLUMN `"+columnName+"`");
                }
            }
            
            
            //Add new columns 
            for (FieldDescriptor addFieldDescriptor:addFieldDescriptors)
            {
                String fieldName=addFieldDescriptor.getName();
                for (int fieldIndex=1;fieldIndex<descriptor.fieldDescriptors.length;fieldIndex++)
                {
                    FieldDescriptor fieldDescriptor=descriptor.fieldDescriptors[fieldIndex];
                    if (fieldName.equals(fieldDescriptor.getName()))
                    {
                        for (int inTableIndex=fieldIndex-1;inTableIndex>=0;inTableIndex--)
                        {
                            FieldDescriptor inTableFieldDescriptor=inTableFieldFieldDescriptors[inTableIndex];
                            if (inTableFieldDescriptor!=null)
                            {
                                String columnName=inTableIndex>0?inTableFieldDescriptor.getName():"_transactionId";
                                SqlType fieldSqlType=addFieldDescriptor.getSqlType();
                                alters.add(" ADD COLUMN `"+fieldName+"` "+fieldSqlType.getSql()+" AFTER `"+columnName+'`');
                                inTableFieldFieldDescriptors[fieldIndex]=fieldDescriptor;
                                break;
                            }
                        }
                    }
                }
            }
            
            if (alters.size()>0)
            {
                StringBuilder sql=new StringBuilder("ALTER TABLE `"+catalog+"`."+descriptor.getTableName());
                for (int i=0;i<alters.size();i++)
                {
                    if (i>0)
                    {
                        sql.append(',');
                    }
                    sql.append(alters.get(i));
                }
                sql.append(';');
                if (Debug.ENABLE && DEBUG && DEBUG_UPGRADE)
                {
                    Debugging.log(DEBUG_CATEGORY,sql);
                }
                accessor.executeUpdate(parent, null , sql.toString());
                String _sql=sql.toString().replace(descriptor.getTableName(),descriptor.getVersionedTableName());
                accessor.executeUpdate(parent, null , _sql.toString());
            }
        }
    }

//    private static String getTableName(String sql)
//    {
//        int startIndex=sql.indexOf("TABLE")+"TABLE".length();
//        
//        while (Character.isSpaceChar(sql.charAt(startIndex)))
//        {
//            startIndex++;
//        }
//        int endIndex=sql.indexOf(" ", startIndex+1);
//        var name=sql.substring(startIndex, endIndex).strip();
//        if (name.charAt(0)=='`')
//        {
//            name=name.substring(1,name.length()-1);
//        }
//        return name;
//    }
//    
//    private static void createTable(Trace parent,Accessor accessor,String catalog,String tableName,String sql) throws Exception, Throwable
//    {
//        tableName=getTableName(sql);
//        
//        if (accessor.executeQuery(parent,"existTable:"+tableName
//                ,"SELECT count(*) FROM information_schema.tables WHERE table_name=? AND table_schema=?",tableName,catalog).getRow(0).getBIGINT(0)==0)
//        {
//            accessor.executeUpdate(parent, "createTable:"+tableName,sql);
//        }
//        
//    }
    
    public static void setup(Trace parent,Connector connector,String catalog) throws Throwable
    {
        try (Accessor accessor=connector.openAccessor(parent))
        {
            if (accessor.executeQuery(parent,"existCatalog:"+catalog,"SELECT count(*) FROM information_schema.schemata WHERE SCHEMA_NAME=?",catalog).getRow(0).getBIGINT(0)==0)
            {
                accessor.executeUpdate(parent, "createCatalog:"+catalog,"CREATE DATABASE `"+catalog+'`');
            }
        }
        try (Accessor accessor=connector.openAccessor(parent,null,catalog))
        {
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@transaction` (`id` bigint NOT NULL AUTO_INCREMENT,`created` datetime NOT NULL,`creatorId` bigint NOT NULL,`source` varchar(200) DEFAULT NULL,PRIMARY KEY (`id`)) ENGINE=InnoDB;"
                    );
            
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@node` (`id` bigint NOT NULL AUTO_INCREMENT,`transactionId` bigint NOT NULL, PRIMARY KEY (`id`)) ENGINE=InnoDB;"
                    );
            
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@nodetype` (`id` BIGINT NOT NULL,`type` varchar(45) NOT NULL,PRIMARY KEY (`id`, `type`)) ENGINE=InnoDB;"
                    );
            
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@link` (`nodeId` bigint NOT NULL,`fromNodeId` bigint NOT NULL,`toNodeId` bigint NOT NULL,`relation` varchar(45),`fromNodeType` varchar(45) NOT NULL,`toNodeType` varchar(45) NOT NULL,PRIMARY KEY (`nodeId`),KEY `from` (`fromNodeId`,`relation`,`toNodeType`,`toNodeId`),KEY `to` (`toNodeId`,`relation`,`fromNodeType`,`fromNodeId`)) ENGINE=InnoDB;"
                    );
            
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@deletednode` (`deleted` datetime NOT NULL,`id` bigint NOT NULL,PRIMARY KEY (`id`)) ENGINE=InnoDB;"
                    );

            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@deletedlink` (`deleted` datetime NOT NULL,`nodeId` bigint NOT NULL,`fromNodeId` bigint NOT NULL,`toNodeId` bigint NOT NULL,`relation` varchar(45) DEFAULT NULL,`fromNodeType` varchar(45) NOT NULL,`toNodeType` varchar(45) NOT NULL,PRIMARY KEY (`nodeId`),KEY `to` (`fromNodeId`,`toNodeId`,`fromNodeType`,`relation`,`nodeId`),KEY `from` (`fromNodeId`,`toNodeId`,`relation`,`toNodeType`,`nodeId`)) ENGINE=InnoDB;"
                    );
            
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@version` (`id` bigint NOT NULL,`created` datetime NOT NULL,PRIMARY KEY (`id`)) ENGINE=InnoDB;"
                    );

            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@array` (`nodeId` bigint NOT NULL,`elementId` bigint,`index` int NOT NULL,KEY `nodeIdIndex` (`elementId`)) ENGINE=InnoDB;"
                    );
            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@arraylink` (`nodeId` bigint NOT NULL AUTO_INCREMENT,`arrayNodeId` bigint NOT NULL,`relation` varchar(45), PRIMARY KEY (`nodeId`)) ENGINE=InnoDB;"
                    );
            

            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@graphversion` (`version` int NOT NULL,`updated` datetime DEFAULT NULL,PRIMARY KEY (`version`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;"
                    );

            accessor.executeUpdate(parent, "createTable"
                    ,"CREATE TABLE IF NOT EXISTS `@counter` (`name` varchar(45),`value` bigint,PRIMARY KEY (`name`)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;"
                    );
            
//            createTable(parent,accessor,catalog,"@deletedarray"
//                    ,"CREATE TABLE `@deletedarray` (`version` bigint NOT NULL AUTO_INCREMENT,`deleted` datetime NOT NULL,`arrayNodeId` bigint NOT NULL,`nodeId` bigint NOT NULL,`relation` varchar(45) NOT NULL,PRIMARY KEY (`version`),KEY `nodeIdIndex` (`arrayId`)) ENGINE=InnoDB;"
//                    );
//            createTable(parent,accessor,catalog,"@deletedelement"
//                    ,"CREATE TABLE `@deletedelement` (`version` bigint NOT NULL,`elementId` bigint NULL,`index` int NULL) ENGINE=InnoDB;"
//                    );
            

            }
    }
    
    ValueSize<QueryResultSet> getFromCache(QueryCacheKey key) throws Throwable
    {
        if (this.performanceMonitor.caching==false)
        {
            return null;
        }
        synchronized(this)
        {
            ValueSize<QueryResultSet> valueSize=this.queryResultSetCache.getFromCache(key);
            if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
            {
                if (valueSize==null)
                {
                    Debugging.log(DEBUG_CATEGORY,"Cache miss:"+key.preparedQuery.sql);
                }
                else
                {
                    Debugging.log(DEBUG_CATEGORY,"Cache hit:"+key.preparedQuery.sql);
                }
            }
            if (valueSize!=null)
            {
                this.hits.increment();
            }
            else
            {
                this.misses.increment();
            }
            return valueSize;
        }
    }
    @SuppressWarnings("unused")
    void updateQueryResultSetCache(Trace parent,QueryCacheKey key,QueryResultSet queryResultSet,long duration) throws Throwable
    {
        this.performanceMonitor.updateSlowQuery(duration, getCatalog(),key);
        
        synchronized(this)
        {
            if (this.performanceMonitor.caching==false)
            {
                return;
            }
            
            int size=0;
            for (NamespaceGraphObjectDescriptor namespaceDescriptor:key.preparedQuery.descriptors)
            {
                String typeName=namespaceDescriptor.descriptor().getTypeName();
                HashSet<QueryCacheKey> typeNameQueryKeyCacheSet=this.typeNameQueryKeyCacheSets.get(typeName);
                
                if (typeNameQueryKeyCacheSet==null)
                {
                    typeNameQueryKeyCacheSet=new HashSet<QueryCacheKey>();
                    this.typeNameQueryKeyCacheSets.put(typeName,typeNameQueryKeyCacheSet);
                }
                typeNameQueryKeyCacheSet.add(key);
                if (TypeUtils.isTrue(key.preparedQuery.array))
                {
                    HashSet<String> nodeTypeNameCacheSets=this.nodeTypeNameCacheSets.get(key.nodeId);
                    if (nodeTypeNameCacheSets==null)
                    {
                        nodeTypeNameCacheSets=new HashSet<String>();
                        this.nodeTypeNameCacheSets.put(key.nodeId, nodeTypeNameCacheSets);
                    }
                    nodeTypeNameCacheSets.add(typeName);
                }
                
                String table=namespaceDescriptor.getNamespaceTypeName();
                if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                {
                    Debugging.log(DEBUG_CATEGORY,"Cache:table="+table+",added in set:"+key.preparedQuery.sql+":"+typeNameQueryKeyCacheSet.size());
                }
                for (QueryResult result:queryResultSet.results)
                {
                    Long nodeId=result.row.getNullableBIGINT(table+"._nodeId");
                    if (nodeId!=null)
                    {
                        HashSet<String> nodeTypeNameCacheSets=this.nodeTypeNameCacheSets.get(nodeId);
                        if (nodeTypeNameCacheSets==null)
                        {
                            nodeTypeNameCacheSets=new HashSet<String>();
                            this.nodeTypeNameCacheSets.put(nodeId, nodeTypeNameCacheSets);
                        }
                        nodeTypeNameCacheSets.add(typeName);
                        if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                        {
                            Debugging.log(DEBUG_CATEGORY,"Cache:added nodeId="+nodeId+",type="+typeName);
                        }
                    }
                }
            }
            this.queryResultSetCache.put(parent,key, new ValueSize<QueryResultSet>(queryResultSet,size));
            if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
            {
                Debugging.log(DEBUG_CATEGORY,"Cache:added line: "+key.preparedQuery.sql);
            }
        }
    }
    void invalidateCacheLines(Trace parent,GraphObjectDescriptor...descriptors) throws Throwable
    {
        synchronized(this)
        {
            if (this.performanceMonitor.caching==false)
            {
                return;
            }
            for (var descriptor:descriptors)
            {
                if (descriptor!=null)
                {
                    invalidateCacheLines(parent,descriptor.getTypeName());
                }
                    
            }
        }
    }

    private void invalidateCacheLines(Trace parent,String typeName) throws Throwable
    {
        HashSet<QueryCacheKey> typeNameCacheSet=this.typeNameQueryKeyCacheSets.remove(typeName);
        if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
        {
            Debugging.log(DEBUG_CATEGORY,"Cache:invalidate cached table "+typeName);
        }
        if (typeNameCacheSet!=null)
        {
            for (QueryCacheKey key:typeNameCacheSet)
            {
                if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                {
                    Debugging.log(DEBUG_CATEGORY,"invalidateCacheLines: sql="+key.preparedQuery.sql);
                }
                QueryResultSet resultSet=this.queryResultSetCache.remove(key);
                evictCacheSets(parent,key,resultSet);
            }
        }
    }
    void invalidateCacheLines(Trace parent,long nodeId) throws Throwable
    {
        synchronized(this)
        {
            this.countCache.clear();
            HashSet<String> typeNameSet=this.nodeTypeNameCacheSets.get(nodeId);
            if (typeNameSet!=null)
            {
                for (String typeName:typeNameSet.toArray(new String[typeNameSet.size()]))
                {
                    if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                    {
                        Debugging.log(DEBUG_CATEGORY,"invalidateCacheLines: nodeId="+nodeId+", typeName="+typeName);
                    }
//                    GraphObjectDescriptor descriptor=this.getGraphObjectDescriptor(typeName);
//                    invalidateCacheLines(parent, descriptor);
                      
                    invalidateCacheLines(parent,typeName);
                }
            }
            else if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
            {
                Debugging.log(DEBUG_CATEGORY,"invalidateCacheLines: typeNameSet not found for nodeId="+nodeId);
            }
        }
    }
    void evictCacheSets(Trace parent,QueryCacheKey key,QueryResultSet queryResultSet) throws Throwable
    {
        for (NamespaceGraphObjectDescriptor namespaceDescriptor:key.preparedQuery.descriptors)
        {
            String typeName=namespaceDescriptor.descriptor().getTypeName();
            HashSet<QueryCacheKey> typeNameCacheSet=this.typeNameQueryKeyCacheSets.get(typeName);
            if (typeNameCacheSet!=null)
            {
                typeNameCacheSet.remove(key);
                if (typeNameCacheSet.size()==0)
                {
                    this.typeNameQueryKeyCacheSets.remove(typeName);
                }
            }
            invalidateCacheLines(parent, typeName);
            if (queryResultSet!=null)
            {
                String table=namespaceDescriptor.getNamespaceTypeName();
                for (QueryResult result:queryResultSet.results)
                {
                    Long nodeId=result.row.getNullableBIGINT(table+"._nodeId");
                    if (nodeId!=null)
                    {
                        HashSet<String> typeNameSet=this.nodeTypeNameCacheSets.get(nodeId);
                        if (typeNameSet!=null)
                        {
                            if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                            {
                                Debugging.log(DEBUG_CATEGORY,"evictCacheSets: typeName="+typeName);
                            }
                            typeNameSet.remove(typeName);
                            if (typeNameSet.size()==0)
                            {
                                if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                                {
                                    Debugging.log(DEBUG_CATEGORY,"evictCacheSets: nodeId="+nodeId);
                                }
                                this.nodeTypeNameCacheSets.remove(nodeId);
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void clearCache()
    {
        synchronized(this)
        {
            this.typeNameQueryKeyCacheSets.clear();
            this.nodeTypeNameCacheSets.clear();
            this.queryResultSetCache.clear();
            this.countCache.clear();
        }
    }
//    public void setCaching(boolean caching)
//    {
//        synchronized(this)
//        {
//            this.performanceMonitor.caching=caching;
//            if (caching==false)
//            {
//                clearCache();
//            }
//        }
//    }
    public GraphPerformanceMonitor getPerformanceCollector()
    {
        return this.performanceMonitor;
    }
    ValueSize<Long> getFromCountCache(QueryCacheKey key) throws Throwable
    {
        synchronized(this)
        {
            ValueSize<Long> valueSize=this.countCache.getFromCache(key);
            if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
            {
                if (valueSize==null)
                {
                    Debugging.log(DEBUG_CATEGORY,"Cache:not found : "+key.preparedQuery.sql);
                }
                else
                {
                    Debugging.log(DEBUG_CATEGORY,"Cache:found     : "+key.preparedQuery.sql);
                }
            }
            if (valueSize!=null)
            {
                this.hits.increment();
            }
            else
            {
                this.misses.increment();
            }
            return valueSize;
        }
    }

    @SuppressWarnings("unused")
    void updateCountCache(Trace parent,QueryCacheKey key,long count,long duration) throws Throwable
    {
        this.performanceMonitor.updateSlowQuery(duration, getCatalog(),key);
        
        synchronized(this)
        {
            if (this.performanceMonitor.caching==false)
            {
                return;
            }
            
            for (NamespaceGraphObjectDescriptor namespaceDescriptor:key.preparedQuery.descriptors)
            {
                String typeName=namespaceDescriptor.descriptor().getTypeName();
                HashSet<QueryCacheKey> typeNameCacheSet=this.typeNameQueryKeyCacheSets.get(typeName);
                
                if (typeNameCacheSet==null)
                {
                    typeNameCacheSet=new HashSet<QueryCacheKey>();
                    this.typeNameQueryKeyCacheSets.put(typeName,typeNameCacheSet);
                }
                if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
                {
                    Debugging.log(DEBUG_CATEGORY,"Cache:added in set:"+key.preparedQuery.sql+",size="+typeNameCacheSet.size());
                }
                typeNameCacheSet.add(key);
            }
            this.countCache.put(parent,key, new ValueSize<Long>(count));
            if (Debug.ENABLE && DEBUG && DEBUG_CACHING)
            {
                Debugging.log(DEBUG_CATEGORY,"Cache:added line: "+key.preparedQuery.sql+",count="+count+",size="+this.countCache.size());
            }
        }
    }

    public <OBJECT extends NodeObject> OBJECT getNodeObject(Trace parent,long nodeId,Class<OBJECT> type) throws Throwable
    {
        Query query=new Query().select(type);
        try (GraphAccessor graphAccessor=openGraphAccessor(parent))
        {
            return graphAccessor.execute(parent, nodeId, query).getNodeObject();
        }
    }
    public QueryResult getQueryResult(Trace parent,long nodeId,Class<? extends NodeObject>...types) throws Throwable
    {
        Query query=new Query().select(types);
        try (GraphAccessor graphAccessor=openGraphAccessor(parent))
        {
            return graphAccessor.execute(parent, nodeId, query).getResult();
        }
    }
    
    public long getIncrementingCounterValue(Trace parent,String name) throws Throwable, Throwable
    {
        try (var accessor=this.connector.openAccessor(parent,null,this.catalog))
        {
            try (var transaction=accessor.beginTransaction("getIncrementingCounterValue"))
            {
                if (accessor.executeQuery(parent,"getIncrementingCounterValue","SELECT `value` FROM `@counter` WHERE `name`=?",name).size()==0)
                {
                    accessor.executeUpdate(parent,"insertIncrementingCounterValue","INSERT INTO `@counter` (`name`,`value`) VALUES (?,0)",name);
                }
                transaction.commit();
            }
            
            String sql="UPDATE `@counter` SET `value`=(@newValue:=`value`+1) WHERE `name`=?;SELECT @newValue AS `value`;";
            var conn=accessor.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) 
            {
                statement.setString(1, name);
                statement.execute();
                
                statement.getMoreResults();
                ResultSet resultSet = statement.getResultSet();
                resultSet.next();
                return resultSet.getLong(1);
            }
        }
    }
    
}

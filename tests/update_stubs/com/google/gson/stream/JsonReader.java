package com.google.gson.stream;
import java.io.*;
import java.util.*;
/** Scripted token reader for testing the update policy without a Gson runtime. */
public class JsonReader implements Closeable {
 public static final class Entry { public JsonToken token; public Object value; Entry(JsonToken t,Object v){token=t;value=v;} }
 public static List<Entry> script=new ArrayList<Entry>();
 private final Reader in; private int index;
 public JsonReader(Reader in){this.in=in;}
 public static void reset(){script=new ArrayList<Entry>();}
 public static void add(JsonToken t,Object v){script.add(new Entry(t,v));}
 private Entry take(JsonToken t) throws IOException {Entry e=script.get(index++);if(e.token!=t)throw new IOException("Unexpected token");return e;}
 public void beginArray()throws IOException{take(JsonToken.BEGIN_ARRAY);} public void endArray()throws IOException{take(JsonToken.END_ARRAY);}
 public void beginObject()throws IOException{take(JsonToken.BEGIN_OBJECT);} public void endObject()throws IOException{take(JsonToken.END_OBJECT);}
 public boolean hasNext(){JsonToken t=peek();return t!=JsonToken.END_ARRAY&&t!=JsonToken.END_OBJECT;}
 public String nextName()throws IOException{return (String)take(JsonToken.NAME).value;}
 public String nextString()throws IOException{return (String)take(JsonToken.STRING).value;}
 public boolean nextBoolean()throws IOException{return (Boolean)take(JsonToken.BOOLEAN).value;}
 public JsonToken peek(){return index>=script.size()?JsonToken.END_DOCUMENT:script.get(index).token;}
 public void skipValue()throws IOException{if(peek()==JsonToken.STRING || peek()==JsonToken.BOOLEAN) index++; else throw new IOException("Unexpected skip");}
 public void close()throws IOException{in.close();}
}

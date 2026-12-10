package blusunrize.immersiveengineering.common.util.update;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import blusunrize.immersiveengineering.common.util.IELogger;

/** One bounded, asynchronous check per process; never downloads or installs a mod. */
public final class UpdateChecker
{
    public static final String RELEASES_PAGE="https://github.com/Max-Haswell/Immersive-Engineering/releases";
    private static final String API="https://api.github.com/repos/Max-Haswell/Immersive-Engineering/releases?per_page=20";
    private static volatile String availableVersion;
    private static boolean started;
    private UpdateChecker() {}
    public static String availableVersion() { return availableVersion; }
    /** Versions accepted by the checker are numeric; never double a leading v. */
    public static String displayVersion(String version)
    {
        ReleaseVersion parsed=ReleaseVersion.parse(version);
        return parsed==null ? version : "v"+parsed.toString();
    }
    /** The server does not have the client's language resources; use its JVM locale. */
    public static String updateMessage(String newest,String current,Locale locale)
    {
        boolean russian=locale!=null && ("ru".equalsIgnoreCase(locale.getLanguage())
                || locale.getLanguage().toLowerCase(Locale.ROOT).startsWith("ru_"));
        String prefix="[Immersive Engineering] ";
        if(russian) return "Доступна новая версия Immersive Engineering: "+displayVersion(newest)+" (у вас "+displayVersion(current)+"). Скачать: "+RELEASES_PAGE;
        return prefix+"A new version is available "+displayVersion(newest)+" (installed "+displayVersion(current)+"). Download: "+RELEASES_PAGE;
    }
    public static synchronized void start(boolean enabled,final String current)
    {
        // Unexpanded development builds and incompatible version schemes make no network request.
        if(!enabled || started || ReleaseVersion.parse(current)==null) return;
        started=true;
        Thread thread=new Thread(new Runnable() { public void run() { check(current); } },"IE update checker");
        thread.setDaemon(true);
        thread.start();
    }
    private static void check(String current)
    {
        HttpURLConnection connection=null;
        try
        {
            connection=(HttpURLConnection)new URL(API).openConnection();
            String newest=fetch(connection,current);
            if(newest!=null)
            {
                availableVersion=newest;
                IELogger.warn(updateMessage(newest,current,Locale.getDefault()));
            }
            else IELogger.info("Immersive Engineering update check: no newer compatible release found.");
        }
        catch(Exception ex) { IELogger.info("Immersive Engineering update check unavailable; will retry at next start."); }
        finally { if(connection!=null) connection.disconnect(); }
    }
    static String fetch(HttpURLConnection connection,String current) throws IOException
    {
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("User-Agent","Immersive-Engineering-1.7.10-update-check");
        connection.setRequestProperty("Accept","application/vnd.github+json");
        if(connection.getResponseCode()!=200) throw new IOException("GitHub HTTP "+connection.getResponseCode());
        try(InputStream in=new LimitedInputStream(connection.getInputStream(),2*1024*1024);
            JsonReader reader=new JsonReader(new InputStreamReader(in,StandardCharsets.UTF_8)))
        { return findNewest(reader,current); }
    }
    /** Search the 20 most recently published releases, ignoring drafts and prereleases. */
    static String findNewest(JsonReader reader,String current) throws IOException
    {
        ReleaseVersion installed=ReleaseVersion.parse(current), newest=installed;
        if(installed==null) return null;
        reader.beginArray();
        int count=0;
        while(reader.hasNext())
        {
            if(++count>20) throw new IOException("Too many releases");
            String tag=null; Boolean draft=null,prerelease=null;
            reader.beginObject();
            while(reader.hasNext())
            {
                String name=reader.nextName();
                if(name.equals("tag_name") && reader.peek()==JsonToken.STRING) tag=reader.nextString();
                else if(name.equals("draft") && reader.peek()==JsonToken.BOOLEAN) draft=reader.nextBoolean();
                else if(name.equals("prerelease") && reader.peek()==JsonToken.BOOLEAN) prerelease=reader.nextBoolean();
                else reader.skipValue();
            }
            reader.endObject();
            ReleaseVersion candidate=ReleaseVersion.parse(tag);
            if(Boolean.FALSE.equals(draft) && Boolean.FALSE.equals(prerelease) && candidate!=null
                    && candidate.sameLine(installed) && candidate.compareTo(newest)>0) newest=candidate;
        }
        reader.endArray();
        if(reader.peek()!=JsonToken.END_DOCUMENT) throw new IOException("Trailing data");
        return newest.compareTo(installed)>0 ? newest.toString() : null;
    }
    static final class LimitedInputStream extends FilterInputStream
    {
        private int remaining;
        LimitedInputStream(InputStream input,int max) { super(input); remaining=max; }
        @Override public int read() throws IOException
        {
            if(remaining==0) { if(super.read()!=-1) throw new IOException("Response too large"); return -1; }
            int b=super.read(); if(b!=-1) remaining--; return b;
        }
        @Override public int read(byte[] b,int off,int len) throws IOException
        {
            if(len==0) return 0;
            if(remaining==0) return read();
            int count=super.read(b,off,Math.min(len,remaining)); if(count>0) remaining-=count; return count;
        }
    }
}

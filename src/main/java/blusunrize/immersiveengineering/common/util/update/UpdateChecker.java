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
    private static boolean isRussian(Locale locale)
    { return locale!=null && "ru".equalsIgnoreCase(locale.getLanguage()); }
    /** HaswellCore's explicit server language wins over the JVM default. */
    static Locale loggingLocale()
    {
        String configured=null;
        try { configured=System.getProperty("haswellcore.language"); }
        catch(SecurityException denied) { /* fall back to the JVM locale */ }
        if(configured!=null)
        {
            String language=configured.trim().replace('-', '_').toLowerCase(Locale.ROOT);
            if(language.equals("ru") || language.startsWith("ru_")) return new Locale("ru");
            if(language.equals("en") || language.startsWith("en_")) return Locale.ENGLISH;
        }
        return Locale.getDefault();
    }
    /** Uses the selected log locale, independent of client language resources. */
    public static String updateMessage(String newest,String current,Locale locale)
    {
        boolean russian=isRussian(locale);
        String prefix="[Immersive Engineering] ";
        if(russian) return "Доступна новая версия Immersive Engineering: "+displayVersion(newest)+" (у вас "+displayVersion(current)+"). Скачать: "+RELEASES_PAGE;
        return prefix+"A new version is available "+displayVersion(newest)+" (installed "+displayVersion(current)+"). Download: "+RELEASES_PAGE;
    }
    /** Distinguish equal, newer-than-published and absent compatible releases. */
    public static String statusMessage(String current,String latest,Locale locale)
    {
        boolean ru=isRussian(locale);
        ReleaseVersion installed=ReleaseVersion.parse(current), published=ReleaseVersion.parse(latest);
        if(installed==null || published==null || !installed.sameLine(published))
            return ru ? "[Immersive Engineering] Проверка обновлений: совместимые релизы не найдены среди последних 20."
                    : "[Immersive Engineering] Update check: no compatible releases found among the latest 20.";
        int comparison=installed.compareTo(published);
        if(comparison==0)
            return ru ? "[Immersive Engineering] Проверка обновлений: установлена актуальная версия "+displayVersion(current)+" (последний релиз "+displayVersion(latest)+")."
                    : "[Immersive Engineering] Update check: installed version "+displayVersion(current)+" is up to date (latest release "+displayVersion(latest)+").";
        if(comparison>0)
            return ru ? "[Immersive Engineering] Проверка обновлений: установленная версия "+displayVersion(current)+" новее последнего найденного совместимого релиза "+displayVersion(latest)+"."
                    : "[Immersive Engineering] Update check: installed version "+displayVersion(current)+" is newer than the latest compatible release "+displayVersion(latest)+".";
        return updateMessage(latest,current,locale);
    }
    public static String unavailableMessage(Locale locale)
    {
        return isRussian(locale) ? "[Immersive Engineering] Проверка обновлений недоступна; повторная попытка при следующем запуске."
                : "[Immersive Engineering] Update check unavailable; will retry at next start.";
    }
    static void report(String current,String latest,Locale locale,boolean logUpdate)
    {
        ReleaseVersion installed=ReleaseVersion.parse(current), published=ReleaseVersion.parse(latest);
        if(installed!=null && published!=null && installed.sameLine(published) && published.compareTo(installed)>0)
        {
            availableVersion=published.toString();
            // Dedicated servers have no local chat; the physical client displays
            // the localized notification itself and must not log it twice.
            if(logUpdate) IELogger.warn(updateMessage(latest,current,locale));
        }
    }
    public static synchronized void start(boolean enabled,final String current,final boolean logUpdate)
    {
        // Unexpanded development builds and incompatible version schemes make no network request.
        if(!enabled || started || ReleaseVersion.parse(current)==null) return;
        started=true;
        Thread thread=new Thread(new Runnable() { public void run() { check(current,logUpdate); } },"IE update checker");
        thread.setDaemon(true);
        thread.start();
    }
    private static void check(String current,boolean logUpdate)
    {
        HttpURLConnection connection=null;
        try
        {
            connection=(HttpURLConnection)new URL(API).openConnection();
            String latest=fetch(connection,current);
            report(current,latest,logUpdate?loggingLocale():null,logUpdate);
        }
        catch(Exception ex) { /* A failed check is silent; retry at the next start. */ }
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
        { return findLatest(reader,current); }
    }
    /** Find the highest actually published compatible release in the bounded response. */
    static String findLatest(JsonReader reader,String current) throws IOException
    {
        ReleaseVersion installed=ReleaseVersion.parse(current), newest=null;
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
                    && candidate.sameLine(installed) && (newest==null || candidate.compareTo(newest)>0)) newest=candidate;
        }
        reader.endArray();
        if(reader.peek()!=JsonToken.END_DOCUMENT) throw new IOException("Trailing data");
        return newest==null ? null : newest.toString();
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

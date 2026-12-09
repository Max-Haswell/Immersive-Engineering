package blusunrize.immersiveengineering.common.util.update;

/** Numeric release tags for this 1.7.10 version line; no prereleases or legacy tags. */
public final class ReleaseVersion implements Comparable<ReleaseVersion>
{
    private final String[] parts;
    private ReleaseVersion(String[] parts) { this.parts=parts; }
    public static ReleaseVersion parse(String value)
    {
        if(value==null || value.length()>32 || !value.matches("v?[0-9]+\\.[0-9]+\\.[0-9]+")) return null;
        String[] values=(value.charAt(0)=='v' ? value.substring(1) : value).split("\\.");
        for(int i=0;i<values.length;i++)
        {
            int start=0;
            while(start<values[i].length()-1 && values[i].charAt(start)=='0') start++;
            values[i]=values[i].substring(start);
        }
        return new ReleaseVersion(values);
    }
    public boolean sameLine(ReleaseVersion other)
    { return other!=null && parts[0].equals(other.parts[0]) && parts[1].equals(other.parts[1]); }
    @Override public int compareTo(ReleaseVersion other)
    {
        for(int i=0;i<3;i++)
        {
            int result=Integer.compare(parts[i].length(),other.parts[i].length());
            if(result==0) result=parts[i].compareTo(other.parts[i]);
            if(result!=0) return result;
        }
        return 0;
    }
    @Override public String toString() { return parts[0]+"."+parts[1]+"."+parts[2]; }
}

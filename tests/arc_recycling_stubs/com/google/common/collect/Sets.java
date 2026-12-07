package com.google.common.collect; import java.util.*; public class Sets { public static <T> HashSet<T> newHashSet(Iterable<T> a){HashSet<T> r=new HashSet<T>(); for(T x:a)r.add(x); return r;} }
